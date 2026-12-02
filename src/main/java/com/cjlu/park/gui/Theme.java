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
 * Colours, fonts and small factory methods shared by every screen, so the whole
 * application looks like one product instead of seven separately designed forms.
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(0xF3F5F7);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xE1E6EB);
    public static final Color TEXT = new Color(0x1B2329);
    public static final Color MUTED = new Color(0x6B7A86);
    public static final Color PRIMARY = new Color(0x1F6F5C);
    public static final Color PRIMARY_DARK = new Color(0x175647);
    public static final Color SIDEBAR = new Color(0x14342B);
    public static final Color SIDEBAR_SELECTED = new Color(0x1E5748);
    public static final Color ACCENT = new Color(0x7BD3A8);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color TRACK = new Color(0xE8EDF0);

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

    public static JScrollPane scroll(Component view) {        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(new EmptyBorder(0, 0, 0, 0));
        pane.getViewport().setBackground(SURFACE);
        pane.setBackground(SURFACE);
        return pane;
    }

    /** Consistent look for text fields, spinners and combo boxes. */
    public static void styleInput(javax.swing.JComponent field) {
        field.setFont(regular(13));
        field.setBackground(SURFACE);
        field.setPreferredSize(new java.awt.Dimension(230, 32));
        if (field instanceof javax.swing.JTextField
                || field instanceof javax.swing.JComboBox<?>
                || field instanceof javax.swing.JSpinner) {
            field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(BORDER),
                    new EmptyBorder(4, 8, 4, 8)));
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
        table.setGridColor(new Color(0xF0F3F5));
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setSelectionBackground(new Color(0xE6F2EE));
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(bold(12));
        header.setForeground(MUTED);
        header.setBackground(SURFACE);
        header.setReorderingAllowed(false);
        header.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setFont(bold(12));
                setForeground(MUTED);
                setBackground(SURFACE);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer();
        cells.setBorder(new EmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, cells);

        // Numbers are right aligned and shown with one decimal, which keeps
        // waiting times readable in a narrow column.
        table.setDefaultRenderer(Double.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                Object shown = value instanceof Double
                        ? String.format("%.1f", (Double) value) : value;
                super.getTableCellRendererComponent(source, shown, selected, focused, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 14));
                return this;
            }
        });
        table.setDefaultRenderer(Integer.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 14));
                return this;
            }
        });
    }
}
