package com.taskmanager.dao;

import com.taskmanager.model.Comment;
import com.taskmanager.model.User;
import com.taskmanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Xử lý các thao tác cơ sở dữ liệu liên quan đến Comment,
 * bao gồm CRUD và truy vấn bình luận theo task.
 */
public class CommentDAO {

    private static final Logger logger = LoggerFactory.getLogger(CommentDAO.class);
    private final UserDAO userDAO = new UserDAO();

    /**
     * Tạo bình luận mới
     *
     * @param comment Bình luận cần tạo
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean createComment(Comment comment) {
        logger.info("Creating comment for taskId={} by userId={}", comment.getTaskId(), comment.getUserId());
        String sql = "INSERT INTO comments (task_id, user_id, comment_text, created_at) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, comment.getTaskId());
            stmt.setInt(2, comment.getUserId());
            stmt.setString(3, comment.getCommentText());
            stmt.setTimestamp(4, Timestamp.valueOf(comment.getCreatedAt()));

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    comment.setCommentId(generatedKeys.getInt(1));
                }
                logger.info("Created comment successfully: commentId={}", comment.getCommentId());
                return true;
            } else {
                logger.warn("No rows affected when creating comment for taskId={}", comment.getTaskId());
            }

        } catch (SQLException e) {
            logger.error("Failed to create comment for taskId={}", comment.getTaskId(), e);
        }

        return false;
    }

    /**
     * Lấy danh sách bình luận theo taskId
     *
     * @param taskId ID của task
     * @return Danh sách bình luận
     */
    public List<Comment> getCommentsByTask(int taskId) {
        logger.debug("Fetching comments for taskId={}", taskId);
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT * FROM comments WHERE task_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, taskId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Comment comment = mapResultSetToComment(rs);
                User user = userDAO.getUserById(comment.getUserId());
                comment.setUser(user);
                comments.add(comment);
            }
            logger.info("Loaded {} comments for taskId={}", comments.size(), taskId);

        } catch (SQLException e) {
            logger.error("Error fetching comments for taskId={}", taskId, e);
        }

        return comments;
    }

    /**
     * Xóa bình luận
     *
     * @param commentId ID của bình luận
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean deleteComment(int commentId) {
        logger.warn("Deleting commentId={}", commentId);
        String sql = "DELETE FROM comments WHERE comment_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, commentId);
            boolean result = stmt.executeUpdate() > 0;
            if (result) {
                logger.info("Deleted commentId={} successfully", commentId);
            } else {
                logger.warn("No comment deleted for commentId={}", commentId);
            }
            return result;

        } catch (SQLException e) {
            logger.error("Failed to delete commentId={}", commentId, e);
            return false;
        }
    }

    /**
     * Ánh xạ ResultSet sang TaskComment
     *
     * @param rs ResultSet chứa dữ liệu bình luận
     * @return Đối tượng TaskComment
     * @throws SQLException nếu có lỗi
     */
    private Comment mapResultSetToComment(ResultSet rs) throws SQLException {
        Comment comment = new Comment();
        comment.setCommentId(rs.getInt("comment_id"));
        comment.setTaskId(rs.getInt("task_id"));
        comment.setUserId(rs.getInt("user_id"));
        comment.setCommentText(rs.getString("comment_text"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            comment.setCreatedAt(createdAt.toLocalDateTime());
        }

        return comment;
    }

    // ===== KPI helpers =====
    public int countCommentsByProject(int projectId) {
        String sql = "SELECT COUNT(*) FROM comments c JOIN tasks t ON c.task_id = t.task_id WHERE t.project_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("countCommentsByProject failed for projectId={}", projectId, e);
        }
        return 0;
    }

    /**
     * @return int[]{taskId, commentCount} or null if none
     */
    public int[] findTaskWithMostCommentsByProject(int projectId) {
        String sql = "SELECT t.task_id, COUNT(c.comment_id) AS cnt FROM tasks t LEFT JOIN comments c ON t.task_id = c.task_id WHERE t.project_id = ? GROUP BY t.task_id ORDER BY cnt DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new int[]{rs.getInt(1), rs.getInt(2)};
            }
        } catch (SQLException e) {
            logger.error("findTaskWithMostCommentsByProject failed for projectId={}", projectId, e);
        }
        return null;
    }
}