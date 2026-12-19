package ru.sfedu.corp.beans;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Document {

    // === ПОЛЯ СУЩНОСТИ ===
    private Long id;
    private String title;
    private String type;
    private DocumentStatus status;
    private Boolean template;
    private Boolean archived;
    private String fileUrl;
    private Long ownerId;
    private Long createdById;
    private String comment;
    private String signature;
    private LocalDateTime signedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<DocumentApproval> approvals = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public void setStatus(DocumentStatus status) {
        this.status = status;
    }

    public Boolean getTemplate() {
        return template;
    }

    public void setTemplate(Boolean template) {
        this.template = template;
    }

    public Boolean getArchived() {
        return archived;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public LocalDateTime getSignedAt() {
        return signedAt;
    }

    public void setSignedAt(LocalDateTime signedAt) {
        this.signedAt = signedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void addApproval(DocumentApproval approval) {
        if (approval != null) {
            approval.setDocumentId(this.id);  // связываем часть с целым
            approvals.add(approval);
        }
    }

    public void removeApproval(DocumentApproval approval) {
        approvals.remove(approval);
    }

    public List<DocumentApproval> getApprovals() {
        return new ArrayList<>(approvals);
    }

    public void setApprovals(List<DocumentApproval> approvals) {
        this.approvals = approvals != null ? new ArrayList<>(approvals) : new ArrayList<>();
    }
}