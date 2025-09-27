-- Task Manager Database Schema
-- MySQL database schema for the Task Management application

-- Create database
CREATE DATABASE IF NOT EXISTS task_manager;
USE task_manager;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- In production, use bcrypt or similar hashing
    email VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    role VARCHAR(20) DEFAULT 'user', -- 'admin', 'user', 'manager'
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Projects table
CREATE TABLE IF NOT EXISTS projects (
    project_id INT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(100) NOT NULL,
    description TEXT,
    status VARCHAR(20) DEFAULT 'Active', -- 'Active', 'Completed', 'On Hold', 'Cancelled'
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE RESTRICT
);

-- Tasks table
CREATE TABLE IF NOT EXISTS tasks (
    task_id INT AUTO_INCREMENT PRIMARY KEY,
    task_name VARCHAR(100) NOT NULL,
    description TEXT,
    status VARCHAR(20) DEFAULT 'To Do', -- 'To Do', 'In Progress', 'Testing', 'Completed', 'Cancelled'
    priority VARCHAR(10) DEFAULT 'Medium', -- 'Low', 'Medium', 'High', 'Urgent'
    project_id INT NOT NULL,
    assigned_to INT NULL, -- Can be null for unassigned tasks
    created_by INT NOT NULL,
    due_date TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE RESTRICT
);

-- Task comments table (optional for future enhancement)
CREATE TABLE IF NOT EXISTS comments (
    comment_id INT AUTO_INCREMENT PRIMARY KEY,
    task_id INT NOT NULL,
    user_id INT,
    comment_text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES tasks(task_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message VARCHAR(255) NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    related_task_id INT,
    related_project_id INT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (related_task_id) REFERENCES tasks(task_id) ON DELETE CASCADE,
    FOREIGN KEY (related_project_id) REFERENCES projects(project_id) ON DELETE CASCADE
);

-- Indexes for better performance
CREATE INDEX idx_tasks_project_id ON tasks(project_id);
CREATE INDEX idx_tasks_assigned_to ON tasks(assigned_to);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
CREATE INDEX idx_projects_created_by ON projects(created_by);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_comments_task_id ON comments(task_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);


-- Sample data for testing
INSERT INTO users (username, password, email, first_name, last_name, role)
VALUES
    ('bqminh', '$2a$12$0oIA2IlYF7PSnYt0rKcayO/qJ8cI4xJg9PLpa5fnl1v1OcpU6U0Ii', '24410192@taskmanager.com', 'Minh', 'Bạch Quang', 'admin'),
    ('ndtrung', '$2a$12$2i5/QdqplNCb5vHJNf9wOu2gYdSN2bIyV61Xp3uCfvsdqQdYVu4d.', '24410246@taskmanager.com', 'Trưng', 'Nguyễn Đình', 'manager'),
    ('nvmquan', '$2a$12$vkIo7.OrfjT473Qlr6huROR0xVERPOxO9altAb0KitVv8AFGg9sm6', '24410216@taskmanager.com', 'Quân', 'Nguyễn Võ Minh', 'manager'),
    ('nphung', '$2a$12$Erozw3lyZz2Q0hxl4PIws.ghZjFGiVh8uSQmSnFKKCcc2IFmeRHhO', '24410169@taskmanager.com', 'Hùng', 'Nguyễn Phi', 'user'),
    ('nsvinh', '$2a$12$2aj40JBJzKVUlb9ejCbBFOHqF4RdTuutBUdVak4IJN7PawiLF86TK', '24410257@taskmanager.com', 'Vinh', 'Nguyễn Sơn', 'user');


INSERT INTO projects (project_name, description, status, created_by)
VALUES
    ('Hệ thống quản lý công việc', 'Xây dựng ứng dụng quản lý dự án và công việc nội bộ cho công ty.', 'Active', 1),
    ('Website thương mại điện tử', 'Phát triển website bán hàng trực tuyến với tích hợp thanh toán.', 'Active', 2),
    ('Ứng dụng di động đặt vé xe', 'Ứng dụng Android/iOS cho phép người dùng đặt vé xe khách trực tuyến.', 'On Hold', 3),
    ('Hệ thống CRM cho doanh nghiệp', 'Quản lý khách hàng và quy trình bán hàng.', 'Completed', 1);


INSERT INTO tasks (task_name, description, status, priority, project_id, assigned_to, created_by, due_date)
VALUES
    ('Xây dựng chức năng quản lý người dùng', 'Thêm/sửa/xóa người dùng trong hệ thống.', 'In Progress', 'High', 1, 5, 1, '2025-10-20 15:00:00'),
    ('Phát triển API đăng nhập', 'API xác thực bằng JWT.', 'Completed', 'High', 1, 3, 1, '2025-09-28 09:00:00'),
    ('Viết tài liệu hướng dẫn sử dụng', 'Chuẩn bị file PDF hướng dẫn cho người dùng.', 'To Do', 'Low', 1, 5, 1, '2025-11-10 17:00:00');

INSERT INTO tasks (task_name, description, status, priority, project_id, assigned_to, created_by, due_date)
VALUES
    ('Xây dựng trang sản phẩm chi tiết', 'Hiển thị thông tin sản phẩm, hình ảnh, giá, đánh giá.', 'In Progress', 'Medium', 2, 2, 2, '2025-10-30 18:00:00'),
    ('Viết unit test cho chức năng giỏ hàng', 'Đảm bảo logic giỏ hàng hoạt động đúng.', 'To Do', 'Medium', 2, 3, 2, '2025-11-02 09:00:00'),
    ('Tối ưu SEO cho website', 'Thêm meta tags, sitemap, và tối ưu tốc độ tải trang.', 'To Do', 'Low', 2, 1, 2, '2025-11-20 12:00:00');

INSERT INTO tasks (task_name, description, status, priority, project_id, assigned_to, created_by, due_date)
VALUES
    ('Thiết kế giao diện ứng dụng di động', 'Giao diện Android/iOS với Flutter.', 'On Hold', 'High', 3, 4, 3, '2025-12-05 11:00:00'),
    ('Tạo module quản lý chuyến xe', 'Thêm/xóa/sửa thông tin chuyến xe.', 'On Hold', 'Medium', 3, 3, 3, '2025-12-07 14:00:00'),
    ('Tích hợp bản đồ Google Maps', 'Cho phép hiển thị vị trí bến xe và chuyến đi.', 'On Hold', 'High', 3, NULL, 3, '2025-12-10 16:30:00');

INSERT INTO tasks (task_name, description, status, priority, project_id, assigned_to, created_by, due_date)
VALUES
    ('Xây dựng báo cáo doanh số', 'Thống kê và biểu đồ theo tháng.', 'Completed', 'Medium', 4, 1, 1, '2025-09-15 16:00:00'),
    ('Tích hợp gửi email tự động', 'Gửi email chăm sóc khách hàng.', 'Completed', 'High', 4, 2, 1, '2025-09-20 10:00:00'),
    ('Đào tạo nhân viên sử dụng CRM', 'Tổ chức buổi training online.', 'Completed', 'Low', 4, 4, 1, '2025-09-25 09:00:00');


INSERT INTO comments (task_id, user_id, comment_text)
VALUES
    (7, 3, 'Mình đã xong phần thêm và sửa người dùng, còn chức năng phân quyền.'),
    (7, 1, 'OK, hãy bổ sung phân quyền theo vai trò.'),
    (8, 2, 'API đăng nhập hoạt động ổn, đã test thành công.'),
    (9, 4, 'Mình đang viết tài liệu, cần ảnh minh họa từ UI.'),
    (1, 2, 'Dashboard đã hoàn thiện phần biểu đồ công việc.');

INSERT INTO comments (task_id, user_id, comment_text)
VALUES
    (10, 2, 'Trang sản phẩm chi tiết cần thêm phần đánh giá sao.'),
    (11, 3, 'Đã viết 5 test case cho giỏ hàng, còn thiếu trường hợp thanh toán.'),
    (12, 1, 'SEO cần bổ sung robots.txt để Google index.');

INSERT INTO comments (task_id, user_id, comment_text)
VALUES
    (13, 4, 'Mình đang tạo wireframe cho app Flutter.'),
    (14, 2, 'Module quản lý chuyến xe cần bổ sung trường giá vé.'),
    (15, 3, 'Google Maps cần API key, mình sẽ đăng ký.');

INSERT INTO comments (task_id, user_id, comment_text)
VALUES
    (16, 1, 'Báo cáo doanh số hiển thị đúng số liệu theo tháng.'),
    (17, 2, 'Email gửi thành công, nhưng cần template HTML đẹp hơn.'),
    (18, 4, 'Buổi đào tạo hoàn thành, nhân viên phản hồi tích cực.');


INSERT INTO notifications (user_id, message, is_read, related_task_id, related_project_id)
VALUES
    (2, 'Bạn được giao nhiệm vụ: Thiết kế giao diện người dùng', FALSE, 1, 1),
    (3, 'Nhiệm vụ Cấu hình cơ sở dữ liệu đã hoàn thành', TRUE, 2, 1),
    (1, 'Bạn được giao nhiệm vụ: Phát triển chức năng giỏ hàng', FALSE, 3, 2),
    (4, 'Nhiệm vụ Tích hợp cổng thanh toán VNPay đang ở trạng thái Testing', FALSE, 4, 2),
    (2, 'Dự án Hệ thống CRM cho doanh nghiệp đã được đánh dấu Completed', TRUE, NULL, 4);
