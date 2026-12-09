package ru.sfedu.corp.beans;

import java.time.LocalDateTime;
import org.bson.types.ObjectId;

public class HistoryContent {
    private String id;
    private String className;
    private LocalDateTime createdDate;
    private String actor;
    private String methodName;
    private String object;
    private HistoryStatus status;

    public HistoryContent(String className, String actor, String methodName, String object, HistoryStatus status) {
        this.id = ObjectId.get().toHexString();
        this.className = className;
        this.createdDate = LocalDateTime.now();
        this.actor = actor;
        this.methodName = methodName;
        this.object = object;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public String getActor() {
        return actor;
    }

    public void setActor(String actor) {
        this.actor = actor;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }

    public HistoryStatus getStatus() {
        return status;
    }

    public void setStatus(HistoryStatus status) {
        this.status = status;
    }
}