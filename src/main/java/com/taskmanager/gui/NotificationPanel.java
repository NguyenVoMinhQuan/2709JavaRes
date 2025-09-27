package com.taskmanager.gui;

import com.taskmanager.dao.NotificationDAO;
import com.taskmanager.model.Notification;
import com.taskmanager.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Panel hiển thị danh sách thông báo của người dùng
 */
public class NotificationPanel extends JPanel {

    private final NotificationDAO notificationDAO;
    private final User currentUser;
    private DefaultListModel<Notification> notificationListModel;
    private JList<Notification> notificationList;
    private JButton refreshButton;

    public NotificationPanel(User currentUser) {
        this.currentUser = currentUser;
        this.notificationDAO = new NotificationDAO();
        initializeComponents();
        setupLayout();
        loadNotifications();
    }

    private void initializeComponents() {
        notificationListModel = new DefaultListModel<>();
        notificationList = new JList<>(notificationListModel);
        notificationList.setCellRenderer(new NotificationCellRenderer());
        notificationList.setFixedCellHeight(-1); // Cho phép chiều cao linh hoạt theo nội dung
        notificationList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    Notification selected = notificationList.getSelectedValue();
                    if (selected != null && !selected.isRead()) {
                        notificationDAO.markAsRead(selected.getNotificationId());
                        selected.setRead(true);
                        notificationList.repaint();
                    }
                }
            }
        });

        // Tùy chỉnh style cho danh sách
        notificationList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        notificationList.setBackground(new Color(0xF5F7FA));
        notificationList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tạo nút làm mới
        refreshButton = new JButton("Tải lại", loadIcon("/icons/sync.png"));
        refreshButton.addActionListener(e -> refresh());
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Thông báo"));

        // Thêm nút làm mới ở trên cùng
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setOpaque(false);
        topPanel.add(refreshButton);
        add(topPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(notificationList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Tải lại danh sách thông báo
     */
    public void refresh() {
        loadNotifications();
        revalidate();
        repaint();
    }

    private void loadNotifications() {
        notificationListModel.clear();
        java.util.List<Notification> notifications = notificationDAO.getNotificationsByUser(currentUser.getUserId());
        for (Notification notification : notifications) {
            notificationListModel.addElement(notification);
        }
        if (notifications.isEmpty()) {
            // Thêm phần tử ảo để hiển thị trạng thái rỗng (renderer sẽ xử lý)
        }
        // Hiển thị thông báo popup nếu có thông báo mới
        long unreadCount = notifications.stream().filter(n -> !n.isRead()).count();
        if (unreadCount > 0) {
            JOptionPane.showMessageDialog(this,
                    "Bạn có " + unreadCount + " thông báo mới!",
                    "Thông báo mới",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Renderer tùy chỉnh để hiển thị thông báo dưới dạng layout rõ ràng
    private static class NotificationCellRenderer extends JPanel implements ListCellRenderer<Notification> {
        private final JLabel iconLabel = new JLabel(loadIcon("/icons/notification.png"));
        private final JLabel messageLabel = new JLabel();
        private final JLabel metaLabel = new JLabel();
        private final JLabel badgeLabel = new JLabel("MỚI");
        private final Color unreadColor = new Color(0x0D47A1);
        private final Color readColor = new Color(0x455A64);
        private final Color selectionBg = new Color(0xE3F2FD);
        private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        public NotificationCellRenderer() {
            setLayout(new BorderLayout(8, 0));
            setOpaque(true);

            JPanel center = new JPanel();
            center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
            center.setOpaque(false);

            messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            metaLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            metaLabel.setForeground(new Color(0x78909C));

            JPanel topLine = new JPanel(new BorderLayout());
            topLine.setOpaque(false);
            topLine.add(messageLabel, BorderLayout.CENTER);
            badgeLabel.setOpaque(true);
            badgeLabel.setForeground(Color.WHITE);
            badgeLabel.setBackground(new Color(0xFF6F00));
            badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
            badgeLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            topLine.add(badgeLabel, BorderLayout.EAST);

            center.add(topLine);
            center.add(Box.createVerticalStrut(4));
            center.add(metaLabel);

            add(iconLabel, BorderLayout.WEST);
            add(center, BorderLayout.CENTER);

            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xECEFF1)),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Notification> list, Notification value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value == null) return this;

            // Message
            messageLabel.setText(value.getMessage());

            // Meta text
            StringBuilder meta = new StringBuilder();
            if (value.getCreatedAt() != null) {
                meta.append("Lúc ").append(fmt.format(value.getCreatedAt()));
            }
            if (value.getRelatedProjectId() > 0) {
                meta.append("  •  Dự án #").append(value.getRelatedProjectId());
            }
            if (value.getRelatedTaskId() > 0) {
                meta.append("  •  Task #").append(value.getRelatedTaskId());
            }
            metaLabel.setText(meta.toString());

            // Badge & colors
            boolean unread = !value.isRead();
            badgeLabel.setVisible(unread);
            messageLabel.setFont(messageLabel.getFont().deriveFont(unread ? Font.BOLD : Font.PLAIN));
            messageLabel.setForeground(unread ? unreadColor : readColor);

            // Background on selection
            setBackground(isSelected ? selectionBg : Color.WHITE);

            return this;
        }
    }
}