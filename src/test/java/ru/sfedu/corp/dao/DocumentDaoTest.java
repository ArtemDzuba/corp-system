package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.List;

public class DocumentDaoTest {

    private AbstractDocumentDao documentDao;

    @BeforeEach
    void setUp() {
        documentDao = new AbstractDocumentDao() {};
    }

    @Test
    @DisplayName("Тест добавления документа")
    void testAddDocument() {
        Document doc = new Document();
        doc.setTitle("Тестовый документ");
        doc.setStatus(DocumentStatus.DRAFT);
        assertDoesNotThrow(() -> documentDao.addDocument(doc));
        assertNotNull(doc.getId());
    }

    @Test
    @DisplayName("Тест поиска документов по статусу")
    void testFindDocumentsByStatus() throws AppException {
        Document doc1 = new Document();
        doc1.setTitle("Документ 1");
        doc1.setStatus(DocumentStatus.DRAFT);
        documentDao.addDocument(doc1);

        Document doc2 = new Document();
        doc2.setTitle("Документ 2");
        doc2.setStatus(DocumentStatus.APPROVED);
        documentDao.addDocument(doc2);

        var drafts = documentDao.findDocumentsByStatus(DocumentStatus.DRAFT);
        assertEquals(1, drafts.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск документов по владельцу")
    void testFindDocumentsByOwner() throws AppException {
        Integer ownerId = 1;

        Document doc1 = new Document();
        doc1.setTitle("Документ 1");
        doc1.setStatus(DocumentStatus.DRAFT);
        doc1.setOwnerId(ownerId);
        documentDao.addDocument(doc1);

        Document doc2 = new Document();
        doc2.setTitle("Документ 2");
        doc2.setStatus(DocumentStatus.APPROVED);
        doc2.setOwnerId(ownerId);
        documentDao.addDocument(doc2);

        Document doc3 = new Document();
        doc3.setTitle("Документ 3");
        doc3.setStatus(DocumentStatus.DRAFT);
        doc3.setOwnerId(2); // Другой владелец
        documentDao.addDocument(doc3);

        List<Document> ownerDocs = documentDao.findDocumentsByOwner(ownerId);
        assertEquals(2, ownerDocs.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск документов по создателю")
    void testFindDocumentsByCreator() throws AppException {
        Integer createdById = 1;

        Document doc1 = new Document();
        doc1.setTitle("Документ 1");
        doc1.setStatus(DocumentStatus.DRAFT);
        doc1.setCreatedById(createdById);
        documentDao.addDocument(doc1);

        Document doc2 = new Document();
        doc2.setTitle("Документ 2");
        doc2.setStatus(DocumentStatus.APPROVED);
        doc2.setCreatedById(2); // Другой создатель
        documentDao.addDocument(doc2);

        List<Document> creatorDocs = documentDao.findDocumentsByCreator(createdById);
        assertEquals(1, creatorDocs.size());
        assertEquals("Документ 1", creatorDocs.get(0).getTitle());
    }

    @Test
    @DisplayName("Негативный тест: поиск документов несуществующего владельца")
    void testFindDocumentsByOwnerNotFound() throws AppException {
        List<Document> docs = documentDao.findDocumentsByOwner(999);
        assertEquals(0, docs.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: поиск документов несуществующего создателя")
    void testFindDocumentsByCreatorNotFound() throws AppException {
        List<Document> docs = documentDao.findDocumentsByCreator(999);
        assertEquals(0, docs.size());
    }
}