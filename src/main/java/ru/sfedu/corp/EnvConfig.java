package ru.sfedu.corp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.util.Properties;

public class EnvConfig {
    private static final Logger log = LogManager.getLogger(EnvConfig.class);
    private static final Properties properties = new Properties();
    private static boolean loaded = false;

    public static synchronized void load() {
        if (loaded) return;

        try {
            String configPath = System.getProperty(
                    Constants.CONFIG_PATH_PROPERTY,
                    Constants.DEFAULT_CONFIG_FILE
            );
            log.debug("EnvConfig: путь к конфигу = " + configPath);

            try (InputStream is = EnvConfig.class.getClassLoader()
                    .getResourceAsStream(configPath)) {
                if (is == null) {
                    log.error("EnvConfig: файл '" + configPath + "' не найден!");
                } else {
                    properties.load(is);
                    log.info("EnvConfig: конфигурация загружена, параметров = " + properties.size());
                }
            }
            loaded = true;
        } catch (Exception e) {
            log.error("EnvConfig: ошибка - " + e.getMessage());
        }
    }

    public static String getString(String key) {
        load();
        return properties.getProperty(key);
    }

    public static String getString(String key, String defaultValue) {
        load();
        return properties.getProperty(key, defaultValue);
    }
}