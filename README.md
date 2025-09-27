# Task Manager - Java Swing Desktop Application

A comprehensive task management desktop application built with Java Swing and MySQL database integration. This application provides a clean, professional interface for managing projects, tasks, and user assignments.

## Features

### Core Functionality
- **User Authentication**: Secure login system with role-based access control
- **Project Management**: Create, edit, and manage projects with status tracking
- **Task Management**: Complete CRUD operations for tasks with priority levels
- **User Assignment**: Assign tasks to users and track progress
- **Dashboard**: Overview with statistics and recent activity
- **Admin Panel**: User management for administrators

### User Interface
- Clean, professional Swing GUI with modern styling
- Tabbed interface for easy navigation
- Data tables with sorting and filtering capabilities
- Modal dialogs for create/edit operations
- Status bar with user information
- Responsive layout design

### Database Integration
- MySQL database with proper schema design
- Connection pooling for better performance
- DAO pattern for clean data access
- Foreign key relationships with proper constraints
- Sample data for testing

## Technology Stack

- **Java**: Core application development
- **Java Swing**: GUI framework
- **MySQL**: Database management system
- **JDBC**: Database connectivity
- **Maven**: Build automation (recommended)

## Prerequisites

Before running the application, ensure you have the following installed:

1. **Java Development Kit (JDK) 11 or higher**
2. **MySQL Server 8.0 or higher**
3. **MySQL JDBC Driver** (mysql-connector-java)
4. **IDE** (IntelliJ IDEA, Eclipse, or NetBeans recommended)

## Database Setup

1. **Install MySQL Server** and ensure it's running on localhost:3306

2. **Create the database** using the provided schema:
   ```sql
   mysql -u root -p < database/schema.sql
   ```

3. **Update database credentials** in `DatabaseConnection.java`:
   ```java
   private static final String DB_USER = "your_username";
   private static final String DB_PASSWORD = "your_password";
   ```

## Installation & Setup

1. **Clone or download** the project files

2. **Create a new Java project** in your IDE and copy the source files

3. **Add MySQL JDBC Driver** to your project classpath:
   - Download `mysql-connector-java-8.0.33.jar`
   - Add it to your project's libraries/classpath

4. **Configure database connection** in `DatabaseConnection.java`

5. **Compile and run** the application:
   ```bash
   javac -cp ".:mysql-connector-java-8.0.33.jar" src/main/java/com/taskmanager/Main.java
   java -cp ".:mysql-connector-java-8.0.33.jar:src/main/java" com.taskmanager.TaskManager
   ```

## Project Structure

```
src/main/java/com/taskmanager/
├── Main.java                     # Application entry point
├── util/
│   └── DatabaseConnection.java   # Database connection utility
├── model/
│   ├── User.java                 # User entity
│   ├── Project.java              # Project entity
│   └── Task.java                 # Task entity
├── dao/
│   ├── UserDAO.java              # User data access object
│   ├── ProjectDAO.java           # Project data access object
│   └── TaskDAO.java              # Task data access object
└── gui/
    ├── LoginFrame.java           # Login window
    ├── MainFrame.java            # Main application window
    ├── DashboardPanel.java       # Dashboard panel
    ├── ProjectPanel.java         # Project management panel
    ├── TaskPanel.java            # Task management panel
    └── UserPanel.java            # User management panel (admin only)
```

## Usage

### Login
- **Username**: admin
- **Password**: admin123

### Navigation
- **Dashboard**: View statistics and recent tasks
- **Projects**: Manage projects (create, edit, delete)
- **Tasks**: Manage tasks with filtering and assignment
- **Users**: Manage users (admin only)

### Key Features
- **Create Tasks**: Assign to projects and users with due dates
- **Filter Tasks**: By status, assignment, or project
- **User Roles**: Admin, Manager, and User roles with different permissions
- **Status Tracking**: Track task progress through different states

## Database Schema

### Users Table
- `user_id` (Primary Key)
- `username` (Unique)
- `password` (Hashed in production)
- `email` (Unique)
- `first_name`, `last_name`
- `role` (admin, manager, user)
- `active` (Boolean)
- Timestamps

### Projects Table
- `project_id` (Primary Key)
- `project_name`
- `description`
- `status` (Active, Completed, On Hold, Cancelled)
- `created_by` (Foreign Key to Users)
- Timestamps

### Tasks Table
- `task_id` (Primary Key)
- `task_name`
- `description`
- `status` (To Do, In Progress, Testing, Completed, Cancelled)
- `priority` (Low, Medium, High, Urgent)
- `project_id` (Foreign Key to Projects)
- `assigned_to` (Foreign Key to Users)
- `created_by` (Foreign Key to Users)
- `due_date`
- Timestamps

## Configuration

### Database Configuration
Update the following constants in `DatabaseConnection.java`:
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/task_manager";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "password";
```