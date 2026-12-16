package ru.sfedu.corp.dao;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.User;
import ru.sfedu.corp.exception.AppException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class XmlDataProvider implements DataProvider<User> {
    private static final Logger log = LogManager.getLogger(XmlDataProvider.class);

    private final String filePath;
    private final ObjectMapper xmlMapper;

    public XmlDataProvider(String filePath) {
        this.filePath = filePath;
        this.xmlMapper = new XmlMapper();
        xmlMapper.registerModule(new JavaTimeModule());
        xmlMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);
        ((XmlMapper) xmlMapper).configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true);
        log.debug("XmlDataProvider: инициализация с файлом " + filePath);
    }

    @Override
    public void saveAll(List<User> users) throws AppException {
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent() != null ? path.getParent() : Paths.get("."));

            xmlMapper.writeValue(new File(filePath), users);
            log.info("XmlDataProvider: сохранено " + users.size() + " пользователей в " + filePath);
        } catch (IOException e) {
            log.error("XmlDataProvider: ошибка сохранения - " + e.getMessage());
            throw new AppException("Ошибка сохранения в XML", e);
        }
    }

    @Override
    public List<User> loadAll() throws AppException {
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            log.warn("XmlDataProvider: файл " + filePath + " не найден, возвращаем пустой список");
            return new ArrayList<>();
        }

        try {
            User[] usersArray = xmlMapper.readValue(new File(filePath), User[].class);
            List<User> users = new ArrayList<>();
            for (User u : usersArray) {
                users.add(u);
            }
            log.info("XmlDataProvider: загружено " + users.size() + " пользователей из " + filePath);
            return users;
        } catch (IOException e) {
            log.error("XmlDataProvider: ошибка загрузки - " + e.getMessage());
            throw new AppException("Ошибка загрузки из XML", e);
        }
    }

    @Override
    public String getFilePath() {
        return filePath;
    }
}