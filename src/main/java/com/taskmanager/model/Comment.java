package com.taskmanager.model;

import java.time.LocalDateTime;

/**
 * Lớp đại diện cho bình luận trên task trong hệ thống
 * TaskComment cho phép người dùng thêm ghi chú hoặc trao đổi thông tin
 * liên quan đến một task cụ thể.
 */
public class Comment {

    // Comment fields
    private int commentId;
    private int taskId;
    private int userId;
    private String commentText;
    private LocalDateTime createdAt;

    // Related objects
    private User user;

    // Constructors
    public Comment() {}

    public Comment(int taskId, int userId, String commentText) {
        this.taskId = taskId;
        this.userId = userId;
        this.commentText = commentText;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getCommentId() { return commentId; }
    public void setCommentId(int commentId) { this.commentId = commentId; }

    public int getTaskId() { return taskId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCommentText() { return commentText; }
    public void setCommentText(String commentText) { this.commentText = commentText; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    @Override
    public String toString() {
        return commentText + " (by " + (user != null ? user.getFullName() : userId) + " at " + createdAt + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Comment comment = (Comment) obj;
        return commentId == comment.commentId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(commentId);
    }
}