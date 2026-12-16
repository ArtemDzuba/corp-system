package ru.sfedu.corp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.yaml.snakeyaml.Yaml;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class EnvConfig {
    private static final Logger log = LogManager.getLogger(EnvConfig.class);

    // Единое хранилище всех параметров из всех форматов
    private static final Map<String, String> config = new HashMap<>();
    private static boolean loaded = false;

    private EnvConfig() {}

    public static synchronized void load() {
        if (loaded) {
            return;
        }

        loadProperties("config.properties");

        loadXml("config.xml");

        loadYaml("config.yml");

        loadSystemProperties();

        loaded = true;
        log.info("EnvConfig: конфигурация загружена из всех источников, параметров = " + config.size());
    }

    private static void loadProperties(String fileName) {
        try (InputStream is = EnvConfig.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                log.warn("EnvConfig: файл " + fileName + " не найден, пропускаем");
                return;
            }
            Properties props = new Properties();
            props.load(is);
            for (String key : props.stringPropertyNames()) {
                config.put(key, props.getProperty(key));
            }
            log.debug("EnvConfig: загружен " + fileName + ", параметров = " + props.size());
        } catch (Exception e) {
            log.error("EnvConfig: ошибка загрузки " + fileName + " - " + e.getMessage());
        }
    }

    private static void loadYaml(String fileName) {
        try (InputStream is = EnvConfig.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                log.warn("EnvConfig: файл " + fileName + " не найден, пропускаем");
                return;
            }
            Yaml yaml = new Yaml();
            Map<String, Object> yamlMap = yaml.load(is);
            if (yamlMap != null) {
                flattenMap("", yamlMap);
            }
            log.debug("EnvConfig: загружен " + fileName);
        } catch (Exception e) {
            log.error("EnvConfig: ошибка загрузки " + fileName + " - " + e.getMessage());
        }
    }

    private static void loadXml(String fileName) {
        try (InputStream is = EnvConfig.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                log.warn("EnvConfig: файл " + fileName + " не найден, пропускаем");
                return;
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            Element root = doc.getDocumentElement();
            parseXmlElement("", root);
            log.debug("EnvConfig: загружен " + fileName);
        } catch (Exception e) {
            log.error("EnvConfig: ошибка загрузки " + fileName + " - " + e.getMessage());
        }
    }

    private static void loadSystemProperties() {
        for (String key : System.getProperties().stringPropertyNames()) {
            if (key.startsWith("corp.")) {
                String configKey = key.substring(5); // убираем префикс "corp."
                config.put(configKey, System.getProperty(key));
                log.debug("EnvConfig: системное свойство " + key + " -> " + configKey);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void flattenMap(String prefix, Map<String, Object> map) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            Object value = entry.getValue();
            if (value instanceof Map) {
                flattenMap(key, (Map<String, Object>) value);
            } else if (value != null) {
                config.put(key, value.toString());
            }
        }
    }

    private static void parseXmlElement(String prefix, Element element) {
        NodeList children = element.getChildNodes();
        boolean hasChildElements = false;

        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element) {
                hasChildElements = true;
                break;
            }
        }

        if (!hasChildElements) {
            String key = prefix.isEmpty() ? element.getTagName() : prefix;
            String value = element.getTextContent().trim();
            if (!value.isEmpty()) {
                config.put(key, value);
            }
        } else {
            for (int i = 0; i < children.getLength(); i++) {
                if (children.item(i) instanceof Element) {
                    Element child = (Element) children.item(i);
                    String newPrefix = prefix.isEmpty() ? child.getTagName() : prefix + "." + child.getTagName();
                    parseXmlElement(newPrefix, child);
                }
            }
        }
    }
    public static String getString(String key) {
        load();
        return config.get(key);
    }

    public static String getString(String key, String defaultValue) {
        load();
        return config.getOrDefault(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        load();
        String value = config.get(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        load();
        String value = config.get(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    public static Map<String, String> getAll() {
        load();
        return new HashMap<>(config);
    }
}