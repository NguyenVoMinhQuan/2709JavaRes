package com.taskmanager.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.Calendar;

/**
 * A lightweight, dependency-free date-time picker based on JSpinner
 * that provides a consistent layout and format across the application.
 *
 * Format: yyyy-MM-dd HH:mm (24h)
 */
public class DatePickerField extends JPanel {
    private final JSpinner spinner;

    public DatePickerField() {
        this(null);
    }

    public DatePickerField(Date initialDate) {
        setLayout(new BorderLayout());
        SpinnerDateModel model = new SpinnerDateModel();
        spinner = new JSpinner(model);
        // Set editor with consistent format
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm");
        spinner.setEditor(editor);
        // Prefer reasonable width
        Dimension pref = spinner.getPreferredSize();
        pref.width = Math.max(pref.width, 180);
        spinner.setPreferredSize(pref);

        if (initialDate != null) {
            spinner.setValue(initialDate);
        }

        add(spinner, BorderLayout.CENTER);
    }

    public void setDate(Date date) {
        if (date == null) {
            // Fallback to now if null is provided
            spinner.setValue(new Date());
        } else {
            spinner.setValue(date);
        }
    }

    public Date getDate() {
        return (Date) spinner.getValue();
    }

    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        spinner.setEnabled(enabled);
    }

    public void setMinimum(Date min) {
        SpinnerDateModel model = (SpinnerDateModel) spinner.getModel();
        model.setStart(min);
    }

    public void setMaximum(Date max) {
        SpinnerDateModel model = (SpinnerDateModel) spinner.getModel();
        model.setEnd(max);
    }

    public void setStepMinutes(int minutes) {
        SpinnerDateModel model = (SpinnerDateModel) spinner.getModel();
        model.setCalendarField(Calendar.MINUTE);
        // No direct step control, but MINUTE field will be used for increment/decrement
    }
}
