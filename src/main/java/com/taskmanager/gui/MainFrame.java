package com.taskmanager.gui;

import com.taskmanager.model.User;
import com.taskmanager.dao.NotificationDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URL;
import java.util.Timer;
import java.util.TimerTask;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Cửa sổ chính của ứng dụng
 *
 * Đây là giao diện trung tâm sau khi người dùng đăng nhập,
 * gồm các tab chức năng:
 * - Dashboard: thông tin tổng quan
 * - Projects management
 * - Tasks management
 * - Notifications: hiển thị thông báo
 * - User management (admin only)
 */
public class MainFrame extends JFrame {
    private static final Logger log = LoggerFactory.getLogger(MainFrame.class);

    private final User currentUser;
    private JTabbedPane tabbedPane;
    private JLabel statusLabel;

    // Panels
    private DashboardPanel dashboardPanel;
    private ProjectPanel projectPanel;
    private TaskPanel taskPanel;
    private NotificationPanel notificationPanel;
    private UserPanel userPanel;

    private final NotificationDAO notificationDAO;
    private JLabel notificationBadge;

    /**
     * Tạo cửa sổ chính cho User đã đăng nhập
     *
     * @param user Người dùng hiện tại
     */
    public MainFrame(User user) {
        this.currentUser = user;
        this.notificationDAO = new NotificationDAO();
        initializeComponents();
        setupLayout();
        setupMenu();
        setupFrame();
        startNotificationCheck();
    }

    /**
     * Khởi tạo các thành phần giao diện
     */
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        statusLabel = new JLabel("Sẵn sàng");
        notificationBadge = new JLabel();

        // Create panels
        dashboardPanel = new DashboardPanel(currentUser);
        projectPanel = new ProjectPanel(currentUser);
        taskPanel = new TaskPanel(currentUser);
        notificationPanel = new NotificationPanel(currentUser);

        // User panel only for admin users
        if ("admin".equalsIgnoreCase(currentUser.getRole())) {
            userPanel = new UserPanel(currentUser);
        }

        // Tùy chỉnh style cho notification badge
        notificationBadge.setOpaque(true);
        notificationBadge.setBackground(new Color(0xEF5350));
        notificationBadge.setForeground(Color.WHITE);
        notificationBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        notificationBadge.setHorizontalAlignment(SwingConstants.CENTER);
        notificationBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    }

    /**
     * Sắp xếp bố cục
     */
    private void setupLayout() {
        setLayout(new BorderLayout());

        // Add tabs with proper icons
        tabbedPane.addTab("Dashboard", loadIcon("/icons/dashboard.png"), dashboardPanel, "Tổng quan và thống kê");
        tabbedPane.addTab("Projects", loadIcon("/icons/projects.png"), projectPanel, "Quản lý dự án");
        tabbedPane.addTab("Tasks", loadIcon("/icons/tasks.png"), taskPanel, "Quản lý nhiệm vụ");

        // Add Notifications tab with badge
        JPanel notificationTabPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        notificationTabPanel.setOpaque(false);
        JLabel notificationLabel = new JLabel("Thông báo");
        notificationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        notificationTabPanel.add(new JLabel(loadIcon("/icons/notification.png")));
        notificationTabPanel.add(notificationLabel);
        notificationTabPanel.add(notificationBadge);
        tabbedPane.addTab(null, null, notificationPanel, "Quản lý thông báo");
        tabbedPane.setTabComponentAt(3, notificationTabPanel);

        if (userPanel != null) {
            tabbedPane.addTab("Users", loadIcon("/icons/user.png"), userPanel, "Quản lý người dùng (Chỉ dành cho quản trị viên)");
        }

        add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusPanel.add(statusLabel, BorderLayout.WEST);

        JLabel userLabel = new JLabel("Tài khoản: " + currentUser.getFullName());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        statusPanel.add(userLabel, BorderLayout.EAST);

        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * Sets up the menu bar
     */
    private void setupMenu() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');

        JMenuItem refreshItem = new JMenuItem("Tải lại");
        refreshItem.setMnemonic('R');
        refreshItem.setAccelerator(KeyStroke.getKeyStroke("(F5)"));
        refreshItem.addActionListener(e -> refreshAllPanels());
        fileMenu.add(refreshItem);

        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Thoát");
        exitItem.setMnemonic('x');
        exitItem.setAccelerator(KeyStroke.getKeyStroke("(alt F4)"));
        exitItem.addActionListener(e -> handleExit());
        fileMenu.add(exitItem);

        // Tools menu
        JMenu toolsMenu = new JMenu("Tools");
        toolsMenu.setMnemonic('T');

        JMenuItem preferencesItem = new JMenuItem("Sở thích");
        preferencesItem.setMnemonic('P');
        preferencesItem.addActionListener(e -> showPreferences());
        toolsMenu.add(preferencesItem);

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('H');

        JMenuItem aboutItem = new JMenuItem("Về chúng tôi");
        aboutItem.setMnemonic('A');
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);

        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * Cấu hình khung
     */
    private void setupFrame() {
        setTitle("Task Manager - " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1400, 1000);
        setLocationRelativeTo(null);

        // Set minimum size
        setMinimumSize(new Dimension(800, 600));

        // Handle window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });
    }

    /**
     * Kiểm tra thông báo định kỳ và cập nhật badge
     */
    private void startNotificationCheck() {
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    long unreadCount = notificationDAO.getNotificationsByUser(currentUser.getUserId())
                            .stream()
                            .filter(notification -> !notification.isRead())
                            .count();
                    notificationBadge.setText(unreadCount > 0 ? String.valueOf(unreadCount) : "0");
                });
            }
        }, 0, 60000); // Kiểm tra mỗi 60 giây
    }

    /**
     * Tải lại dữ liệu
     */
    private void refreshAllPanels() {
        setStatus("Đang tải lại...");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // Refresh all panels
                dashboardPanel.refresh();
                projectPanel.refresh();
                taskPanel.refresh();
                notificationPanel.refresh();
                if (userPanel != null) {
                    userPanel.refresh();
                }
                return null;
            }

            @Override
            protected void done() {
                setStatus("Sẵn sàng");
            }
        };

        worker.execute();
    }

    /**
     * Hiển thị hộp thoại tùy chọn
     */
    private void showPreferences() {
        JOptionPane.showMessageDialog(this,
                "Chức năng tùy chọn chưa được triển khai.",
                "Sở thích",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Hiển thị hộp thoại Giới thiệu (About) theo layout/thước chữ thống nhất
     */
    private void showAbout() {
        JDialog dialog = new JDialog(this, "Giới thiệu", true);
        dialog.setLayout(new BorderLayout());

        // Main content panel with standard padding similar to other dialogs
        JPanel main = new JPanel(new GridBagLayout());
        main.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 0, 4, 0);

        // Header (icon + app name + version)
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel appIcon = new JLabel(loadIcon("/icons/app-icon.png"));
        JLabel title = new JLabel("Task Manager");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        JLabel version = new JLabel("Phiên bản 1.0.0");
        version.setForeground(new Color(0x6B7280));

        header.add(appIcon);
        header.add(title);
        header.add(new JLabel(" • "));
        header.add(version);

        main.add(header, gbc);

        // Description (keep content only, simple and centered width-wise via fill)
        gbc.gridy++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JLabel desc = new JLabel("<html>Ứng dụng quản lý công việc và phát triển dự án" +
                "<br/>Được xây dựng bằng Java Swing, MySQL, và FlatLaf" +
                "</html>");
        desc.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        main.add(desc, gbc);

        // Team (simple list, no custom cards)
        gbc.gridy++;
        JLabel teamLabel = new JLabel("Nhóm phát triển:");
        teamLabel.setFont(teamLabel.getFont().deriveFont(Font.BOLD));
        main.add(teamLabel, gbc);

        gbc.gridy++;
        JPanel teamList = new JPanel();
        teamList.setLayout(new BoxLayout(teamList, BoxLayout.Y_AXIS));
        String[] members = new String[]{
                "24410192 - Bạch Quang Minh",
                "24410246 - Nguyễn Đình Trưng",
                "24410169 - Nguyễn Phi Hùng",
                "24410216 - Nguyễn Võ Minh Quân",
                "24410257 - Nguyễn Sơn Vinh"
        };
        for (String m : members) {
            JLabel lb = new JLabel("• " + m);
            lb.setAlignmentX(Component.LEFT_ALIGNMENT);
            teamList.add(lb);
        }
        main.add(teamList, gbc);

        // Footer (Close button on the right similar to other dialogs)
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Đóng", loadIcon("/icons/close.png"));
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(closeBtn);

        dialog.add(main, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.getRootPane().setDefaultButton(closeBtn);
        dialog.setVisible(true);
    }

    /**
     * Tạo panel section compact với title, danh sách items và icon
     */
    private JPanel createCompactSectionPanel(String title, String[] items, String iconPath) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBackground(new Color(0xF5F7FA));

        // Section title với icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setBackground(new Color(0xF5F7FA));
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Tải icon
        JLabel iconLabel = new JLabel(loadIcon(iconPath));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0x1A3C5A));

        titlePanel.add(iconLabel);
        titlePanel.add(titleLabel);

        panel.add(titlePanel);

        // Items với bullet points
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        itemsPanel.setBackground(new Color(0xF5F7FA));

        for (String item : items) {
            JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            itemPanel.setBackground(new Color(0xF5F7FA));

            JLabel bulletLabel = new JLabel("• ");
            bulletLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            bulletLabel.setForeground(new Color(0x374151));

            JLabel itemLabel = new JLabel(item);
            itemLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            itemLabel.setForeground(new Color(0x374151));

            itemPanel.add(bulletLabel);
            itemPanel.add(itemLabel);

            itemsPanel.add(itemPanel);
            itemsPanel.add(Box.createVerticalStrut(5));
        }

        panel.add(Box.createVerticalStrut(10));
        panel.add(itemsPanel);

        return panel;
    }

    /**
     * Xử lý thoát ứng dụng
     */
    private void handleExit() {
        int option = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn thoát không?",
                "Xác nhận thoát",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            // Perform any cleanup here
            System.exit(0);
        }
    }

    /**
     * Cập nhật thanh trạng thái
     *
     * @param status Hiển thị thông báo trạng thái
     */
    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    /**
     * Lấy thông tin User hiện tại
     *
     * @return User hiện đang đăng nhập
     */
    public User getCurrentUser() {
        return currentUser;
    }
}