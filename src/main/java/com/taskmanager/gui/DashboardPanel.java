package com.taskmanager.gui;

import com.taskmanager.dao.ProjectDAO;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.User;
import com.taskmanager.model.Task;
import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panel giao diện Dashboard hiển thị tổng quan và thống kê
 * Bao gồm:
 * - Các chỉ số chính (số dự án, số công việc, công việc của tôi, hoàn thành, quá hạn)
 * - Danh sách công việc gần đây của người dùng hiện tại
 */
public class DashboardPanel extends JPanel {
    
    private final User currentUser;
    private final ProjectDAO projectDAO;
    private final TaskDAO taskDAO;
    
    // Stats labels
    private JLabel totalProjectsLabel;
    private JLabel totalTasksLabel;
    private JLabel myTasksLabel;
    private JLabel completedTasksLabel;
    private JLabel overdueTasksLabel;
    
    // Bảng công việc gần đây
    private JTable recentTasksTable;
    private JScrollPane tableScrollPane;
    
    /**
     * Tạo dashboard panel
     * 
     * @param user đã login
     */
    public DashboardPanel(User user) {
        this.currentUser = user;
        this.projectDAO = new ProjectDAO();
        this.taskDAO = new TaskDAO();
        
        initializeComponents();
        setupLayout();
        loadDashboardData();
    }
    
    /**
     * Khởi tạo các thành phần giao diện
     */
    private void initializeComponents() {
        // Stats labels
        totalProjectsLabel = new JLabel("0");
        totalTasksLabel = new JLabel("0");
        myTasksLabel = new JLabel("0");
        completedTasksLabel = new JLabel("0");
        overdueTasksLabel = new JLabel("0");
        
        // Bảng công việc gần đây
        String[] columnNames = {"Công việc", "Dự án", "Trạng thái", "Độ ưu tiên", "Hạn chót"};
        Object[][] data = {};
        recentTasksTable = new JTable(data, columnNames);
        recentTasksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableUtils.styleTable(recentTasksTable);
        // default alignments
        if (recentTasksTable.getColumnCount() >= 5) {
            TableUtils.alignColumn(recentTasksTable, 0, SwingConstants.LEFT);
            TableUtils.alignColumn(recentTasksTable, 1, SwingConstants.LEFT);
            TableUtils.alignColumn(recentTasksTable, 2, SwingConstants.CENTER);
            TableUtils.alignColumn(recentTasksTable, 3, SwingConstants.CENTER);
            TableUtils.alignColumn(recentTasksTable, 4, SwingConstants.CENTER);
        }
        TableUtils.setPreferredWidths(recentTasksTable, 180, 140, 110, 110, 140);
        tableScrollPane = new JScrollPane(recentTasksTable);
    }

    /**
     * Thiết lập bố cục cho các thành phần trong panel
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel chào mừng
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel welcomeLabel = new JLabel("Xin chào, " + currentUser.getFullName());
        welcomeLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        welcomePanel.add(welcomeLabel);
        
        // Panel thống kê
        JPanel statsPanel = createStatsPanel();
        
        // Panel công việc gần đây
        JPanel recentTasksPanel = createRecentTasksPanel();
        
        // Panel chính
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(statsPanel, BorderLayout.NORTH);
        contentPanel.add(recentTasksPanel, BorderLayout.CENTER);
        
        add(welcomePanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * Tạo panel thống kê
     *
     * @return Panel chứa các chỉ số
     */
    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Thống kê"));

        // Tạo các thẻ thống kê
        statsPanel.add(createStatCard("Tổng dự án", totalProjectsLabel, Color.BLUE));
        statsPanel.add(createStatCard("Tổng công việc", totalTasksLabel, Color.GREEN));
        statsPanel.add(createStatCard("Công việc của tôi", myTasksLabel, Color.ORANGE));
        statsPanel.add(createStatCard("Hoàn thành", completedTasksLabel, Color.CYAN));
        statsPanel.add(createStatCard("Quá hạn", overdueTasksLabel, Color.RED));

        return statsPanel;
    }

    /**
     * Tạo một thẻ thống kê
     *
     * @param title Tiêu đề thẻ
     * @param valueLabel Nhãn hiển thị số liệu
     * @param color Màu sắc chủ đạo
     * @return Panel thẻ thống kê
     */
    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        titleLabel.setForeground(color);
        
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }

    /**
     * Tạo panel hiển thị công việc gần đây
     *
     * @return Panel chứa bảng công việc gần đây
     */
    private JPanel createRecentTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Công việc gần đây"));

        // Configure table
        recentTasksTable.setRowHeight(25);
        recentTasksTable.getTableHeader().setReorderingAllowed(false);
        
        panel.add(tableScrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    /**
     * Tải dữ liệu thống kê và công việc từ cơ sở dữ liệu
     */
    private void loadDashboardData() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // Lấy dữ liệu thống kê
                int totalProjects = projectDAO.getAllProjects().size();
                List<Task> allTasks = taskDAO.getAllTasks();
                List<Task> myTasks = taskDAO.getTasksByUser(currentUser.getUserId());
                
                int completedTasks = (int) allTasks.stream()
                    .filter(task -> Task.STATUS_COMPLETED.equals(task.getStatus()))
                    .count();
                
                int overdueTasks = (int) allTasks.stream()
                    .filter(Task::isOverdue)
                    .count();

                // Cập nhật giao diện trên EDT
                SwingUtilities.invokeLater(() -> {
                    totalProjectsLabel.setText(String.valueOf(totalProjects));
                    totalTasksLabel.setText(String.valueOf(allTasks.size()));
                    myTasksLabel.setText(String.valueOf(myTasks.size()));
                    completedTasksLabel.setText(String.valueOf(completedTasks));
                    overdueTasksLabel.setText(String.valueOf(overdueTasks));

                    // Cập nhật bảng công việc gần đây
                    updateRecentTasksTable(myTasks);
                });
                
                return null;
            }
        };
        
        worker.execute();
    }

    /**
     * Cập nhật bảng công việc gần đây
     *
     * @param tasks Danh sách công việc để hiển thị
     */
    private void updateRecentTasksTable(List<Task> tasks) {
        String[] columnNames = {"Công việc", "Dự án", "Trạng thái", "Độ ưu tiên", "Hạn chót"};

        // Lấy tối đa 10 công việc đầu tiên
        int rowCount = Math.min(tasks.size(), 10);
        Object[][] data = new Object[rowCount][5];
        
        for (int i = 0; i < rowCount; i++) {
            Task task = tasks.get(i);
            data[i][0] = task.getTaskName();
            data[i][1] = task.getProject() != null ? task.getProject().getProjectName() : "N/A";
            data[i][2] = task.getStatus();
            data[i][3] = task.getPriority();
            data[i][4] = task.getDueDate() != null ? task.getDueDate().toLocalDate().toString() : "N/A";
        }
        
        recentTasksTable.setModel(new javax.swing.table.DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    /**
     * Làm mới dữ liệu hiển thị trên dashboard
     */
    public void refresh() {
        loadDashboardData();
    }
}