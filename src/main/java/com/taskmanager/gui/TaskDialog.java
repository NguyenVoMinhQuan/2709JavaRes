package com.taskmanager.gui;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.Task;
import com.taskmanager.model.Project;
import com.taskmanager.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Hộp thoại để tạo và chỉnh sửa tác vụ
 * Cung cấp giao diện hộp thoại mô-đun cho các thao tác CRUD tác vụ
 * với khả năng phân công người dùng và lựa chọn dự án
 */
public class TaskDialog extends JDialog {
    
    public enum Result { OK, CANCEL }
    
    private Task task;
    private final User currentUser;
    private final List<Project> projects;
    private List<User> users;
    private Result result = Result.CANCEL;
    private final UserDAO userDAO;
    
    // Form components
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JComboBox<String> statusComboBox;
    private JComboBox<String> priorityComboBox;
    private JComboBox<Project> projectComboBox;
    private JComboBox<User> assignedToComboBox;
    private DatePickerField dueDatePicker;
    private JCheckBox noDueDateCheckBox;
    private JButton okButton;
    private JButton cancelButton;

    /**
     * Tạo hộp thoại tác vụ
     *
     * @param parent Khung cha
     * @param title Tiêu đề hộp thoại
     * @param task Tác vụ cần chỉnh sửa (null cho tác vụ mới)
     * @param currentUser Người dùng hiện đang đăng nhập
     * @param projects Danh sách các dự án khả dụng
     */
    public TaskDialog(Frame parent, String title, Task task, User currentUser, List<Project> projects) {
        super(parent, title, true);
        this.task = task;
        this.currentUser = currentUser;
        this.projects = projects;
        this.userDAO = new UserDAO();
        
        loadUsers();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        populateFields();
        setupDialog();
    }

    /**
     * Tải người dùng từ cơ sở dữ liệu
     */
    private void loadUsers() {
        users = userDAO.getAllUsers();
    }

    /**
     * Khởi tạo tất cả các thành phần GUI
     */
    private void initializeComponents() {
        nameField = new JTextField(30);
        descriptionArea = new JTextArea(5, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        statusComboBox = new JComboBox<>(new String[]{
            Task.STATUS_TODO,
            Task.STATUS_IN_PROGRESS,
            Task.STATUS_TESTING,
            Task.STATUS_COMPLETED,
            Task.STATUS_CANCELLED
        });
        
        priorityComboBox = new JComboBox<>(new String[]{
            Task.PRIORITY_LOW,
            Task.PRIORITY_MEDIUM,
            Task.PRIORITY_HIGH,
            Task.PRIORITY_URGENT
        });
        
        projectComboBox = new JComboBox<>();
        for (Project project : projects) {
            projectComboBox.addItem(project);
        }
        
        assignedToComboBox = new JComboBox<>();
        assignedToComboBox.addItem(null);
        for (User user : users) {
            assignedToComboBox.addItem(user);
        }
        
        dueDatePicker = new DatePickerField();
        noDueDateCheckBox = new JCheckBox("Không có hạn");
        noDueDateCheckBox.addActionListener(e -> dueDatePicker.setEnabled(!noDueDateCheckBox.isSelected()));

        okButton = new JButton("OK", loadIcon("/icons/checkmark.png"));
        cancelButton = new JButton("HỦY", loadIcon("/icons/close.png"));
        
        getRootPane().setDefaultButton(okButton);
    }

    /**
     * Thiết lập bố cục của các thành phần
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Task name
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Tên nhiệm vụ:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(nameField, gbc);
        
        // Project
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Dự án:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(projectComboBox, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Trạng thái:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(statusComboBox, gbc);
        
        // Priority
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Ưu tiên:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(priorityComboBox, gbc);
        
        // Assigned to
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Người thực hiện:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(assignedToComboBox, gbc);
        
        // Due date
        gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Ngày đến hạn:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel duePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        duePanel.add(dueDatePicker);
        duePanel.add(noDueDateCheckBox);
        mainPanel.add(duePanel, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 6; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Mô tả:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        mainPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Thiết lập trình xử lý sự kiện
     */
    private void setupEventHandlers() {
        okButton.addActionListener(e -> {
            if (validateAndSave()) {
                result = Result.OK;
                dispose();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                result = Result.CANCEL;
                dispose();
            }
        });
    }

    /**
     * Điền dữ liệu tác vụ hiện có vào các trường
     */
    private void populateFields() {
        if (task != null) {
            nameField.setText(task.getTaskName());
            descriptionArea.setText(task.getDescription());
            statusComboBox.setSelectedItem(task.getStatus());
            priorityComboBox.setSelectedItem(task.getPriority());
            
            // Set project
            for (int i = 0; i < projectComboBox.getItemCount(); i++) {
                Project project = projectComboBox.getItemAt(i);
                if (project.getProjectId() == task.getProjectId()) {
                    projectComboBox.setSelectedIndex(i);
                    break;
                }
            }
            
            // Set assigned user
            if (task.getAssignedTo() > 0) {
                for (int i = 0; i < assignedToComboBox.getItemCount(); i++) {
                    User user = assignedToComboBox.getItemAt(i);
                    if (user != null && user.getUserId() == task.getAssignedTo()) {
                        assignedToComboBox.setSelectedIndex(i);
                        break;
                    }
                }
            }
            
            // Set due date
            if (task.getDueDate() != null) {
                Date date = Date.from(task.getDueDate().atZone(ZoneId.systemDefault()).toInstant());
                dueDatePicker.setDate(date);
                noDueDateCheckBox.setSelected(false);
                dueDatePicker.setEnabled(true);
            } else {
                noDueDateCheckBox.setSelected(true);
                dueDatePicker.setEnabled(false);
            }
        } else {
            statusComboBox.setSelectedItem(Task.STATUS_TODO);
            priorityComboBox.setSelectedItem(Task.PRIORITY_MEDIUM);
        }
    }

    /**
     * Cấu hình các thuộc tính hộp thoại
     */
    private void setupDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(getParent());
        setResizable(true);
        
        SwingUtilities.invokeLater(() -> nameField.requestFocus());
    }

    /**
     * Xác thực dữ liệu biểu mẫu và lưu vào đối tượng tác vụ
     *
     * @return true nếu xác thực thành công
     */
    private boolean validateAndSave() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String status = (String) statusComboBox.getSelectedItem();
        String priority = (String) priorityComboBox.getSelectedItem();
        Project selectedProject = (Project) projectComboBox.getSelectedItem();
        User assignedUser = (User) assignedToComboBox.getSelectedItem();
        
        // Validate required fields
        if (name.isEmpty()) {
            showError("Tên tác vụ là bắt buộc.");
            nameField.requestFocus();
            return false;
        }
        
        if (name.length() > 100) {
            showError("Tên tác vụ phải dài 100 ký tự hoặc ít hơn.");
            nameField.requestFocus();
            return false;
        }
        
        if (selectedProject == null) {
            showError("Vui lòng chọn một dự án.");
            projectComboBox.requestFocus();
            return false;
        }
        
        // Lấy giá trị ngày đến hạn từ DatePicker
        LocalDateTime dueDate = null;
        if (!noDueDateCheckBox.isSelected()) {
            Date picked = dueDatePicker.getDate();
            if (picked != null) {
                dueDate = LocalDateTime.ofInstant(picked.toInstant(), ZoneId.systemDefault());
            }
        }
        
        // Create or update task object
        if (task == null) {
            task = new Task();
            task.setCreatedBy(currentUser.getUserId());
        }
        
        task.setTaskName(name);
        task.setDescription(description);
        task.setStatus(status);
        task.setPriority(priority);
        task.setProjectId(selectedProject.getProjectId());
        task.setAssignedTo(assignedUser != null ? assignedUser.getUserId() : 0);
        task.setDueDate(dueDate);
        
        return true;
    }

    /**
     * Hiển thị thông báo lỗi
     *
     * @param message Thông báo lỗi cần hiển thị
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Lấy kết quả hộp thoại
     *
     * @return Kết quả hộp thoại (OK hoặc HỦY)
     */
    public Result getResult() {
        return result;
    }

    /**
     * Lấy đối tượng tác vụ
     *
     * @return Đối tượng tác vụ với dữ liệu biểu mẫu
     */
    public Task getTask() {
        return task;
    }
}