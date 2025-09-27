package com.taskmanager.gui;

import com.taskmanager.model.Project;
import com.taskmanager.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Hộp thoại để tạo và chỉnh sửa Project
 * Cung cấp giao diện hộp thoại mô-đun cho các thao tác CRUD của Project
 * với xác thực phù hợp và phản hồi từ người dùng
 */
public class ProjectDialog extends JDialog {
    
    public enum Result { OK, CANCEL }
    
    private Project project;
    private final User currentUser;
    private Result result = Result.CANCEL;
    
    // Form components
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JComboBox<String> statusComboBox;
    private JButton okButton;
    private JButton cancelButton;

    /**
     * Tạo hộp thoại Project
     *
     * @param parent Khung cha
     * @param title Tiêu đề hộp thoại
     * @param project Project cần chỉnh sửa (null cho Project mới)
     * @param currentUser User hiện tại đang đăng nhập
     */
    public ProjectDialog(Frame parent, String title, Project project, User currentUser) {
        super(parent, title, true);
        this.project = project;
        this.currentUser = currentUser;
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        populateFields();
        setupDialog();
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
            Project.STATUS_ACTIVE,
            Project.STATUS_COMPLETED,
            Project.STATUS_ON_HOLD,
            Project.STATUS_CANCELLED
        });
        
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
        
        // Project name
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Tên dự án:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(nameField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Mô tả:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(new JScrollPane(descriptionArea), gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Trạng thái:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(statusComboBox, gbc);
        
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
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateAndSave()) {
                    result = Result.OK;
                    dispose();
                }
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
     * Điền dữ liệu dự án hiện có vào các trường
     */
    private void populateFields() {
        if (project != null) {
            nameField.setText(project.getProjectName());
            descriptionArea.setText(project.getDescription());
            statusComboBox.setSelectedItem(project.getStatus());
        } else {
            statusComboBox.setSelectedItem(Project.STATUS_ACTIVE);
        }
    }

    /**
     * Cấu hình các thuộc tính hộp thoại
     */
    private void setupDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        SwingUtilities.invokeLater(() -> nameField.requestFocus());
    }

    /**
     * Xác thực dữ liệu biểu mẫu và lưu vào đối tượng dự án
     *
     * @return true nếu xác thực thành công
     */
    private boolean validateAndSave() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();
        String status = (String) statusComboBox.getSelectedItem();
        
        // Xác thực các trường bắt buộc
        if (name.isEmpty()) {
            showError("Tên dự án là bắt buộc.");
            nameField.requestFocus();
            return false;
        }
        
        if (name.length() > 100) {
            showError("Tên dự án phải dài 100 ký tự hoặc ít hơn.");
            nameField.requestFocus();
            return false;
        }
        
        //Tạo hoặc cập nhật dự án
        if (project == null) {
            project = new Project();
            project.setCreatedBy(currentUser.getUserId());
        }
        
        project.setProjectName(name);
        project.setDescription(description);
        project.setStatus(status);
        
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
     * Lấy đối tượng dự án
     *
     * @return Đối tượng dự án với dữ liệu biểu mẫu
     */
    public Project getProject() {
        return project;
    }
}