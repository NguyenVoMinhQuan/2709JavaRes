package com.taskmanager.gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * Central place to apply FlatLaf and consistent UI defaults for the whole app.
 */
public final class UiTheme {
    private static final Logger log = LoggerFactory.getLogger(UiTheme.class);
    private UiTheme() {}

    public static void setupLookAndFeel() {
        try {
            FlatLightLaf.setup();
        } catch (Exception e) {
            // fallback to system laf
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        // Global fonts
        Font uiFont = new Font("SansSerif", Font.PLAIN, 14);
        UIManager.put("defaultFont", uiFont);

        // Component arcs & paddings (FlatLaf)
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);

        // Table defaults
        UIManager.put("Table.showHorizontalLines", Boolean.TRUE);
        UIManager.put("Table.showVerticalLines", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.rowHeight", 28);

        // Button defaults
        UIManager.put("Button.minimumHeight", 36);
        UIManager.put("Button.font", uiFont.deriveFont(Font.BOLD, 14f));

        // Label defaults
        UIManager.put("Label.font", uiFont);
    }

    /**
     * Apply common properties to input fields (JTextField/JPasswordField) using FlatLaf client props.
     */
    public static void styleInput(JComponent comp, String placeholder) {
        comp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        comp.putClientProperty(FlatClientProperties.MINIMUM_WIDTH, 260);
        comp.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, Boolean.TRUE);
        comp.setFont(new Font("SansSerif", Font.PLAIN, 14));
        // add standard margin
        comp.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    /**
     * Tải icon từ tài nguyên
     * @param path Đường dẫn đến file icon trong thư mục resources
     * @return ImageIcon hoặc null nếu không tìm thấy
     */
    public static Icon loadIcon(String path) {
        try {
            URL iconURL = UiTheme.class.getResource(path);
            if (iconURL != null) {
                Image img = new ImageIcon(iconURL).getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception ignore) {
            log.error("error loading icon at path: {}", path);
            return null;
        }
        return null;
    }
}
