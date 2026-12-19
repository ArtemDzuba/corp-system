package ru.sfedu.corp.beans;
import java.time.LocalDateTime;

public class DocumentApproval {
    private Long id;
    private Long orderIndex;
    private ApprovalStatus status;
    private String comment;
    private LocalDateTime decidedAt;

    public Long getDocumentId() {
        return documentId;
    }

    public Long getApproverId() {
        return approverId;
    }

    public void setApproverId(Long approverId) {
        this.approverId = approverId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    private Long documentId;
    private Long approverId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Long orderIndex) {
        this.orderIndex = orderIndex;
    }

    public ApprovalStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalStatus status) {
        this.status = status;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }

    public void setDecidedAt(LocalDateTime decidedAt) {
        this.decidedAt = decidedAt;
    }
}
