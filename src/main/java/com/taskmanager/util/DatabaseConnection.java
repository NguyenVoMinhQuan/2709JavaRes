package com.taskmanager.util;

import java.sql.*;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lớp tiện ích hỗ trợ kết nối cơ sở dữ liệu
 *
 * - Quản lý việc kết nối đến MySQL
 *
 * Cấu hình mặc định:
 * - Tên cơ sở dữ liệu: task_manager
 * - Máy chủ: localhost:3306
 * - Tài khoản: root / mật khẩu rỗng (cần đổi khi dùng cho môi trường
 * production)
 * docker run -d --name task_manager_db -p 3306:3306 -e
 * MARIADB_ALLOW_EMPTY_ROOT_PASSWORD=yes mariadb:lts
 */
public class DatabaseConnection {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);

    // Các hằng số cấu hình kết nối cơ sở dữ liệu
    private static final String DB_URL = "jdbc:mysql://localhost:3306/task_manager";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    // Thuộc tính kết nối để tối ưu hiệu năng và bảo mật
    private static final Properties CONNECTION_PROPS = new Properties();

    static {
        CONNECTION_PROPS.setProperty("user", DB_USER);
        CONNECTION_PROPS.setProperty("password", DB_PASSWORD);
        CONNECTION_PROPS.setProperty("useSSL", "false");
        CONNECTION_PROPS.setProperty("serverTimezone", "UTC");
        CONNECTION_PROPS.setProperty("allowPublicKeyRetrieval", "true");
    }

    /**
     * Tạo và trả về một kết nối đến cơ sở dữ liệu
     *
     * @return Đối tượng Connection
     * @throws SQLException nếu không thể kết nối
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DB_DRIVER);
            Connection conn = DriverManager.getConnection(DB_URL, CONNECTION_PROPS);
            return conn;
        } catch (ClassNotFoundException e) {
            logger.error("JDBC Driver class not found", e);
            throw new SQLException("MySQL JDBC Driver not found", e);
        } catch (SQLException e) {
            logger.error("Failed to get database connection to {}", DB_URL, e);
            throw e;
        }
    }

    /**
     * Kiểm tra thử kết nối đến cơ sở dữ liệu
     *
     * @throws SQLException nếu kiểm tra thất bại
     */
    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                logger.info("Database connection test successful");
            } else {
                logger.warn("Database connection test returned a null or closed connection");
            }
        }
    }

    /**
     * Đóng an toàn các tài nguyên cơ sở dữ liệu (nếu có)
     *
     * @param conn Connection cần đóng
     * @param stmt Statement cần đóng
     * @param rs   ResultSet cần đóng
     */
    public static void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.warn("Failed to close ResultSet", e);
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                logger.warn("Failed to close Statement", e);
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.warn("Failed to close Connection", e);
            }
        }
    }
}