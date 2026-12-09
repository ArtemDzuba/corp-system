package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentStatus;
import ru.sfedu.corp.exception.AppException;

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
}
