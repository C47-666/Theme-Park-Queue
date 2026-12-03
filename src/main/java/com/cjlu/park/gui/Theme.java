package com.cjlu.park.gui;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * One palette for the whole application: pale blue sky, frosted white panels,
 * a confident blue accent and dark navy text. Everything is defined here so the
 * seven screens stay visually consistent.
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(0xC7D8F0);
    public static final Color BACKGROUND_DARK = new Color(0xA7C3E8);
    public static final Color SURFACE = new Color(255, 255, 255, 188);
    public static final Color SURFACE_SOLID = new Color(0xF7FAFF);
    public static final Color SURFACE_LIGHT = new Color(255, 255, 255, 225);
    public static final Color BORDER = new Color(255, 255, 255, 170);
    public static final Color GRID = new Color(0x9C, 0xB4, 0xD6, 90);

    public static final Color TEXT = new Color(0x1B3458);
    public static final Color MUTED = new Color(0x5B7294);
    public static final Color PRIMARY = new Color(0x2B6EBD);
    public static final Color PRIMARY_DARK = new Color(0x21568F);
    public static final Color PRIMARY_FOREGROUND = Color.WHITE;

    public static final Color SIDEBAR = new Color(220, 234, 249, 215);
    public static final Color SIDEBAR_SELECTED = new Color(255, 255, 255, 225);
    public static final Color ACCENT = new Color(0x6EA8E8);
    public static final Color DANGER = new Color(0xD95F73);
    public static final Color SUCCESS = new Color(0x1F9D6B);
    public static final Color TRACK = new Color(0xC5D8F0);

    private static final String FAMILY = "Helvetica Neue";

    private Theme() {
    }

    public static Font regular(int size) {
        return new Font(FAMILY, Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font(FAMILY, Font.BOLD, size);
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(bold(22));
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel subheading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(bold(14));
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel body(String text) {
        JLabel label = new JLabel(text);
        label.setFont(regular(13));
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(regular(12));
        label.setForeground(MUTED);
        return label;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(new EmptyBorder(0, 0, 0, 0));
        pane.getViewport().setBackground(new Color(0xF7FAFF));
        pane.setBackground(new Color(0xF7FAFF));
        return pane;
    }

    /** Consistent look for text fields, spinners and combo boxes. */
    public static void styleInput(javax.swing.JComponent field) {
        field.setFont(regular(13));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT);
        field.setOpaque(true);
        field.setPreferredSize(new java.awt.Dimension(230, 32));
        if (field instanceof javax.swing.JTextField
                || field instanceof javax.swing.JComboBox<?>
                || field instanceof javax.swing.JSpinner) {
            field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new Color(0xB9CDE8)),
                    new EmptyBorder(4, 8, 4, 8)));
        }

        // Metal still paints the editor of a spinner light grey unless its text
        // field is styled explicitly.
        if (field instanceof javax.swing.JSpinner) {
            javax.swing.JSpinner spinner = (javax.swing.JSpinner) field;
            java.awt.Component editor = spinner.getEditor();
            if (editor instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) editor).setOpaque(true);
                editor.setBackground(Color.WHITE);
            }
            if (editor instanceof javax.swing.JSpinner.DefaultEditor) {
                javax.swing.JTextField text = ((javax.swing.JSpinner.DefaultEditor) editor)
                        .getTextField();
                text.setBackground(Color.WHITE);
                text.setForeground(TEXT);
                text.setCaretColor(TEXT);
                text.setBorder(new EmptyBorder(4, 8, 4, 8));
            }
        }
        if (field instanceof javax.swing.JComboBox<?>) {
            javax.swing.JComboBox<?> combo = (javax.swing.JComboBox<?>) field;
            combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(javax.swing.JList<? extends Object> list,
                                                              Object value, int index,
                                                              boolean selected, boolean focused) {
                    super.getListCellRendererComponent(list, value, index, selected, focused);
                    setBackground(selected ? new Color(0xD9E8FA) : Color.WHITE);
                    setForeground(TEXT);
                    return this;
                }
            });
        }
    }

    /** Preferred widths for the columns, in table order. */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static void styleTable(JTable table) {
        table.setFont(regular(13));
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(GRID);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setBackground(new Color(0xF7FAFF));
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(0xD9E8FA));
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(bold(12));
        header.setForeground(MUTED);
        header.setBackground(new Color(0xE4EEFB));
        header.setReorderingAllowed(false);
        header.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, GRID));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setFont(bold(12));
                setForeground(MUTED);
                setBackground(new Color(0xE4EEFB));
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        table.setDefaultRenderer(Object.class, stripedRenderer());
        table.setDefaultRenderer(Double.class, numberRenderer(true));
        table.setDefaultRenderer(Integer.class, numberRenderer(false));
    }

    private static DefaultTableCellRenderer stripedRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setForeground(TEXT);
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF5F9FF));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
    }

    private static DefaultTableCellRenderer numberRenderer(boolean decimal) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                Object shown = decimal && value instanceof Double
                        ? String.format("%.1f", (Double) value) : value;
                super.getTableCellRendererComponent(source, shown, selected, focused, row, column);
                setForeground(TEXT);
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF5F9FF));
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 14));
                return this;
            }
        };
    }
}
