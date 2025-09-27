package com.taskmanager.gui;

import com.taskmanager.dao.ProjectDAO;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.dao.CommentDAO;
import com.taskmanager.model.Project;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Apache POI
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xddf.usermodel.chart.*;

import static com.taskmanager.gui.UiTheme.loadIcon;

/**
 * Bảng quản lý dự án
 *
 * Cung cấp giao diện để quản lý dự án bao gồm
 * các thao tác tạo, đọc, cập nhật và xóa
 */
public class ProjectPanel extends JPanel {
    
    private final User currentUser;
    private final ProjectDAO projectDAO;
    private final TaskDAO taskDAO;
    private final CommentDAO commentDAO;
    
    // Components
    private JTable projectTable;
    private JScrollPane tableScrollPane;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton exportButton;
    
    // Data
    private List<Project> projects;
    private DefaultTableModel tableModel;

    /**
     * Tạo bảng điều khiển dự án
     *
     * @param user hiện đang đăng nhập
     */
    public ProjectPanel(User user) {
        this.currentUser = user;
        this.projectDAO = new ProjectDAO();
        this.taskDAO = new TaskDAO();
        this.commentDAO = new CommentDAO();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadProjects();
    }

    /**
     * Khởi tạo tất cả các thành phần GUI
     */
    private void initializeComponents() {
        // Buttons
        addButton = new JButton("Thêm dự án", loadIcon("/icons/plus.png"));
        editButton = new JButton("Chỉnh sửa dự án", loadIcon("/icons/edit.png"));
        deleteButton = new JButton("Xóa dự án", loadIcon("/icons/minus.png"));
        refreshButton = new JButton("Tải lại", loadIcon("/icons/sync.png"));
        exportButton = new JButton("Xuất báo cáo", loadIcon("/icons/report.png"));
        
        // Table
        String[] columnNames = {"ID", "Tên dự án", "Trạng thái", "Người tạo", "Ngày tạo"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        projectTable = new JTable(tableModel);
        projectTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableUtils.styleTable(projectTable);

        // Hide ID column
        projectTable.getColumnModel().getColumn(0).setMinWidth(0);
        projectTable.getColumnModel().getColumn(0).setMaxWidth(0);
        projectTable.getColumnModel().getColumn(0).setWidth(0);

        // Align columns
        if (projectTable.getColumnCount() >= 5) {
            TableUtils.alignColumn(projectTable, 1, SwingConstants.LEFT); // name
            TableUtils.alignColumn(projectTable, 2, SwingConstants.CENTER); // status
            TableUtils.alignColumn(projectTable, 3, SwingConstants.LEFT); // creator
            TableUtils.alignColumn(projectTable, 4, SwingConstants.CENTER); // created date
            TableUtils.setPreferredWidths(projectTable, 0, 220, 120, 160, 140);
        }

        tableScrollPane = new JScrollPane(projectTable);

        // Initially disable edit/delete buttons
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        exportButton.setEnabled(false);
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
        buttonPanel.add(deleteButton);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        
        add(buttonPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
    }

    /**
     * Thiết lập trình xử lý sự kiện
     */
    private void setupEventHandlers() {
        // Table selection listener
        projectTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = projectTable.getSelectedRow() != -1;
                editButton.setEnabled(hasSelection);
                deleteButton.setEnabled(hasSelection);
                exportButton.setEnabled(hasSelection);
            }
        });
        
        // Button listeners
        addButton.addActionListener(e -> showAddProjectDialog());
        editButton.addActionListener(e -> showEditProjectDialog());
        deleteButton.addActionListener(e -> deleteSelectedProject());
        refreshButton.addActionListener(e -> loadProjects());
        exportButton.addActionListener(e -> exportSelectedProject());
        
        // Double-click to edit
        projectTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && projectTable.getSelectedRow() != -1) {
                    showEditProjectDialog();
                }
            }
        });
    }

    /**
     * Tải dự án từ cơ sở dữ liệu
     */
    private void loadProjects() {
        SwingWorker<List<Project>, Void> worker = new SwingWorker<List<Project>, Void>() {
            @Override
            protected List<Project> doInBackground() throws Exception {
                return projectDAO.getAllProjects();
            }
            
            @Override
            protected void done() {
                try {
                    projects = get();
                    updateTable();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(ProjectPanel.this,
                        "Error loading projects: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }

    /**
     * Cập nhật bảng với dữ liệu dự án hiện tại
     */
    private void updateTable() {
        tableModel.setRowCount(0);
        
        for (Project project : projects) {
            Object[] row = {
                project.getProjectId(),
                project.getProjectName(),
                project.getStatus(),
                project.getCreatedByUser() != null ? project.getCreatedByUser().getFullName() : "N/A",
                project.getCreatedAt() != null ? project.getCreatedAt().toLocalDate().toString() : "N/A"
            };
            tableModel.addRow(row);
        }
    }

    /**
     * Hiển thị hộp thoại thêm dự án
     */
    private void showAddProjectDialog() {
        ProjectDialog dialog = new ProjectDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Add Project",
            null,
            currentUser
        );
        
        dialog.setVisible(true);
        
        if (dialog.getResult() == ProjectDialog.Result.OK) {
            Project newProject = dialog.getProject();
            if (projectDAO.createProject(newProject)) {
                loadProjects();
                JOptionPane.showMessageDialog(this,
                    "Tạo dự án thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Tạo dữ án thất bại!.",
                    "Thất bại",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Hiển thị hộp thoại chỉnh sửa dự án
     */
    private void showEditProjectDialog() {
        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int projectId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Project project = projects.stream()
            .filter(p -> p.getProjectId() == projectId)
            .findFirst()
            .orElse(null);
        
        if (project == null) return;
        
        ProjectDialog dialog = new ProjectDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Chỉnh sửa dự án",
            project,
            currentUser
        );
        
        dialog.setVisible(true);
        
        if (dialog.getResult() == ProjectDialog.Result.OK) {
            Project updatedProject = dialog.getProject();
            if (projectDAO.updateProject(updatedProject)) {
                loadProjects();
                JOptionPane.showMessageDialog(this,
                    "Cập nhật dự án thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Cập nhật dự án thất bại!.",
                    "Thất bại",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Xóa dự án đã chọn
     */
    private void deleteSelectedProject() {
        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int projectId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String projectName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int option = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc chắn muốn xóa dự án không'" + projectName + "'?\n" +
            "Không thể hoàn tác hành động này và cũng sẽ xóa tất cả các tác vụ liên quan.",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (option == JOptionPane.YES_OPTION) {
            if (projectDAO.deleteProject(projectId)) {
                loadProjects();
                JOptionPane.showMessageDialog(this,
                    "Xóa dự án thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Xóa dự án thất bại !",
                    "Thất bại",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Tải dữ liệu dự án
     */
    public void refresh() {
        loadProjects();
    }

    private void exportSelectedProject() {
        int selectedRow = projectTable.getSelectedRow();
        if (selectedRow == -1) return;
        int projectId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Project project = projects.stream().filter(p -> p.getProjectId() == projectId).findFirst().orElse(null);
        if (project == null) return;

        // Compute KPIs
        int totalTasks = taskDAO.countTasksByProject(projectId);
        int completedTasks = taskDAO.countCompletedTasksByProject(projectId);
        double completionRate = totalTasks == 0 ? 0.0 : (completedTasks * 100.0 / totalTasks);
        int highPriorityTasks = taskDAO.countHighPriorityTasksByProject(projectId);
        int memberCount = taskDAO.countDistinctAssigneesByProject(projectId);
        int totalComments = commentDAO.countCommentsByProject(projectId);

        int[] mostCommented = commentDAO.findTaskWithMostCommentsByProject(projectId);
        String mostCommentedTaskName = "N/A";
        int mostCommentedCount = 0;
        if (mostCommented != null) {
            Task t = taskDAO.getTaskById(mostCommented[0]);
            if (t != null) mostCommentedTaskName = t.getTaskName();
            mostCommentedCount = mostCommented[1];
        }

        Integer longestTaskId = taskDAO.findTaskIdWithLongestCompletionByProject(projectId);
        String longestTaskName = "N/A";
        String longestTaskDuration = "N/A";
        if (longestTaskId != null) {
            Task t = taskDAO.getTaskById(longestTaskId);
            if (t != null && t.getCreatedAt() != null && t.getUpdatedAt() != null) {
                longestTaskName = t.getTaskName();
                Duration d = Duration.between(t.getCreatedAt(), t.getUpdatedAt());
                longestTaskDuration = formatDuration(d);
            }
        }

        // Excel workbook
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Báo cáo dự án");

            // Styles
            CellStyle titleStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short)18);
            titleStyle.setFont(titleFont);

            CellStyle headerStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle cellStyle = wb.createCellStyle();
            cellStyle.setBorderTop(BorderStyle.THIN);
            cellStyle.setBorderBottom(BorderStyle.THIN);
            cellStyle.setBorderLeft(BorderStyle.THIN);
            cellStyle.setBorderRight(BorderStyle.THIN);

            int rowIdx = 0;

            // Title
            Row titleRow = sheet.createRow(rowIdx++);
            titleRow.setHeightInPoints(28);
            Cell titleCell = titleRow.createCell(0);
            String projectName = project.getProjectName();
            titleCell.setCellValue("Báo cáo dự án: " + projectName);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0,0,0,3));

            // Meta info
            Row infoRow1 = sheet.createRow(rowIdx++);
            infoRow1.createCell(0).setCellValue("Tên dự án");
            infoRow1.getCell(0).setCellStyle(headerStyle);
            infoRow1.createCell(1).setCellValue(projectName);
            infoRow1.getCell(1).setCellStyle(cellStyle);

            Row infoRow2 = sheet.createRow(rowIdx++);
            infoRow2.createCell(0).setCellValue("Người xuất báo cáo");
            infoRow2.getCell(0).setCellStyle(headerStyle);
            infoRow2.createCell(1).setCellValue(currentUser.getFullName());
            infoRow2.getCell(1).setCellStyle(cellStyle);

            Row infoRow3 = sheet.createRow(rowIdx++);
            infoRow3.createCell(0).setCellValue("Thời gian xuất");
            infoRow3.getCell(0).setCellStyle(headerStyle);
            String exportedAt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(LocalDateTime.now());
            infoRow3.createCell(1).setCellValue(exportedAt);
            infoRow3.getCell(1).setCellStyle(cellStyle);

            Row infoRow4 = sheet.createRow(rowIdx++);
            infoRow4.createCell(0).setCellValue("Ngày tạo dự án");
            infoRow4.getCell(0).setCellStyle(headerStyle);
            String createdAtStr = project.getCreatedAt() != null ? project.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "N/A";
            infoRow4.createCell(1).setCellValue(createdAtStr);
            infoRow4.getCell(1).setCellStyle(cellStyle);

            Row infoRow5 = sheet.createRow(rowIdx++);
            infoRow5.createCell(0).setCellValue("Đã kéo dài bao lâu");
            infoRow5.getCell(0).setCellStyle(headerStyle);
            String elapsed = project.getCreatedAt() != null ? formatDuration(Duration.between(project.getCreatedAt(), LocalDateTime.now())) : "N/A";
            infoRow5.createCell(1).setCellValue(elapsed);
            infoRow5.getCell(1).setCellStyle(cellStyle);

            rowIdx++; // empty row

            // KPI table header
            Row kpiHeader = sheet.createRow(rowIdx++);
            Cell k0 = kpiHeader.createCell(0); k0.setCellValue("KPI"); k0.setCellStyle(headerStyle);
            Cell k1 = kpiHeader.createCell(1); k1.setCellValue("Giá trị"); k1.setCellStyle(headerStyle);

            // KPI rows
            String[][] kpis = new String[][]{
                    {"Số thành viên tham gia", String.valueOf(memberCount)},
                    {"Số task", String.valueOf(totalTasks)},
                    {"Số task đã hoàn tất", String.valueOf(completedTasks)},
                    {"Tỉ lệ task đã hoàn tất", String.format("%.2f%%", completionRate)},
                    {"Số task có priority cao (High/Urgent)", String.valueOf(highPriorityTasks)},
                    {"Tổng số comment", String.valueOf(totalComments)},
                    {"Task có nhiều comment nhất", mostCommentedTaskName + " (" + mostCommentedCount + ")"},
                    {"Task tốn nhiều thời gian hoàn thành nhất", longestTaskName + " (" + longestTaskDuration + ")"}
            };
            for (String[] kv : kpis) {
                Row r = sheet.createRow(rowIdx++);
                Cell c0 = r.createCell(0); c0.setCellValue(kv[0]); c0.setCellStyle(cellStyle);
                Cell c1 = r.createCell(1); c1.setCellValue(kv[1]); c1.setCellStyle(cellStyle);
            }

            // Status data for chart
            int todo = taskDAO.countTasksByProjectAndStatus(projectId, Task.STATUS_TODO);
            int inProgress = taskDAO.countTasksByProjectAndStatus(projectId, Task.STATUS_IN_PROGRESS);
            int testing = taskDAO.countTasksByProjectAndStatus(projectId, Task.STATUS_TESTING);
            int done = taskDAO.countTasksByProjectAndStatus(projectId, Task.STATUS_COMPLETED);
            int cancelled = taskDAO.countTasksByProjectAndStatus(projectId, Task.STATUS_CANCELLED);

            int statusTotal = todo + inProgress + testing + done + cancelled;

            rowIdx++; // empty
            int statusTableStart = rowIdx;
            Row stHeader = sheet.createRow(rowIdx++);
            Cell s0 = stHeader.createCell(0); s0.setCellValue("Trạng thái"); s0.setCellStyle(headerStyle);
            Cell s1 = stHeader.createCell(1); s1.setCellValue("Số lượng"); s1.setCellStyle(headerStyle);

            String[] labels = new String[]{"To Do","In Progress","Testing","Completed","Cancelled"};
            int[] values = new int[]{todo,inProgress,testing,done,cancelled};

            int plotted = 0;
            for (int i = 0; i < labels.length; i++) {
                if (values[i] > 0) {
                    Row r = sheet.createRow(rowIdx++);
                    r.createCell(0).setCellValue(labels[i]);
                    r.createCell(1).setCellValue(values[i]);
                    r.getCell(0).setCellStyle(cellStyle);
                    r.getCell(1).setCellStyle(cellStyle);
                    plotted++;
                }
            }

            // Autosize columns for first two columns
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            // Create pie chart if data exists
            if (statusTotal > 0 && plotted > 0) {
                int chartRowStart = statusTableStart;
                int chartRowEnd = rowIdx - 1;

                var drawing = sheet.createDrawingPatriarch();
                var anchor = drawing.createAnchor(0, 0, 0, 0, 3, statusTableStart, 9, statusTableStart + 18);
                var chart = drawing.createChart(anchor);
                chart.setTitleText("Biểu đồ trạng thái Task");
                chart.setTitleOverlay(false);
                XDDFChartLegend legend = chart.getOrAddLegend();
                legend.setPosition(LegendPosition.RIGHT);

                XDDFDataSource<String> cat = XDDFDataSourcesFactory.fromStringCellRange(sheet,
                        new CellRangeAddress(chartRowStart + 1, chartRowEnd, 0, 0));
                XDDFNumericalDataSource<Double> val = XDDFDataSourcesFactory.fromNumericCellRange(sheet,
                        new CellRangeAddress(chartRowStart + 1, chartRowEnd, 1, 1));

                XDDFChartData data = chart.createData(ChartTypes.PIE, null, null);
                XDDFChartData.Series series = data.addSeries(cat, val);
                series.setTitle("Task theo trạng thái", null);
                chart.plot(data);
            }

            // Save file
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Lưu báo cáo dự án (.xlsx)");
            javax.swing.filechooser.FileNameExtensionFilter filter = new javax.swing.filechooser.FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx");
            chooser.setFileFilter(filter);
            String defaultName = "du_an_" + projectId + "_" + DateTimeFormatter.ofPattern("yyyyMMdd").format(LocalDateTime.now()) + ".xlsx";
            chooser.setSelectedFile(new File(defaultName));
            int result = chooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    wb.write(fos);
                    JOptionPane.showMessageDialog(this, "Xuất báo cáo thành công: " + file.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi khi ghi file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tạo báo cáo: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatDuration(Duration d) {
        long days = d.toDays();
        long hours = d.minusDays(days).toHours();
        long minutes = d.minusDays(days).minusHours(hours).toMinutes();
        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append(" ngày ");
        if (hours > 0) sb.append(hours).append(" giờ ");
        if (minutes > 0) sb.append(minutes).append(" phút");
        if (sb.length() == 0) return "< 1 phút";
        return sb.toString().trim();
    }
}