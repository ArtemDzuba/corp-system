package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.ApprovalStatus;
import ru.sfedu.corp.beans.Document;
import ru.sfedu.corp.beans.DocumentApproval;
import ru.sfedu.corp.beans.DocumentStatus;
import ru.sfedu.corp.exception.AppException;

import java.util.List;

public class DocumentDaoTest {
    private AbstractDocumentApprovalDao approvalDao;
    private AbstractDocumentDao documentDao;

    @BeforeEach
    void setUp() {
        approvalDao = new AbstractDocumentApprovalDao() {};
        documentDao = new AbstractDocumentDao() {};
        documentDao.setApprovalDao(approvalDao);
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
        Long ownerId = 1L;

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
        doc3.setOwnerId(2L); // Другой владелец
        documentDao.addDocument(doc3);

        List<Document> ownerDocs = documentDao.findDocumentsByOwner(ownerId);
        assertEquals(2, ownerDocs.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск документов по создателю")
    void testFindDocumentsByCreator() throws AppException {
        Long createdById = 1L;

        Document doc1 = new Document();
        doc1.setTitle("Документ 1");
        doc1.setStatus(DocumentStatus.DRAFT);
        doc1.setCreatedById(createdById);
        documentDao.addDocument(doc1);

        Document doc2 = new Document();
        doc2.setTitle("Документ 2");
        doc2.setStatus(DocumentStatus.APPROVED);
        doc2.setCreatedById(2L); // Другой создатель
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

    @Test
    @DisplayName("Позитивный тест: каскадное удаление DocumentApproval при удалении Document (композиция)")
    void testCascadeDeleteApprovals() throws AppException {
        Document doc = new Document();
        doc.setTitle("Приказ о премировании");
        doc.setStatus(DocumentStatus.DRAFT);
        documentDao.addDocument(doc);

        DocumentApproval a1 = new DocumentApproval();
        a1.setDocumentId(doc.getId());
        a1.setApproverId(1L);
        a1.setStatus(ApprovalStatus.PENDING);
        documentDao.getApprovalDao().addDocumentApproval(a1); // Используем общий approvalDao

        DocumentApproval a2 = new DocumentApproval();
        a2.setDocumentId(doc.getId());
        a2.setApproverId(2L);
        a2.setStatus(ApprovalStatus.PENDING);
        documentDao.getApprovalDao().addDocumentApproval(a2);

        assertEquals(2, documentDao.getApprovalDao().findApprovalsByDocument(doc.getId()).size());

        documentDao.deleteDocument(doc.getId());

        List<DocumentApproval> remaining = documentDao.getApprovalDao().findApprovalsByDocument(doc.getId());
        assertEquals(0, remaining.size(), "Все этапы согласования должны быть автоматически удалены вместе с документом (композиция)");
    }
}