package com.taskmanager.dao;

import com.taskmanager.model.Notification;
import com.taskmanager.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Xử lý các thao tác cơ sở dữ liệu liên quan đến Notification,
 * bao gồm CRUD và truy vấn thông báo theo người dùng.
 */
public class NotificationDAO {

    private static final Logger log = LoggerFactory.getLogger(NotificationDAO.class);

    /**
     * Tạo thông báo mới
     *
     * @param notification Thông báo cần tạo
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean createNotification(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, message, is_read, created_at, related_task_id, related_project_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, notification.getUserId());
            stmt.setString(2, notification.getMessage());
            stmt.setBoolean(3, notification.isRead());
            stmt.setTimestamp(4, Timestamp.valueOf(notification.getCreatedAt()));

            if (notification.getRelatedTaskId() > 0) {
                stmt.setInt(5, notification.getRelatedTaskId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            if (notification.getRelatedProjectId() > 0) {
                stmt.setInt(6, notification.getRelatedProjectId());
            } else {
                stmt.setNull(6, Types.INTEGER);
            }

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    notification.setNotificationId(generatedKeys.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            log.error("failed to insert notification", e);
        }

        return false;
    }

    /**
     * Lấy danh sách thông báo theo userId
     *
     * @param userId ID của người dùng
     * @return Danh sách thông báo
     */
    public List<Notification> getNotificationsByUser(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }

        } catch (SQLException e) {
            log.error("failed to get notifications by user", e);
        }

        return notifications;
    }

    /**
     * Đánh dấu thông báo là đã đọc
     *
     * @param notificationId ID của thông báo
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean markAsRead(int notificationId) {
        String sql = "UPDATE notifications SET is_read = true WHERE notification_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notificationId);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            log.error("failed to mark as read", e);
            return false;
        }
    }

    /**
     * Ánh xạ ResultSet sang Notification
     *
     * @param rs ResultSet chứa dữ liệu thông báo
     * @return Đối tượng Notification
     * @throws SQLException nếu có lỗi
     */
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getInt("notification_id"));
        notification.setUserId(rs.getInt("user_id"));
        notification.setMessage(rs.getString("message"));
        notification.setRead(rs.getBoolean("is_read"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            notification.setCreatedAt(createdAt.toLocalDateTime());
        }

        notification.setRelatedTaskId(rs.getInt("related_task_id"));
        notification.setRelatedProjectId(rs.getInt("related_project_id"));

        return notification;
    }
}