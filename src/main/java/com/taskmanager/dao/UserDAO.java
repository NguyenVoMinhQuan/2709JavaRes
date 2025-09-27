package com.taskmanager.dao;

import com.taskmanager.model.User;
import com.taskmanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Xử lý tất cả các thao tác cơ sở dữ liệu liên quan đến User, bao gồm:
 * Auth, quản lý User và query
 */
public class UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);

    /**
     * Auth của User: username and password
     *
     * @param username của User
     * @param password của User
     * @return User auth, null
     */
    public User authenticate(String username, String password) {
        logger.info("Authenticating user: {}", username);
        String sql = "SELECT * FROM users WHERE username = ? AND active = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String hashedPassword = rs.getString("password");

                // Kiểm tra password nhập vào
                if (BCrypt.checkpw(password, hashedPassword)) {
                    logger.info("Authentication successful for user: {}", username);
                    return mapResultSetToUser(rs);
                } else {
                    logger.warn("Authentication failed for user: {} - invalid password", username);
                }
            } else {
                logger.warn("Authentication failed for user: {} - user not found or inactive", username);
            }

        } catch (SQLException e) {
            logger.error("Database error during authentication for user: {}", username, e);
        }

        return null;
    }


    /**
     * Tạo User
     *
     * @param user cần tạo
     * @return true: thành công, false: thất bại
     */
    public boolean createUser(User user) {
        logger.info("Creating user: {}", user.getUsername());
        String sql = "INSERT INTO users (username, password, email, first_name, last_name, role, active) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Hash mật khẩu trước khi lưu
            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());

            stmt.setString(1, user.getUsername());
            stmt.setString(2, hashedPassword);
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getFirstName());
            stmt.setString(5, user.getLastName());
            stmt.setString(6, user.getRole());
            stmt.setBoolean(7, user.isActive());

            boolean result = stmt.executeUpdate() > 0;
            if (result) {
                logger.info("User created: {}", user.getUsername());
            } else {
                logger.warn("User creation had no effect for: {}", user.getUsername());
            }
            return result;

        } catch (SQLException e) {
            logger.error("Failed to create user: {}", user.getUsername(), e);
            return false;
        }
    }

    /**
     * Get danh sách User
     *
     * @return danh sách User
     */
    public List<User> getAllUsers() {
        logger.debug("Fetching all active users");
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY username";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            logger.info("Loaded {} active users", users.size());

        } catch (SQLException e) {
            logger.error("Failed to fetch users", e);
        }

        return users;
    }

    /**
     * Tìm theo ID User
     *
     * @param userId: ID cần tìm
     * @return User hoặc null nếu không thấy
     */
    public User getUserById(int userId) {
        logger.debug("Fetching user by id: {}", userId);
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                logger.debug("User found for id: {}", userId);
                return mapResultSetToUser(rs);
            } else {
                logger.warn("No user found for id: {}", userId);
            }

        } catch (SQLException e) {
            logger.error("Failed to fetch user by id: {}", userId, e);
        }

        return null;
    }

    /**
     * Cập nhập thông tin User
     *
     * @param user và thông tin cần cập nhật
     * @return true: thành công, false: thất bại
     */
    public boolean updateUser(User user) {
        logger.info("Updating user id={} (username={})", user.getUserId(), user.getUsername());
        String sql = "UPDATE users SET username = ?, email = ?, first_name = ?, last_name = ?, role = ?, active = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getFirstName());
            stmt.setString(4, user.getLastName());
            stmt.setString(5, user.getRole());
            stmt.setBoolean(6, user.isActive());
            stmt.setInt(7, user.getUserId());

            boolean result = stmt.executeUpdate() > 0;
            if (result) {
                logger.info("Updated user id={} successfully", user.getUserId());
            } else {
                logger.warn("No rows updated for user id={}", user.getUserId());
            }
            return result;

        } catch (SQLException e) {
            logger.error("Failed to update user id=" + user.getUserId(), e);
            return false;
        }
    }

    /**
     * Ánh xạ một hàng ResultSet vào Project
     *
     * @param rs ResultSet chứa User
     * @return đối tượng User
     * @throws SQLException nếu xảy ra lỗi
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        return user;
    }
}