package ru.sfedu.corp.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import ru.sfedu.corp.beans.DocumentApproval;
import ru.sfedu.corp.beans.ApprovalStatus;
import ru.sfedu.corp.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;

public class DocumentApprovalDaoTest {

    private AbstractDocumentApprovalDao approvalDao;

    @BeforeEach
    void setUp() {
        approvalDao = new AbstractDocumentApprovalDao() {};
    }

    @Test
    @DisplayName("Позитивный тест: добавление этапа согласования")
    void testAddDocumentApproval() {
        DocumentApproval approval = new DocumentApproval();
        approval.setOrderIndex(1L);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setDocumentId(1L);
        approval.setApproverId(1L);

        assertDoesNotThrow(() -> approvalDao.addDocumentApproval(approval));
        assertNotNull(approval.getId(), "ID должен быть автоматически сгенерирован");
    }

    @Test
    @DisplayName("Позитивный тест: добавление нескольких этапов")
    void testAddMultipleApprovals() throws AppException {
        DocumentApproval a1 = new DocumentApproval();
        a1.setOrderIndex(1L);
        a1.setStatus(ApprovalStatus.PENDING);
        a1.setDocumentId(1L);
        a1.setApproverId(1L);
        approvalDao.addDocumentApproval(a1);

        DocumentApproval a2 = new DocumentApproval();
        a2.setOrderIndex(2L);
        a2.setStatus(ApprovalStatus.APPROVED);
        a2.setDocumentId(1L);
        a2.setApproverId(2L);
        approvalDao.addDocumentApproval(a2);

        DocumentApproval a3 = new DocumentApproval();
        a3.setOrderIndex(1L);
        a3.setStatus(ApprovalStatus.PENDING);
        a3.setDocumentId(2L);
        a3.setApproverId(1L);
        approvalDao.addDocumentApproval(a3);

        List<DocumentApproval> all = approvalDao.getAllDocumentApprovals();
        assertEquals(3, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: получение этапа по ID")
    void testGetDocumentApprovalById() throws AppException {
        DocumentApproval approval = new DocumentApproval();
        approval.setOrderIndex(1L);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setComment("Требуется проверка");
        approval.setDocumentId(1L);
        approval.setApproverId(1L);
        approvalDao.addDocumentApproval(approval);

        DocumentApproval found = approvalDao.getDocumentApprovalById(approval.getId());
        assertEquals("Требуется проверка", found.getComment());
    }

    @Test
    @DisplayName("Позитивный тест: получение всех этапов")
    void testGetAllDocumentApprovals() throws AppException {
        DocumentApproval a1 = new DocumentApproval();
        a1.setOrderIndex(1L);
        a1.setStatus(ApprovalStatus.PENDING);
        a1.setDocumentId(1L);
        a1.setApproverId(1L);
        approvalDao.addDocumentApproval(a1);

        DocumentApproval a2 = new DocumentApproval();
        a2.setOrderIndex(2L);
        a2.setStatus(ApprovalStatus.APPROVED);
        a2.setDocumentId(1L);
        a2.setApproverId(2L);
        approvalDao.addDocumentApproval(a2);

        List<DocumentApproval> all = approvalDao.getAllDocumentApprovals();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск этапов по статусу")
    void testFindApprovalsByStatus() throws AppException {
        DocumentApproval a1 = new DocumentApproval();
        a1.setOrderIndex(1L);
        a1.setStatus(ApprovalStatus.PENDING);
        a1.setDocumentId(1L);
        a1.setApproverId(1L);
        approvalDao.addDocumentApproval(a1);

        DocumentApproval a2 = new DocumentApproval();
        a2.setOrderIndex(2L);
        a2.setStatus(ApprovalStatus.APPROVED);
        a2.setDocumentId(1L);
        a2.setApproverId(2L);
        approvalDao.addDocumentApproval(a2);

        DocumentApproval a3 = new DocumentApproval();
        a3.setOrderIndex(3L);
        a3.setStatus(ApprovalStatus.PENDING);
        a3.setDocumentId(2L);
        a3.setApproverId(1L);
        approvalDao.addDocumentApproval(a3);

        List<DocumentApproval> pending = approvalDao.findApprovalsByStatus(ApprovalStatus.PENDING);
        assertEquals(2, pending.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск этапов согласования документа")
    void testFindApprovalsByDocument() throws AppException {
        Long documentId = 1L;

        DocumentApproval a1 = new DocumentApproval();
        a1.setOrderIndex(1L);
        a1.setStatus(ApprovalStatus.PENDING);
        a1.setDocumentId(documentId);
        a1.setApproverId(1L);
        approvalDao.addDocumentApproval(a1);

        DocumentApproval a2 = new DocumentApproval();
        a2.setOrderIndex(2L);
        a2.setStatus(ApprovalStatus.APPROVED);
        a2.setDocumentId(documentId);
        a2.setApproverId(2L);
        approvalDao.addDocumentApproval(a2);

        DocumentApproval a3 = new DocumentApproval();
        a3.setOrderIndex(1L);
        a3.setStatus(ApprovalStatus.PENDING);
        a3.setDocumentId(2L); // Другой документ
        a3.setApproverId(1L);
        approvalDao.addDocumentApproval(a3);

        List<DocumentApproval> docApprovals = approvalDao.findApprovalsByDocument(documentId);
        assertEquals(2, docApprovals.size());
    }

    @Test
    @DisplayName("Позитивный тест: поиск этапов согласующего")
    void testFindApprovalsByApprover() throws AppException {
        Long approverId = 1L;

        DocumentApproval a1 = new DocumentApproval();
        a1.setOrderIndex(1L);
        a1.setStatus(ApprovalStatus.PENDING);
        a1.setDocumentId(1L);
        a1.setApproverId(approverId);
        approvalDao.addDocumentApproval(a1);

        DocumentApproval a2 = new DocumentApproval();
        a2.setOrderIndex(1L);
        a2.setStatus(ApprovalStatus.APPROVED);
        a2.setDocumentId(2L);
        a2.setApproverId(approverId);
        approvalDao.addDocumentApproval(a2);

        DocumentApproval a3 = new DocumentApproval();
        a3.setOrderIndex(1L);
        a3.setStatus(ApprovalStatus.PENDING);
        a3.setDocumentId(1L);
        a3.setApproverId(2L); // Другой согласующий
        approvalDao.addDocumentApproval(a3);

        List<DocumentApproval> approverApprovals = approvalDao.findApprovalsByApprover(approverId);
        assertEquals(2, approverApprovals.size());
    }

    @Test
    @DisplayName("Позитивный тест: обновление этапа")
    void testUpdateDocumentApproval() throws AppException {
        DocumentApproval approval = new DocumentApproval();
        approval.setOrderIndex(1L);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setDocumentId(1L);
        approval.setApproverId(1L);
        approvalDao.addDocumentApproval(approval);

        approval.setStatus(ApprovalStatus.APPROVED);
        approval.setComment("Согласовано");
        approval.setDecidedAt(LocalDateTime.now());
        assertDoesNotThrow(() -> approvalDao.updateDocumentApproval(approval));

        DocumentApproval updated = approvalDao.getDocumentApprovalById(approval.getId());
        assertEquals(ApprovalStatus.APPROVED, updated.getStatus());
        assertEquals("Согласовано", updated.getComment());
    }

    @Test
    @DisplayName("Позитивный тест: удаление этапа")
    void testDeleteDocumentApproval() throws AppException {
        DocumentApproval approval = new DocumentApproval();
        approval.setOrderIndex(1L);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setDocumentId(1L);
        approval.setApproverId(1L);
        approvalDao.addDocumentApproval(approval);

        Long approvalId = approval.getId();
        assertDoesNotThrow(() -> approvalDao.deleteDocumentApproval(approvalId));
        assertThrows(AppException.class, () -> approvalDao.getDocumentApprovalById(approvalId));
    }

    @Test
    @DisplayName("Негативный тест: поиск несуществующего этапа по ID")
    void testGetDocumentApprovalByIdNotFound() {
        assertThrows(AppException.class, () -> approvalDao.getDocumentApprovalById(999));
    }

    @Test
    @DisplayName("Негативный тест: поиск этапов несуществующего документа")
    void testFindApprovalsByDocumentNotFound() throws AppException {
        List<DocumentApproval> approvals = approvalDao.findApprovalsByDocument(999);
        assertEquals(0, approvals.size()); // Пустой список, не исключение
    }

    @Test
    @DisplayName("Негативный тест: поиск этапов несуществующего согласующего")
    void testFindApprovalsByApproverNotFound() throws AppException {
        List<DocumentApproval> approvals = approvalDao.findApprovalsByApprover(999);
        assertEquals(0, approvals.size());
    }

    @Test
    @DisplayName("Негативный тест: обновление несуществующего этапа")
    void testUpdateNonExistentApproval() {
        DocumentApproval approval = new DocumentApproval();
        approval.setId(999L);
        approval.setOrderIndex(1L);
        approval.setStatus(ApprovalStatus.PENDING);

        assertThrows(AppException.class, () -> approvalDao.updateDocumentApproval(approval));
    }

    @Test
    @DisplayName("Негативный тест: удаление несуществующего этапа")
    void testDeleteNonExistentApproval() {
        assertThrows(AppException.class, () -> approvalDao.deleteDocumentApproval(999));
    }
}