package com.taskmanager.gui;

import com.taskmanager.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Hộp thoại để tạo và chỉnh sửa người dùng (Chỉ dành cho Quản trị viên)
 *
 * Cung cấp giao diện hộp thoại để quản lý người dùng
 * với xác thực và role
 */
public class UserDialog extends JDialog {

    public enum Result { OK, CANCEL }

    private User user;
    private Result result = Result.CANCEL;
    private final boolean isEditMode;

    // Form components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField emailField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JComboBox<String> roleComboBox;
    private JCheckBox activeCheckBox;
    private JButton okButton;
    private JButton cancelButton;

    /**
     * Tạo hộp thoại người dùng
     *
     * @param parent Khung cha
     * @param title Tiêu đề hộp thoại
     * @param user Người dùng cần chỉnh sửa (null cho người dùng mới)
     */
    public UserDialog(Frame parent, String title, User user) {
        super(parent, title, true);
        this.user = user;
        this.isEditMode = (user != null);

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
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        emailField = new JTextField(30);
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);

        roleComboBox = new JComboBox<>(new String[]{"user", "manager", "admin"});
        activeCheckBox = new JCheckBox("Active", true);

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

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Tài khoản:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        JLabel passwordLabel = new JLabel(isEditMode ? "Mật khẩu mới:" : "Mật khẩu:");
        mainPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(passwordField, gbc);

        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE;
        JLabel confirmLabel = new JLabel("Nhập lại mật khẩu:");
        mainPanel.add(confirmLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(confirmPasswordField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(emailField, gbc);

        // Last Name
        gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Họn:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(lastNameField, gbc);

        // First Name
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Tên:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(firstNameField, gbc);

        // Role
        gbc.gridx = 0; gbc.gridy = 6; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Quyền hạn:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(roleComboBox, gbc);

        // Active checkbox
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        mainPanel.add(activeCheckBox, gbc);

        // Add note for edit mode
        if (isEditMode) {
            gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
            JLabel noteLabel = new JLabel("Lưu ý: Để trống trường mật khẩu để giữ mật khẩu hiện tại");
            noteLabel.setFont(noteLabel.getFont().deriveFont(Font.ITALIC));
            noteLabel.setForeground(Color.GRAY);
            mainPanel.add(noteLabel, gbc);
        }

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
     * Điền dữ liệu người dùng hiện có vào các trường
     */
    private void populateFields() {
        if (user != null) {
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
            roleComboBox.setSelectedItem(user.getRole());
            activeCheckBox.setSelected(user.isActive());
        } else {
            roleComboBox.setSelectedItem("user");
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

        SwingUtilities.invokeLater(() -> usernameField.requestFocus());
    }

    /**
     * Xác thực dữ liệu biểu mẫu và lưu vào đối tượng người dùng
     *
     * @return true nếu xác thực thành công
     */
    private boolean validateAndSave() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String email = emailField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();
        boolean active = activeCheckBox.isSelected();

        // Validate required fields
        if (username.isEmpty()) {
            showError("Tên người dùng là bắt buộc.");
            usernameField.requestFocus();
            return false;
        }

        if (username.length() < 3 || username.length() > 50) {
            showError("Tên người dùng phải từ 3 đến 50 ký tự.");
            usernameField.requestFocus();
            return false;
        }

        // Password validation
        if (!isEditMode || !password.isEmpty()) {
            if (password.isEmpty()) {
                showError("Mật khẩu là bắt buộc.");
                passwordField.requestFocus();
                return false;
            }

            if (password.length() < 6) {
                showError("Mật khẩu phải dài ít nhất 6 ký tự.");
                passwordField.requestFocus();
                return false;
            }

            if (!password.equals(confirmPassword)) {
                showError("Mật khẩu không khớp.");
                confirmPasswordField.requestFocus();
                return false;
            }
        }

        // Email validation
        if (email.isEmpty()) {
            showError("Cần phải có email.");
            emailField.requestFocus();
            return false;
        }

        if (!isValidEmail(email)) {
            showError("Vui lòng nhập địa chỉ email hợp lệ.");
            emailField.requestFocus();
            return false;
        }

        // Create or update user object
        if (user == null) {
            user = new User();
        }

        user.setUsername(username);
        if (!isEditMode || !password.isEmpty()) {
            user.setPassword(password);
        }
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        user.setActive(active);

        return true;
    }

    /**
     * Xác thực định dạng email
     *
     * @param email Email cần xác thực
     * @return true nếu định dạng email hợp lệ
     */
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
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
     * Lấy đối tượng người dùng
     *
     * @return Đối tượng người dùng với dữ liệu biểu mẫu
     */
    public User getUser() {
        return user;
    }
}