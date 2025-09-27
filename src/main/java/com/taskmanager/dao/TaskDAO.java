package com.taskmanager.dao;

import com.taskmanager.model.*;
import com.taskmanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Xử lý tất cả các thao tác cơ sở dữ liệu liên quan đến Task, bao gồm:
 * Thao tác CRUD, phân công Task và query
 */
public class TaskDAO {

    private static final Logger logger = LoggerFactory.getLogger(TaskDAO.class);
    private final UserDAO userDAO = new UserDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    /**
     * Tạo Task
     *
     * @param task: Đối tượng task
     * @return true: thành công, false: thất bại
     */
    public boolean createTask(Task task) {
        logger.info("Creating task: name='{}', projectId={}, assignedTo={}", task.getTaskName(), task.getProjectId(), task.getAssignedTo());
        String sql = "INSERT INTO tasks (task_name, description, status, priority, project_id, assigned_to, created_by, due_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, task.getTaskName());
            stmt.setString(2, task.getDescription());
            stmt.setString(3, task.getStatus());
            stmt.setString(4, task.getPriority());
            stmt.setInt(5, task.getProjectId());

            if (task.getAssignedTo() > 0) {
                stmt.setInt(6, task.getAssignedTo());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }

            stmt.setInt(7, task.getCreatedBy());

            if (task.getDueDate() != null) {
                stmt.setTimestamp(8, Timestamp.valueOf(task.getDueDate()));
            } else {
                stmt.setNull(8, Types.TIMESTAMP);
            }

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    task.setTaskId(generatedKeys.getInt(1));
                }
                logger.info("Task created successfully with id={}", task.getTaskId());
                if (task.getAssignedTo() > 0) {
                    Notification notification = new Notification(
                            task.getAssignedTo(),
                            "Bạn đã được giao task mới: " + task.getTaskName(),
                            task.getTaskId(),
                            task.getProjectId()
                    );
                    notificationDAO.createNotification(notification);
                    logger.debug("Notification created for userId={} about taskId={}", task.getAssignedTo(), task.getTaskId());
                }
                return true;
            } else {
                logger.warn("No rows affected when creating task '{}'", task.getTaskName());
            }

        } catch (SQLException e) {
            logger.error("Error creating task '{}'", task.getTaskName(), e);
        }

        return false;
    }

    /**
     * Get tất cả danh sách Task
     *
     * @return tất cả Task
     */
    public List<Task> getAllTasks() {
        logger.debug("Fetching all tasks");
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Task task = mapResultSetToTask(rs);
                loadRelatedObjects(task);
                tasks.add(task);
            }
            logger.info("Loaded {} tasks", tasks.size());

        } catch (SQLException e) {
            logger.error("Error retrieving tasks", e);
        }

        return tasks;
    }

    /**
     * Tìm Task theo ID
     *
     * @param projectId: ID task
     * @return Danh sách tasks
     */
    public List<Task> getTasksByProject(int projectId) {
        logger.debug("Fetching tasks for projectId={}", projectId);
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE project_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Task task = mapResultSetToTask(rs);
                loadRelatedObjects(task);
                tasks.add(task);
            }
            logger.info("Loaded {} tasks for projectId={}", tasks.size(), projectId);

        } catch (SQLException e) {
            logger.error("Error fetching tasks for projectId=" + projectId, e);
        }

        return tasks;
    }

    /**
     * Lấy danh sách Task của User
     *
     * @param userId: ID user
     * @return Danh sách tasks
     */
    public List<Task> getTasksByUser(int userId) {
        logger.debug("Fetching tasks assigned to userId={}", userId);
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE assigned_to = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Task task = mapResultSetToTask(rs);
                loadRelatedObjects(task);
                tasks.add(task);
            }
            logger.info("Loaded {} tasks assigned to userId={}", tasks.size(), userId);

        } catch (SQLException e) {
            logger.error("Error fetching tasks assigned to userId={}", userId, e);
        }

        return tasks;
    }

    /**
     * Tìm danh sách chi tiết của task theo ID
     *
     * @param taskId: ID task
     * @return trả về dự án hoặc null nếu không thấy
     */
    public Task getTaskById(int taskId) {
        logger.debug("Fetching task by id={}", taskId);
        String sql = "SELECT * FROM tasks WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, taskId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Task task = mapResultSetToTask(rs);
                loadRelatedObjects(task);
                logger.debug("Task found for id={}", taskId);
                return task;
            } else {
                logger.warn("No task found for id={}", taskId);
            }

        } catch (SQLException e) {
            logger.error("Error fetching task by id={}", taskId, e);
        }

        return null;
    }

    /**
     * Cập nhật Task
     *
     * @param task và thông tin cần được cập nhật
     * @return trả về true: thành công, false: thất bại
     */
    public boolean updateTask(Task task) {
        logger.info("Updating task id={} (name='{}')", task.getTaskId(), task.getTaskName());
        Task oldTask = getTaskById(task.getTaskId());
        if (oldTask == null) {
            logger.warn("Cannot update task id={} because it does not exist", task.getTaskId());
            return false;
        }

        String sql = "UPDATE tasks SET task_name = ?, description = ?, status = ?, priority = ?, assigned_to = ?, due_date = ?, updated_at = CURRENT_TIMESTAMP WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, task.getTaskName());
            stmt.setString(2, task.getDescription());
            stmt.setString(3, task.getStatus());
            stmt.setString(4, task.getPriority());

            if (task.getAssignedTo() > 0) {
                stmt.setInt(5, task.getAssignedTo());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            if (task.getDueDate() != null) {
                stmt.setTimestamp(6, Timestamp.valueOf(task.getDueDate()));
            } else {
                stmt.setNull(6, Types.TIMESTAMP);
            }

            stmt.setInt(7, task.getTaskId());

            boolean success = stmt.executeUpdate() > 0;

            if (success) {
                logger.info("Task id={} updated successfully", task.getTaskId());
                if (task.getAssignedTo() > 0 && task.getAssignedTo() != oldTask.getAssignedTo()) {
                    Notification notification = new Notification(
                            task.getAssignedTo(),
                            "Task '" + task.getTaskName() + "' đã được tái phân công cho bạn.",
                            task.getTaskId(),
                            task.getProjectId()
                    );
                    notificationDAO.createNotification(notification);
                    logger.debug("Reassignment notification created for userId={} taskId={}", task.getAssignedTo(), task.getTaskId());

                    if (oldTask.getAssignedTo() > 0) {
                        Notification oldUserNotification = new Notification(
                                oldTask.getAssignedTo(),
                                "Task '" + task.getTaskName() + "' đã được gỡ khỏi bạn.",
                                task.getTaskId(),
                                task.getProjectId()
                        );
                        notificationDAO.createNotification(oldUserNotification);
                        logger.debug("Removal notification created for previous userId={} taskId={}", oldTask.getAssignedTo(), task.getTaskId());
                    }
                }
                if (!task.getStatus().equals(oldTask.getStatus()) && task.getAssignedTo() > 0) {
                    Notification notification = new Notification(
                            task.getAssignedTo(),
                            "Task '" + task.getTaskName() + "' đã thay đổi trạng thái thành: " + task.getStatus(),
                            task.getTaskId(),
                            task.getProjectId()
                    );
                    notificationDAO.createNotification(notification);
                    logger.debug("Status change notification created for userId={} taskId={} newStatus={}", task.getAssignedTo(), task.getTaskId(), task.getStatus());
                }
            } else {
                logger.warn("No rows updated for task id={}", task.getTaskId());
            }

            return success;

        } catch (SQLException e) {
            logger.error("Failed to update task id={}", task.getTaskId(), e);
            return false;
        }
    }

    /**
     * Xóa Task
     *
     * @param taskId: ID Task
     * @return trả về true: thành công, false: thất bại
     */
    public boolean deleteTask(int taskId) {
        logger.warn("Deleting task id={}", taskId);
        String sql = "DELETE FROM tasks WHERE task_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, taskId);
            boolean result = stmt.executeUpdate() > 0;
            if (result) {
                logger.info("Deleted task id={} successfully", taskId);
            } else {
                logger.warn("No task deleted for id={}", taskId);
            }
            return result;

        } catch (SQLException e) {
            logger.error("Failed to delete task id=" + taskId, e);
            return false;
        }
    }

    /**
     * Tạo thông báo khi có bình luận mới
     *
     * @param comment Bình luận mới được thêm
     * @param task Task liên quan
     */
    public void notifyNewComment(Comment comment, Task task) {
        if (task.getAssignedTo() > 0 && task.getAssignedTo() != comment.getUserId()) {
            Notification notification = new Notification(
                    task.getAssignedTo(),
                    "Bình luận mới trên task '" + task.getTaskName() + "': " + comment.getCommentText(),
                    task.getTaskId(),
                    task.getProjectId()
            );
            notificationDAO.createNotification(notification);
        }
    }

    /**
     * Ánh xạ một hàng ResultSet vào Task
     *
     * @param rs ResultSet chứa Task
     * @return đối tượng Task
     * @throws SQLException nếu xảy ra lỗi
     */
    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setTaskId(rs.getInt("task_id"));
        task.setTaskName(rs.getString("task_name"));
        task.setDescription(rs.getString("description"));
        task.setStatus(rs.getString("status"));
        task.setPriority(rs.getString("priority"));
        task.setProjectId(rs.getInt("project_id"));
        task.setAssignedTo(rs.getInt("assigned_to"));
        task.setCreatedBy(rs.getInt("created_by"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            task.setCreatedAt(createdAt.toLocalDateTime());
        } else {
            task.setCreatedAt(null); // Explicitly set to null if missing
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            task.setUpdatedAt(updatedAt.toLocalDateTime());
        } else {
            task.setUpdatedAt(null);
        }

        Timestamp dueDate = rs.getTimestamp("due_date");
        if (dueDate != null) {
            task.setDueDate(dueDate.toLocalDateTime());
        } else {
            task.setDueDate(null);
        }

        return task;
    }

    /**
     * Tải Project và Users trong một task
     *
     * @param task tải và đối tượng liên quan
     */
    private void loadRelatedObjects(Task task) {
        Project project = projectDAO.getProjectById(task.getProjectId());
        task.setProject(project);

        if (task.getAssignedTo() > 0) {
            User assignedUser = userDAO.getUserById(task.getAssignedTo());
            task.setAssignedUser(assignedUser);
        }

        User createdByUser = userDAO.getUserById(task.getCreatedBy());
        task.setCreatedByUser(createdByUser);
    }

    // ===== KPI helper queries =====
    public int countTasksByProject(int projectId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE project_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("countTasksByProject failed for projectId={}", projectId, e);
        }
        return 0;
    }

    public int countCompletedTasksByProject(int projectId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE project_id = ? AND status = 'Completed'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("countCompletedTasksByProject failed for projectId={}", projectId, e);
        }
        return 0;
    }

    public int countHighPriorityTasksByProject(int projectId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE project_id = ? AND (priority = 'High' OR priority = 'Urgent')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("countHighPriorityTasksByProject failed for projectId={}", projectId, e);
        }
        return 0;
    }

    public int countDistinctAssigneesByProject(int projectId) {
        String sql = "SELECT COUNT(DISTINCT assigned_to) FROM tasks WHERE project_id = ? AND assigned_to IS NOT NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("countDistinctAssigneesByProject failed for projectId={}", projectId, e);
        }
        return 0;
    }

    public Integer findTaskIdWithLongestCompletionByProject(int projectId) {
        // Use TIMESTAMPDIFF in seconds between created_at and updated_at for completed tasks
        String sql = "SELECT task_id FROM tasks WHERE project_id = ? AND status = 'Completed' ORDER BY TIMESTAMPDIFF(SECOND, created_at, updated_at) DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("findTaskIdWithLongestCompletionByProject failed for projectId={}", projectId, e);
        }
        return null;
    }

    public int countTasksByProjectAndStatus(int projectId, String status) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE project_id = ? AND status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setString(2, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("countTasksByProjectAndStatus failed for projectId={}, status={}", projectId, status, e);
        }
        return 0;
    }
}