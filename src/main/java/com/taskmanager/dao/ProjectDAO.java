package com.taskmanager.dao;

import com.taskmanager.model.Project;
import com.taskmanager.model.User;
import com.taskmanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Xử lý cơ sở dữ liệu liên quan đến project, bao gồm
 * CRUD và query
 */
public class ProjectDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectDAO.class);
    private final UserDAO userDAO = new UserDAO();

    /**
     * Tạo Project
     *
     * @param project: Đối tượng project
     * @return true: thành công, false: thất bại
     */
    public boolean createProject(Project project) {
        logger.info("Creating project: name='{}' by userId={}", project.getProjectName(), project.getCreatedBy());
        String sql = "INSERT INTO projects (project_name, description, status, created_by) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, project.getProjectName());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getStatus());
            stmt.setInt(4, project.getCreatedBy());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    project.setProjectId(generatedKeys.getInt(1));
                }
                logger.info("Created project successfully with id={}", project.getProjectId());
                return true;
            } else {
                logger.warn("No rows affected when creating project '{}'", project.getProjectName());
            }
            
        } catch (SQLException e) {
            logger.error("Failed to create project '{}'", project.getProjectName(), e);
        }
        
        return false;
    }

    /**
     * Get tất cả project
     *
     * @return Tất cả danh sách
     */
    public List<Project> getAllProjects() {
        logger.debug("Fetching all projects");
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Project project = mapResultSetToProject(rs);
                User createdByUser = userDAO.getUserById(project.getCreatedBy());
                project.setCreatedByUser(createdByUser);
                projects.add(project);
            }
            logger.info("Loaded {} projects", projects.size());
            
        } catch (SQLException e) {
            logger.error("Failed to fetch projects", e);
        }
        
        return projects;
    }
    
    /**
     * Tìm Project detail theo ID
     * 
     * @param projectId: ID project cần tìm
     * @return trả về dự án hoặc null nếu không thấy
     */
    public Project getProjectById(int projectId) {
        logger.debug("Fetching project by id={}", projectId);
        String sql = "SELECT * FROM projects WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Project project = mapResultSetToProject(rs);
                User createdByUser = userDAO.getUserById(project.getCreatedBy());
                project.setCreatedByUser(createdByUser);
                logger.debug("Project found for id={}", projectId);
                return project;
            } else {
                logger.warn("No project found for id={}", projectId);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to fetch project id={}", projectId, e);
        }
        
        return null;
    }
    
    /**
     * Cập nhập Project
     * 
     * @param project và thông tin cần được cập nhập
     * @return trả về true: thành công, false: thất bại
     */
    public boolean updateProject(Project project) {
        logger.info("Updating project id={} (name='{}')", project.getProjectId(), project.getProjectName());
        String sql = "UPDATE projects SET project_name = ?, description = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, project.getProjectName());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getStatus());
            stmt.setInt(4, project.getProjectId());
            
            boolean result = stmt.executeUpdate() > 0;
            if (result) {
                logger.info("Project id={} updated successfully", project.getProjectId());
            } else {
                logger.warn("No rows updated for project id={}", project.getProjectId());
            }
            return result;
            
        } catch (SQLException e) {
            logger.error("Failed to update project id={}", project.getProjectId(), e);
            return false;
        }
    }
    
    /**
     * Xóa Project ra khỏi danh sách
     *
     * @param projectId ID project cần xóa
     * @return trả về true: thành công, false: thất bại
     */
    public boolean deleteProject(int projectId) {
        logger.warn("Deleting project id={}", projectId);
        String sql = "DELETE FROM projects WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            boolean result = stmt.executeUpdate() > 0;
            if (result) {
                logger.info("Deleted project id={} successfully", projectId);
            } else {
                logger.warn("No project deleted for id={}", projectId);
            }
            return result;
            
        } catch (SQLException e) {
            logger.error("Failed to delete project id={}", projectId, e);
            return false;
        }
    }

    /**
     * Ánh xạ một hàng ResultSet vào Project
     *
     * @param rs ResultSet chứa Project
     * @return đối tượng Project
     * @throws SQLException nếu xảy ra lỗi
     */
    private Project mapResultSetToProject(ResultSet rs) throws SQLException {
        Project project = new Project();
        project.setProjectId(rs.getInt("project_id"));
        project.setProjectName(rs.getString("project_name"));
        project.setDescription(rs.getString("description"));
        project.setStatus(rs.getString("status"));
        project.setCreatedBy(rs.getInt("created_by"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            project.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            project.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return project;
    }
}