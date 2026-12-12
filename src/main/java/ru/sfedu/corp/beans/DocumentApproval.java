package ru.sfedu.corp.beans;
import java.time.LocalDateTime;

public class DocumentApproval {
    private Integer id;
    private Integer orderIndex;
    private ApprovalStatus status;
    private String comment;
    private LocalDateTime decidedAt;

    public Integer getDocumentId() {
        return documentId;
    }

    public Integer getApproverId() {
        return approverId;
    }

    public void setApproverId(Integer approverId) {
        this.approverId = approverId;
    }

    public void setDocumentId(Integer documentId) {
        this.documentId = documentId;
    }

    private Integer documentId;
    private Integer approverId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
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
