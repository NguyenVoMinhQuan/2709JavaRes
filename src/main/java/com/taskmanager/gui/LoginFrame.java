package com.taskmanager.gui;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Màn hình đăng nhập
 *
 * Giao diện User nhập username và password,
 * xác thực thông tin trước khi vào hệ thống.
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;
    private final UserDAO userDAO;
    private JPanel mainPanel;

    // Tạo Frame Login
    public LoginFrame() {
        userDAO = new UserDAO();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
    }

    // Tạo tất cả các thành phần GUI
    private void initializeComponents() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Đăng nhập", loadIcon("/icons/login.png"));
        cancelButton = new JButton("Thoát", loadIcon("/icons/close.png"));

        // Apply FlatLaf placeholders and consistent input sizing
        UiTheme.styleInput(usernameField, "Nhập tài khoản...");
        UiTheme.styleInput(passwordField, "Nhập mật khẩu...");


        getRootPane().setDefaultButton(loginButton);
    }

    // Thiết lập layout
    private void setupLayout() {
        setLayout(new BorderLayout());

        // Tạo main panel với background nhẹ
        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(60, 60, 60, 60)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        // Title
        JLabel titleLabel = new JLabel("Đăng nhập Task Manager");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(new Color(50, 50, 50));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Username label and field
        gbc.gridwidth = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel usernameLabel = new JLabel("Tài khoản:");
        mainPanel.add(usernameLabel, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(usernameField, gbc);

        // Password label and field
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel passwordLabel = new JLabel("Mật khẩu:");
        mainPanel.add(passwordLabel, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(passwordField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel, BorderLayout.CENTER);
    }

    // Xử lý sự kiện
    private void setupEventHandlers() {
        loginButton.addActionListener(e -> performLogin());

        cancelButton.addActionListener(e -> System.exit(0));

        // Phím tắt Esc để thoát
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getRootPane().getActionMap().put("cancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    // Cấu hình Frame
    private void setupFrame() {
        setTitle("Đăng nhập");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        // Thêm shadow và bo góc
        JPanel contentPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
            }
        };
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contentPane.setOpaque(false);
        contentPane.setLayout(new BorderLayout());
        contentPane.add(getContentPane(), BorderLayout.CENTER);
        setContentPane(contentPane);

        // Enable dragging the undecorated window
        final Point[] mouseDownCompCoords = {null};
        contentPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                mouseDownCompCoords[0] = e.getPoint();
            }
        });
        contentPane.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                Point curr = e.getLocationOnScreen();
                setLocation(curr.x - mouseDownCompCoords[0].x, curr.y - mouseDownCompCoords[0].y);
            }
        });

        pack();
        setLocationRelativeTo(null);

        // Bo góc window
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
    }

    // Login authentication
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validate input
        if (username.isEmpty() || username.equals("Nhập tài khoản...")) {
            showError("Vui lòng nhập tài khoản của bạn.");
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty() || password.equals("Nhập mật khẩu...")) {
            showError("Vui lòng nhập mật khẩu của bạn.");
            passwordField.requestFocus();
            return;
        }

        // Vô hiệu hóa nút trong quá trình xác thực
        loginButton.setEnabled(false);
        loginButton.setText("Đang đăng nhập...");
        mainPanel.revalidate();
        mainPanel.repaint();

        // Thực hiện xác thực
        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return userDAO.authenticate(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    loginButton.setEnabled(true);
                    loginButton.setText("Đăng nhập");
                    if (user != null) {
                        // Login successful
                        dispose();
                        SwingUtilities.invokeLater(() -> new MainFrame(user).setVisible(true));
                    } else {
                        // Login failed
                        showError("Tài khoản hoặc mật khẩu không đúng! Vui lòng kiểm tra lại.");
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                } catch (Exception e) {
                    showError("Có lỗi xảy ra khi đăng nhập: " + e.getMessage());
                } finally {
                    mainPanel.revalidate();
                    mainPanel.repaint();
                }
            }
        };

        worker.execute();
    }

    /**
     * Hiển thị hộp thoại thông báo lỗi
     *
     * @param message Thông báo lỗi
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
    }
}