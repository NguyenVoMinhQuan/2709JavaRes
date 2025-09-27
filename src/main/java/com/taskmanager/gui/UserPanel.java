package com.taskmanager.gui;

import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Bảng quản lý người dùng (Chỉ dành cho Admin)
 *
 * Cung cấp giao diện để quản lý người dùng bao gồm
 * các thao tác tạo, đọc, cập nhật
 */
public class UserPanel extends JPanel {
    
    private User currentUser;
    private UserDAO userDAO;
    
    // Components
    private JTable userTable;
    private JScrollPane tableScrollPane;
    private JButton addButton;
    private JButton editButton;
    private JButton refreshButton;
    
    // Data
    private List<User> users;
    private DefaultTableModel tableModel;

    /**
     * Tạo bảng điều khiển người dùng
     *
     * @param user Người dùng hiện đang đăng nhập (admin)
     */
    public UserPanel(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadUsers();
    }

    /**
     * Khởi tạo tất cả các thành phần GUI
     */
    private void initializeComponents() {
        // Buttons
        addButton = new JButton("Thêm tài khoản", loadIcon("/icons/plus.png"));
        editButton = new JButton("Chỉnh sửa tài khoản", loadIcon("/icons/edit.png"));
        refreshButton = new JButton("Tải lại", loadIcon("/icons/sync.png"));
        
        // Table
        String[] columnNames = {"ID", "Tài khoản", "Email", "Tên", "Quyền Hạn", "Trạng thái", "Ngày tạo"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.setRowHeight(25);
        userTable.getTableHeader().setReorderingAllowed(false);
        
        // Hide ID column
        userTable.getColumnModel().getColumn(0).setMinWidth(0);
        userTable.getColumnModel().getColumn(0).setMaxWidth(0);
        userTable.getColumnModel().getColumn(0).setWidth(0);
        
        tableScrollPane = new JScrollPane(userTable);
        
        // Initially disable edit button
        editButton.setEnabled(false);
    }

    /**
     * Thiết lập bố cục của các thành phần
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(refreshButton);
        
        add(buttonPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
    }

    /**
     * Thiết lập trình xử lý sự kiện
     */
    private void setupEventHandlers() {
        // Table selection listener
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = userTable.getSelectedRow() != -1;
                editButton.setEnabled(hasSelection);
            }
        });
        
        // Button listeners
        addButton.addActionListener(e -> showAddUserDialog());
        editButton.addActionListener(e -> showEditUserDialog());
        refreshButton.addActionListener(e -> loadUsers());
        
        // Double-click to edit
        userTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && userTable.getSelectedRow() != -1) {
                    showEditUserDialog();
                }
            }
        });
    }

    /**
     * Tải người dùng từ cơ sở dữ liệu
     */
    private void loadUsers() {
        SwingWorker<List<User>, Void> worker = new SwingWorker<List<User>, Void>() {
            @Override
            protected List<User> doInBackground() throws Exception {
                return userDAO.getAllUsers();
            }
            
            @Override
            protected void done() {
                try {
                    users = get();
                    updateTable();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(UserPanel.this,
                        "Error loading users: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }

    /**
     * Cập nhật bảng với dữ liệu người dùng hiện tại
     */
    private void updateTable() {
        tableModel.setRowCount(0);
        
        for (User user : users) {
            Object[] row = {
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isActive() ? "Đang hoạt động" : "Bị khoá",
                user.getCreatedAt() != null ? user.getCreatedAt().toLocalDate().toString() : "N/A"
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Hiển thị hộp thoại thêm người dùng
     */
    private void showAddUserDialog() {
        UserDialog dialog = new UserDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Thêm người dùng",
            null
        );
        
        dialog.setVisible(true);
        
        if (dialog.getResult() == UserDialog.Result.OK) {
            User newUser = dialog.getUser();
            if (userDAO.createUser(newUser)) {
                loadUsers();
                JOptionPane.showMessageDialog(this,
                    "Người dùng đã được tạo thành công!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Có lỗi khi tạo người dùng.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Hiển thị hộp thoại chỉnh sửa người dùng
     */
    private void showEditUserDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int userId = (Integer) tableModel.getValueAt(selectedRow, 0);
        User user = users.stream()
            .filter(u -> u.getUserId() == userId)
            .findFirst()
            .orElse(null);
        
        if (user == null) return;
        
        UserDialog dialog = new UserDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Chỉnh sửa người dùng",
            user
        );
        
        dialog.setVisible(true);
        
        if (dialog.getResult() == UserDialog.Result.OK) {
            User updatedUser = dialog.getUser();
            if (userDAO.updateUser(updatedUser)) {
                loadUsers();
                JOptionPane.showMessageDialog(this,
                    "Người dùng đã cập nhật thành công!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Có lỗi khi cập nhật người dùng.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Làm mới dữ liệu người dùng
     */
    public void refresh() {
        loadUsers();
    }
}