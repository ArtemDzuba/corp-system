package ru.sfedu.corp.dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import ru.sfedu.corp.Constants;
import ru.sfedu.corp.EnvConfig;
import ru.sfedu.corp.beans.HistoryContent;
import ru.sfedu.corp.exception.AppException;

public class HistoryRepository implements AutoCloseable {
    private static final Logger log = LogManager.getLogger(HistoryRepository.class);

    private final MongoClient mongoClient;
    private final MongoDatabase database;
    private final MongoCollection<Document> collection;

    public HistoryRepository() throws AppException {
        try {
            String mongoUri = EnvConfig.getString(Constants.MONGO_URI, "mongodb://localhost:27017");
            mongoClient = MongoClients.create(mongoUri);
            database = mongoClient.getDatabase("corp_history_db");
            collection = database.getCollection("history");
            log.info("HistoryRepository: подключение к MongoDB успешно");
        } catch (Exception e) {
            log.error("HistoryRepository: ошибка подключения - " + e.getMessage());
            throw new AppException("Не удалось подключиться к MongoDB", e);
        }
    }

    public void saveHistory(HistoryContent history) throws AppException {
        try {
            log.debug("HistoryRepository: сохранение истории для класса " + history.getClassName());

            Document doc = new Document("id", history.getId())
                    .append("className", history.getClassName())
                    .append("createdDate", history.getCreatedDate().toString())
                    .append("actor", history.getActor())
                    .append("methodName", history.getMethodName())
                    .append("object", history.getObject())
                    .append("status", history.getStatus().name());

            collection.insertOne(doc);
            log.info("HistoryRepository: запись успешно сохранена в MongoDB");

        } catch (Exception e) {
            log.error("HistoryRepository: ошибка сохранения - " + e.getMessage());
            throw new AppException("Ошибка сохранения истории в MongoDB", e);
        }
    }

    @Override
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            log.info("HistoryRepository: подключение к MongoDB закрыто");
        }
    }
}