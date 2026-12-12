package ru.sfedu.corp.beans;

import java.time.LocalDateTime;

public class EquipmentRequest {
    private Integer id;
    private EquipmentRequestKind kind;
    private String description;
    private EquipmentRequestStatus status;
    private LocalDateTime createdAt;
    private Integer equipmentId;
    private Integer authorId;

    public Integer getEquipmentId() {
        return equipmentId;
    }

    public Integer getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Integer authorId) {
        this.authorId = authorId;
    }

    public void setEquipmentId(Integer equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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
