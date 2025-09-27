package com.taskmanager.model;

import java.time.LocalDateTime;

/**
 * Các Project chứa nhiều tasks và có dữ liệu liên quan như
 * mô tả, trạng thái và thông tin
 */
public class Project {
    
    // Project fields
    private int projectId;
    private String projectName;
    private String description;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int createdBy;
    private User createdByUser;
    
    // Trang thái
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_ON_HOLD = "On Hold";
    public static final String STATUS_CANCELLED = "Cancelled";
    
    // Constructors
    public Project() {}
    
    public Project(String projectName, String description, int createdBy) {
        this.projectName = projectName;
        this.description = description;
        this.createdBy = createdBy;
        this.status = STATUS_ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    
    public User getCreatedByUser() { return createdByUser; }
    public void setCreatedByUser(User createdByUser) { this.createdByUser = createdByUser; }
    
    @Override
    public String toString() {
        return projectName;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Project project = (Project) obj;
        return projectId == project.projectId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(projectId);
    }
}