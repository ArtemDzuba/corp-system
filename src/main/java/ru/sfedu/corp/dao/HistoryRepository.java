package ru.sfedu.corp.dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;
import ru.sfedu.corp.beans.HistoryContent;

public class HistoryRepository {
    private static final Logger log = LogManager.getLogger(HistoryRepository.class);
    private final MongoCollection<Document> collection;

    public HistoryRepository() {
        try {
            MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
            MongoDatabase database = mongoClient.getDatabase("corp_history_db");
            this.collection = database.getCollection("history_logs");
            log.info("HistoryRepository: подключение к MongoDB успешно");
        } catch (Exception e) {
            log.error("HistoryRepository: ошибка подключения к MongoDB - " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public void saveHistory(HistoryContent history) {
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
        }
    }
}