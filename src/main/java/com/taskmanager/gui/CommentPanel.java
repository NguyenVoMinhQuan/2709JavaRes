package com.taskmanager.gui;

import com.taskmanager.dao.CommentDAO;
import com.taskmanager.model.Comment;
import com.taskmanager.model.User;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Bảng điều khiển cho các bình luận liên quan đến một tác vụ
 * Xử lý hiển thị, thêm và xóa bình luận cho một task được chọn.
 */
public class CommentPanel extends JPanel {

    private final User currentUser;
    private final CommentDAO commentDAO;
    private JList<Comment> commentList;
    private DefaultListModel<Comment> commentListModel;
    private JTextArea commentArea;
    private JButton addCommentButton;
    private JButton deleteCommentButton;
    private int currentTaskId = -1;

    /**
     * Tạo bảng điều khiển bình luận
     *
     * @param user Người dùng hiện tại
     */
    public CommentPanel(User user) {
        this.currentUser = user;
        this.commentDAO = new CommentDAO();

        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }

    /**
     * Khởi tạo các thành phần GUI
     */
    private void initializeComponents() {
        commentListModel = new DefaultListModel<>();
        commentList = new JList<>(commentListModel);
        commentList.setCellRenderer(new CommentCellRenderer());
        commentList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        commentList.setBackground(new Color(0xF5F7FA));
        commentList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        commentArea = new JTextArea(3, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC), 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        addCommentButton = new JButton("Thêm bình luận", loadIcon("/icons/plus.png"));
        deleteCommentButton = new JButton("Xóa bình luận", loadIcon("/icons/minus.png"));

        // Initially disable buttons
        addCommentButton.setEnabled(false);
        deleteCommentButton.setEnabled(false);
    }

    /**
     * Thiết lập bố cục của các thành phần
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Bình luận"));

        JScrollPane commentScrollPane = new JScrollPane(commentList);
        commentScrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel commentInputPanel = new JPanel(new BorderLayout(10, 10));
        commentInputPanel.setOpaque(false);
        commentInputPanel.add(commentArea, BorderLayout.CENTER);

        JPanel commentButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        commentButtonPanel.setOpaque(false);
        commentButtonPanel.add(addCommentButton);
        commentButtonPanel.add(deleteCommentButton);
        commentInputPanel.add(commentButtonPanel, BorderLayout.SOUTH);

        add(commentScrollPane, BorderLayout.CENTER);
        add(commentInputPanel, BorderLayout.SOUTH);
    }

    /**
     * Thiết lập trình xử lý sự kiện cho các thành phần
     */
    private void setupEventHandlers() {
        commentList.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    Comment selected = commentList.getSelectedValue();
                    boolean canDelete = selected != null &&
                            (currentUser.getUserId() == selected.getUserId() ||
                                    "admin".equalsIgnoreCase(currentUser.getRole()));
                    deleteCommentButton.setEnabled(canDelete);
                }
            }
        });

        addCommentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addComment();
            }
        });

        deleteCommentButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteComment();
            }
        });
    }

    /**
     * Tải danh sách bình luận cho một task cụ thể
     *
     * @param taskId ID của task
     */
    public void loadComments(int taskId) {
        currentTaskId = taskId;
        commentListModel.clear();
        if (taskId != -1) {
            List<Comment> comments = commentDAO.getCommentsByTask(taskId);
            for (Comment comment : comments) {
                commentListModel.addElement(comment);
            }
            addCommentButton.setEnabled(true);
        } else {
            addCommentButton.setEnabled(false);
        }
        deleteCommentButton.setEnabled(false);
    }

    /**
     * Thêm bình luận mới
     */
    private void addComment() {
        if (currentTaskId == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một task để thêm bình luận!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String commentText = commentArea.getText().trim();
        if (commentText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập nội dung bình luận!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Comment comment = new Comment(currentTaskId, currentUser.getUserId(), commentText);
        if (commentDAO.createComment(comment)) {
            commentArea.setText("");
            loadComments(currentTaskId);
            JOptionPane.showMessageDialog(this, "Thêm bình luận thành công!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Không thể thêm bình luận!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xóa bình luận được chọn
     */
    private void deleteComment() {
        Comment selected = commentList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một bình luận để xóa!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (currentUser.getUserId() != selected.getUserId() && !"admin".equalsIgnoreCase(currentUser.getRole())) {
            JOptionPane.showMessageDialog(this, "Bạn không có quyền xóa bình luận này!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int option = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa bình luận này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            if (commentDAO.deleteComment(selected.getCommentId())) {
                loadComments(currentTaskId);
                JOptionPane.showMessageDialog(this, "Xóa bình luận thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa bình luận!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Renderer tùy chỉnh để hiển thị bình luận
    private static class CommentCellRenderer extends JPanel implements ListCellRenderer<Comment> {
        private final JLabel authorLabel = new JLabel();
        private final JLabel timeLabel = new JLabel();
        private final JLabel contentLabel = new JLabel();
        private final Color selectionBg = new Color(0xE3F2FD);

        public CommentCellRenderer() {
            setLayout(new BorderLayout(8, 0));
            setOpaque(true);

            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            authorLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
            Color authorColor = new Color(0x263238);
            authorLabel.setForeground(authorColor);
            timeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            Color timeColor = new Color(0x78909C);
            timeLabel.setForeground(timeColor);
            header.add(authorLabel, BorderLayout.WEST);
            header.add(timeLabel, BorderLayout.EAST);

            contentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            contentLabel.setForeground(new Color(0x37474F));

            JPanel center = new JPanel();
            center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
            center.setOpaque(false);
            center.add(header);
            center.add(Box.createVerticalStrut(4));
            center.add(contentLabel);

            add(center, BorderLayout.CENTER);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xECEFF1)),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Comment> list, Comment value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value == null) return this;
            String author = value.getUser() != null ? value.getUser().getFullName() : ("User #" + value.getUserId());
            authorLabel.setText(author);
            timeLabel.setText(value.getCreatedAt() != null ? value.getCreatedAt().toString() : "");
            // Sử dụng HTML để xuống dòng nội dung dài
            String safeContent = value.getCommentText() == null ? "" : value.getCommentText();
            contentLabel.setText("<html><body style='width: 100%'>" + escapeHtml(safeContent) + "</body></html>");

            setBackground(isSelected ? selectionBg : Color.WHITE);
            return this;
        }

        private String escapeHtml(String s) {
            return s.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
        }
    }
}