package com.taskmanager.gui;

import com.taskmanager.dao.TaskDAO;
import com.taskmanager.dao.ProjectDAO;
import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.Task;
import com.taskmanager.model.Project;
import com.taskmanager.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Bảng quản lý tác vụ nâng cao với tính năng lọc, sắp xếp và bình luận
 *
 * Cung cấp giao diện toàn diện để quản lý tác vụ, bao gồm:
 * - Lọc nâng cao theo trạng thái, người dùng, dự án
 * - Tìm kiếm theo tên tác vụ Real-time
 * - Sắp xếp theo mức độ ưu tiên, ngày đến hạn và các cột khác
 * - Khả năng phân công và CRUD
 * - Bình luận trên task với khả năng thêm và xóa
 */
public class TaskPanel extends JPanel {

    private final User currentUser;
    private final TaskDAO taskDAO;
    private final ProjectDAO projectDAO;
    private final UserDAO userDAO;

    // Components
    private JTable taskTable;
    private JScrollPane tableScrollPane;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton clearFiltersButton;
    private JTextField searchField;
    private JComboBox<String> statusFilterComboBox;
    private JComboBox<User> userFilterComboBox;
    private JComboBox<Project> projectFilterComboBox;
    private JComboBox<String> priorityFilterComboBox;
    private JComboBox<String> sortByComboBox;
    private JComboBox<String> sortOrderComboBox;

    // Comment panel
    private CommentPanel commentPanel;

    // Data
    private List<Task> allTasks;
    private List<Task> filteredTasks;
    private List<Project> projects;
    private List<User> users;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;

    /**
     * Tạo bảng tác vụ nâng cao
     *
     * @param user đang đăng nhập
     */
    public TaskPanel(User user) {
        this.currentUser = user;
        this.taskDAO = new TaskDAO();
        this.projectDAO = new ProjectDAO();
        this.userDAO = new UserDAO();

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadData();
    }

    /**
     * Khởi tạo tất cả các thành phần GUI
     */
    private void initializeComponents() {
        // Buttons
        addButton = new JButton("Thêm", loadIcon("/icons/plus.png"));
        editButton = new JButton("Chỉnh sửa", loadIcon("/icons/edit.png"));
        deleteButton = new JButton("Xóa", loadIcon("/icons/minus.png"));
        refreshButton = new JButton("Tải lại", loadIcon("/icons/sync.png"));
        clearFiltersButton = new JButton("Xóa lọc", loadIcon("/icons/cleaning.png"));

        // Search field
        searchField = new JTextField(20);
        searchField.setToolTipText("Tìm kiếm công việc theo tên...");

        // Filter components
        statusFilterComboBox = new JComboBox<>(new String[]{
                "Tất cả",
                Task.STATUS_TODO,
                Task.STATUS_IN_PROGRESS,
                Task.STATUS_TESTING,
                Task.STATUS_COMPLETED,
                Task.STATUS_CANCELLED
        });

        priorityFilterComboBox = new JComboBox<>(new String[]{
                "Tất cả",
                Task.PRIORITY_LOW,
                Task.PRIORITY_MEDIUM,
                Task.PRIORITY_HIGH,
                Task.PRIORITY_URGENT
        });

        userFilterComboBox = new JComboBox<>();
        userFilterComboBox.addItem(null);

        projectFilterComboBox = new JComboBox<>();
        projectFilterComboBox.addItem(null);

        // Sorting components
        sortByComboBox = new JComboBox<>(new String[]{
                "Ngày tạo",
                "Tên công việc",
                "Ưu tiên",
                "Ngày đến hạn",
                "Trạng thái",
                "Dự án"
        });

        sortOrderComboBox = new JComboBox<>(new String[]{
                "Descending",
                "Ascending"
        });

        // Table
        String[] columnNames = {"ID", "Tên công việc", "Dự án", "Trạng thái", "Ưu tiên", "Thực hiện", "Hạn", "Ngày tạo"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableUtils.styleTable(taskTable);

        // Hide ID column
        taskTable.getColumnModel().getColumn(0).setMinWidth(0);
        taskTable.getColumnModel().getColumn(0).setMaxWidth(0);
        taskTable.getColumnModel().getColumn(0).setWidth(0);

        // Align and set preferred widths for visible columns
        if (taskTable.getColumnCount() >= 8) {
            TableUtils.alignColumn(taskTable, 1, SwingConstants.LEFT); // name
            TableUtils.alignColumn(taskTable, 2, SwingConstants.LEFT); // project
            TableUtils.alignColumn(taskTable, 3, SwingConstants.CENTER); // status
            TableUtils.alignColumn(taskTable, 4, SwingConstants.CENTER); // priority
            TableUtils.alignColumn(taskTable, 5, SwingConstants.LEFT); // assignee
            TableUtils.alignColumn(taskTable, 6, SwingConstants.CENTER); // due
            TableUtils.alignColumn(taskTable, 7, SwingConstants.CENTER); // created
            TableUtils.setPreferredWidths(taskTable, 0, 240, 160, 120, 110, 160, 120, 130);
        }

        // Set up table sorter
        tableSorter = new TableRowSorter<>(tableModel);
        taskTable.setRowSorter(tableSorter);

        tableScrollPane = new JScrollPane(taskTable);

        // Comment panel
        commentPanel = new CommentPanel(currentUser);
    }

    /**
     * Thiết lập bố cục của các thành phần
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tăng kích thước mặc định của panel
        setPreferredSize(new Dimension(1100, 700));

        // Bảng điều khiển trên cùng có các nút và bộ lọc
        JPanel topPanel = new JPanel(new BorderLayout());

        // Button panel - fixed width with wrapping buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        int fixedWidth = 400;
        Dimension bpSize = new Dimension(fixedWidth, 100);
        buttonPanel.setPreferredSize(bpSize);
        buttonPanel.setMinimumSize(new Dimension(fixedWidth, 80));
        buttonPanel.setMaximumSize(new Dimension(fixedWidth, Integer.MAX_VALUE));

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(Box.createHorizontalStrut(12));
        buttonPanel.add(refreshButton);
        buttonPanel.add(clearFiltersButton);

        // Filter panel
        JPanel filterPanel = createFilterPanel();

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScrollPane, commentPanel);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.55);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        // Status panel
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel statusLabel = new JLabel("Sẵn sàng");
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * Tạo bảng điều khiển bộ lọc toàn diện
     *
     * @return Bảng điều khiển bộ lọc đã được cấu hình
     */
    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder("Bộ lọc và Tìm kiếm"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // First row - Search and Status
        gbc.gridx = 0; gbc.gridy = 0;
        filterPanel.add(new JLabel("Tìm kiếm:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(searchField, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Trạng thái:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(statusFilterComboBox, gbc);

        // Second row - Priority and User
        gbc.gridx = 0; gbc.gridy = 1;
        filterPanel.add(new JLabel("Ưu tiên:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(priorityFilterComboBox, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Người dùng:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(userFilterComboBox, gbc);

        // Third row - Project and Sorting
        gbc.gridx = 0; gbc.gridy = 2;
        filterPanel.add(new JLabel("Dự án:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(projectFilterComboBox, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Sắp xếp theo:"), gbc);
        gbc.gridx = 3;
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sortPanel.add(sortByComboBox);
        sortPanel.add(sortOrderComboBox);
        filterPanel.add(sortPanel, gbc);

        return filterPanel;
    }

    /**
     * Thiết lập trình xử lý sự kiện cho tất cả các thành phần
     */
    private void setupEventHandlers() {
        // Table selection listener
        taskTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = taskTable.getSelectedRow() != -1;
                editButton.setEnabled(hasSelection);
                deleteButton.setEnabled(hasSelection);
                if (hasSelection) {
                    int modelRow = taskTable.convertRowIndexToModel(taskTable.getSelectedRow());
                    int taskId = (int) tableModel.getValueAt(modelRow, 0);
                    commentPanel.loadComments(taskId);
                } else {
                    commentPanel.loadComments(-1);
                }
            }
        });

        // Button listeners
        addButton.addActionListener(e -> showAddTaskDialog());
        editButton.addActionListener(e -> showEditTaskDialog());
        deleteButton.addActionListener(e -> deleteSelectedTask());
        refreshButton.addActionListener(e -> refresh());
        clearFiltersButton.addActionListener(e -> clearAllFilters());

        // Search field listener (real-time search)
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFiltersAndSort();
            }
        });

        // Filter listeners
        statusFilterComboBox.addActionListener(e -> applyFiltersAndSort());
        priorityFilterComboBox.addActionListener(e -> applyFiltersAndSort());
        userFilterComboBox.addActionListener(e -> applyFiltersAndSort());
        projectFilterComboBox.addActionListener(e -> applyFiltersAndSort());
        sortByComboBox.addActionListener(e -> applyFiltersAndSort());
        sortOrderComboBox.addActionListener(e -> applyFiltersAndSort());

        // Double-click to edit
        taskTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && taskTable.getSelectedRow() != -1) {
                    showEditTaskDialog();
                }
            }
        });
    }

    /**
     * Tải tác vụ, dự án và người dùng từ cơ sở dữ liệu
     */
    private void loadData() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                allTasks = taskDAO.getAllTasks();
                if (allTasks == null) {
                    allTasks = new ArrayList<>();
                }
                projects = projectDAO.getAllProjects();
                users = userDAO.getAllUsers();
                return null;
            }

            @Override
            protected void done() {
                try {
                    updateFilterDropdowns();
                    applyFiltersAndSort();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(TaskPanel.this,
                            "Error loading data: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    /**
     * Cập nhật nội dung menu thả xuống của bộ lọc
     */
    private void updateFilterDropdowns() {
        projectFilterComboBox.removeAllItems();
        projectFilterComboBox.addItem(null);
        if (projects != null) {
            for (Project project : projects) {
                projectFilterComboBox.addItem(project);
            }
        }

        userFilterComboBox.removeAllItems();
        userFilterComboBox.addItem(null);
        if (users != null) {
            for (User user : users) {
                userFilterComboBox.addItem(user);
            }
        }
    }

    /**
     * Áp dụng tất cả các bộ lọc và sắp xếp vào danh sách tác vụ
     */
    private void applyFiltersAndSort() {
        if (allTasks == null) {
            filteredTasks = new ArrayList<>();
            return;
        }

        String searchText = searchField.getText().trim().toLowerCase();
        String statusFilter = (String) statusFilterComboBox.getSelectedItem();
        String priorityFilter = (String) priorityFilterComboBox.getSelectedItem();
        User userFilter = (User) userFilterComboBox.getSelectedItem();
        Project projectFilter = (Project) projectFilterComboBox.getSelectedItem();
        String sortBy = (String) sortByComboBox.getSelectedItem();
        String sortOrder = (String) sortOrderComboBox.getSelectedItem();

        filteredTasks = allTasks.stream()
                .filter(task -> {
                    if (!searchText.isEmpty() &&
                            !task.getTaskName().toLowerCase().contains(searchText)) {
                        return false;
                    }

                    if (!"Tất cả".equals(statusFilter) &&
                            !statusFilter.equals(task.getStatus())) {
                        return false;
                    }

                    if (!"Tất cả".equals(priorityFilter) &&
                            !priorityFilter.equals(task.getPriority())) {
                        return false;
                    }

                    if (userFilter != null) {
                        if (task.getAssignedTo() != userFilter.getUserId()) {
                            return false;
                        }
                    } else if (userFilterComboBox.getSelectedIndex() > 0) {
                        if (task.getAssignedTo() > 0) {
                            return false;
                        }
                    }

                    if (projectFilter != null &&
                            task.getProjectId() != projectFilter.getProjectId()) {
                        return false;
                    }

                    return true;
                })
                .collect(Collectors.toList());

        applySorting(sortBy, sortOrder);
        updateTable();
    }

    /**
     * Áp dụng sắp xếp cho các tác vụ đã lọc
     *
     * @param sortBy Trường để sắp xếp theo
     * @param sortOrder Tăng dần hoặc Giảm dần
     */
    private void applySorting(String sortBy, String sortOrder) {
        if (filteredTasks == null || filteredTasks.isEmpty()) return;

        Comparator<Task> comparator = null;

        switch (sortBy) {
            case "Tên công việc":
                comparator = Comparator.comparing(Task::getTaskName, String.CASE_INSENSITIVE_ORDER);
                break;
            case "Ưu tiên":
                comparator = Comparator.comparing(this::getPriorityOrder);
                break;
            case "Ngày đến hạn":
                comparator = Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "Trạng thái":
                comparator = Comparator.comparing(Task::getStatus);
                break;
            case "Dự án":
                comparator = Comparator.comparing(task ->
                        task.getProject() != null ? task.getProject().getProjectName() : "");
                break;
            case "Ngày tạo":
            default:
                comparator = Comparator.comparing(Task::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
        }

        if ("Ascending".equals(sortOrder)) {
            filteredTasks.sort(comparator);
        } else {
            filteredTasks.sort(comparator.reversed());
        }
    }

    /**
     * Lấy thứ tự ưu tiên để sắp xếp (Khẩn cấp=4, Cao=3, Trung bình=2, Thấp=1)
     *
     * @param task công việc để lấy thứ tự ưu tiên cho
     * @return Số thứ tự ưu tiên
     */
    private int getPriorityOrder(Task task) {
        switch (task.getPriority()) {
            case Task.PRIORITY_URGENT: return 4;
            case Task.PRIORITY_HIGH: return 3;
            case Task.PRIORITY_MEDIUM: return 2;
            case Task.PRIORITY_LOW: return 1;
            default: return 0;
        }
    }

    /**
     * Cập nhật bảng với dữ liệu tác vụ đã được lọc và sắp xếp
     */
    private void updateTable() {
        tableModel.setRowCount(0);

        if (filteredTasks != null) {
            for (Task task : filteredTasks) {
                Object[] row = {
                        task.getTaskId(),
                        task.getTaskName(),
                        task.getProject() != null ? task.getProject().getProjectName() : "N/A",
                        task.getStatus(),
                        task.getPriority(),
                        task.getAssignedUser() != null ? task.getAssignedUser().getFullName() : "Chưa phân công",
                        task.getDueDate() != null ? task.getDueDate().toLocalDate().toString() : "N/A",
                        task.getCreatedAt() != null ? task.getCreatedAt().toLocalDate().toString() : "N/A"
                };
                tableModel.addRow(row);
            }
        }

        updateStatusLabel();
    }

    /**
     * Cập nhật nhãn trạng thái với kết quả lọc hiện tại
     */
    private void updateStatusLabel() {
        int totalTasks = allTasks != null ? allTasks.size() : 0;
        int filteredCount = filteredTasks != null ? filteredTasks.size() : 0;

        String statusText = String.format("Hiển thị %d trong số %d tác vụ", filteredCount, totalTasks);

        List<String> activeFilters = new ArrayList<>();

        if (!searchField.getText().trim().isEmpty()) {
            activeFilters.add("Tìm kiếm");
        }
        if (!"Tất cả".equals(statusFilterComboBox.getSelectedItem())) {
            activeFilters.add("Trạng thái");
        }
        if (!"Tất cả".equals(priorityFilterComboBox.getSelectedItem())) {
            activeFilters.add("Ưu tiên");
        }
        if (userFilterComboBox.getSelectedItem() != null) {
            activeFilters.add("Người dùng");
        }
        if (projectFilterComboBox.getSelectedItem() != null) {
            activeFilters.add("Dự án");
        }

        if (!activeFilters.isEmpty()) {
            statusText += " (Được lọc theo: " + String.join(", ", activeFilters) + ")";
        }

        Component[] components = ((JPanel) getComponent(2)).getComponents();
        if (components.length > 0 && components[0] instanceof JLabel) {
            ((JLabel) components[0]).setText(statusText);
        }
    }

    /**
     * Xóa tất cả bộ lọc và đặt lại về chế độ xem mặc định
     */
    private void clearAllFilters() {
        searchField.setText("");
        statusFilterComboBox.setSelectedIndex(0);
        priorityFilterComboBox.setSelectedIndex(0);
        userFilterComboBox.setSelectedIndex(0);
        projectFilterComboBox.setSelectedIndex(0);
        sortByComboBox.setSelectedIndex(0);
        sortOrderComboBox.setSelectedIndex(0);

        applyFiltersAndSort();
    }

    /**
     * Hiển thị hộp thoại thêm tác vụ
     */
    private void showAddTaskDialog() {
        TaskDialog dialog = new TaskDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Thêm công việc",
                null,
                currentUser,
                projects
        );

        dialog.setVisible(true);

        if (dialog.getResult() == TaskDialog.Result.OK) {
            Task newTask = dialog.getTask();
            if (taskDAO.createTask(newTask)) {
                loadData();
                JOptionPane.showMessageDialog(this,
                        "Tạo công việc thành công !",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Tạo công việc thất bại !",
                        "Thất bại",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Hiển thị hộp thoại chỉnh sửa tác vụ
     */
    private void showEditTaskDialog() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = taskTable.convertRowIndexToModel(selectedRow);
        int taskId = (Integer) tableModel.getValueAt(modelRow, 0);
        Task task = taskDAO.getTaskById(taskId);

        if (task == null) return;

        TaskDialog dialog = new TaskDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Chỉnh sửa công việc",
                task,
                currentUser,
                projects
        );

        dialog.setVisible(true);

        if (dialog.getResult() == TaskDialog.Result.OK) {
            Task updatedTask = dialog.getTask();
            if (taskDAO.updateTask(updatedTask)) {
                loadData();
                JOptionPane.showMessageDialog(this,
                        "Cập nhật thành công !",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Lỗi cập nhật.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Xóa tác vụ đã chọn
     */
    private void deleteSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = taskTable.convertRowIndexToModel(selectedRow);
        int taskId = (Integer) tableModel.getValueAt(modelRow, 0);
        String taskName = (String) tableModel.getValueAt(modelRow, 1);

        int option = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa công việc không '" + taskName + "'?\n" +
                        "Không thể hoàn tác hành động này.",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            if (taskDAO.deleteTask(taskId)) {
                loadData();
                JOptionPane.showMessageDialog(this,
                        "Xóa thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Xóa thất bại.",
                        "Thất bại",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Làm mới dữ liệu tác vụ và bình luận
     */
    public void refresh() {
        loadData();
        if (taskTable.getSelectedRow() != -1) {
            int modelRow = taskTable.convertRowIndexToModel(taskTable.getSelectedRow());
            int taskId = (int) tableModel.getValueAt(modelRow, 0);
            commentPanel.loadComments(taskId);
        }
    }
}