package com.taskmanager.model;

import java.time.LocalDateTime;

/**
 * Notification được tạo khi có sự kiện quan trọng như task được giao,
 * task quá hạn, hoặc dự án thay đổi trạng thái.
 */
public class Notification {

    // Notification fields
    private int notificationId;
    private int userId;
    private String message;
    private boolean isRead;
    private LocalDateTime createdAt;
    private int relatedTaskId;
    private int relatedProjectId;

    // Constructors
    public Notification() {}

    public Notification(int userId, String message, int relatedTaskId, int relatedProjectId) {
        this.userId = userId;
        this.message = message;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
        this.relatedTaskId = relatedTaskId;
        this.relatedProjectId = relatedProjectId;
    }

    // Getters and Setters
    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getRelatedTaskId() { return relatedTaskId; }
    public void setRelatedTaskId(int relatedTaskId) { this.relatedTaskId = relatedTaskId; }

    public int getRelatedProjectId() { return relatedProjectId; }
    public void setRelatedProjectId(int relatedProjectId) { this.relatedProjectId = relatedProjectId; }

    @Override
    public String toString() {
        return message + " (" + createdAt + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Notification notification = (Notification) obj;
        return notificationId == notification.notificationId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(notificationId);
    }
}