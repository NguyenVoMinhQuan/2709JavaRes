package com.taskmanager;

import com.taskmanager.gui.LoginFrame;
import com.taskmanager.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * Điểm khởi chạy chính của Task Management
 * 
 *  Ứng dụng này cung cấp một số chức năng của task management:
 * - User authentication and authorization
 * - Tạo Project and quản lý
 * - Task CRUD kèm với user
 * - Swing GUI interface
 * 
 * @author Task Manager Team
 * @version 1.0
 */
public class TaskManager {
    private static final Logger log = LoggerFactory.getLogger(TaskManager.class);
    
    /**
     *  Điểm khởi chạy ứng dụng
     *  Thiết lập giao diện hiển thị, kiểm tra kết nối và login
     */
    public static void main(String[] args) {
        // look and feel
        try {
            com.taskmanager.gui.UiTheme.setupLookAndFeel();
        } catch (Exception e) {
            log.error("Failed to set look and feel: {}", e.getMessage());
        }
        
        // Kiểm tra kết nối CSDL trước khi chạy ứng dụng
        try {
            DatabaseConnection.testConnection();
            log.info("Database connection successful");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Database connection failed: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // Chạy với màn hình đăng nhập tài khoản
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });

    }
}