package ru.sfedu.corp.beans;

import java.time.LocalDateTime;

public class EquipmentRequest {
    private Long id;
    private EquipmentRequestKind kind;
    private String description;
    private EquipmentRequestStatus status;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EquipmentRequestKind getKind() {
        return kind;
    }

    public void setKind(EquipmentRequestKind kind) {
        this.kind = kind;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EquipmentRequestStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
