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
 * Colours, fonts and small factory methods shared by every screen.
 *
 * <p>The palette follows a dark liquid-glass look: a deep blue base, translucent
 * panels that are a little lighter than the background, soft lavender and peach
 * accents, and light text. Keeping all of it here means changing the theme never
 * means hunting for colours in seven different panels.</p>
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(0x121526);
    public static final Color BACKGROUND_DARK = new Color(0x0E1120);
    public static final Color SURFACE = new Color(0x27, 0x2A, 0x3D, 224);
    public static final Color SURFACE_LIGHT = new Color(0x34, 0x37, 0x4D, 234);
    public static final Color BORDER = new Color(255, 255, 255, 26);
    public static final Color GRID = new Color(255, 255, 255, 18);

    public static final Color TEXT = new Color(0xF2F0F6);
    public static final Color MUTED = new Color(0xA9A7B8);
    public static final Color PRIMARY = new Color(0xDCC5C3);
    public static final Color PRIMARY_DARK = new Color(0xC4A6A4);
    public static final Color PRIMARY_FOREGROUND = new Color(0x1B1926);

    public static final Color SIDEBAR = new Color(0x191C2F);
    public static final Color SIDEBAR_SELECTED = new Color(0x373A50);
    public static final Color ACCENT = new Color(0xC7B0CF);
    public static final Color DANGER = new Color(0xD68B95);
    public static final Color SUCCESS = new Color(0x9BD3AE);
    public static final Color TRACK = new Color(0x3A3D52);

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
        pane.getViewport().setBackground(new Color(0x272A3D));
        pane.setBackground(new Color(0x272A3D));
        return pane;
    }

    /** Consistent look for text fields, spinners and combo boxes. */
    public static void styleInput(javax.swing.JComponent field) {
        field.setFont(regular(13));
        field.setBackground(new Color(0x30334A));
        field.setForeground(TEXT);
        field.setOpaque(true);
        field.setPreferredSize(new java.awt.Dimension(230, 32));
        if (field instanceof javax.swing.JTextField
                || field instanceof javax.swing.JComboBox<?>
                || field instanceof javax.swing.JSpinner) {
            field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(
                            new Color(255, 255, 255, 34)),
                    new EmptyBorder(4, 8, 4, 8)));
        }

        // Both look and feel implementations insist on painting these two
        // controls light, so override the editor and the popup renderer too.
        if (field instanceof javax.swing.JSpinner) {
            javax.swing.JSpinner spinner = (javax.swing.JSpinner) field;
            java.awt.Component editor = spinner.getEditor();
            if (editor instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) editor).setOpaque(true);
                editor.setBackground(new Color(0x30334A));
            }
            if (editor instanceof javax.swing.JSpinner.DefaultEditor) {
                javax.swing.JTextField text = ((javax.swing.JSpinner.DefaultEditor) editor)
                        .getTextField();
                text.setBackground(new Color(0x30334A));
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
                    setBackground(new Color(0x30334A));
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
        table.setBackground(new Color(0x272A3D));
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(0x454962));
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(bold(12));
        header.setForeground(MUTED);
        header.setBackground(new Color(0x30334A));
        header.setReorderingAllowed(false);
        header.setBorder(javax.swing.BorderFactory.createMatteBorder(
                0, 0, 1, 0, Theme.GRID));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setFont(bold(12));
                setForeground(MUTED);
                setBackground(new Color(0x30334A));
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setForeground(selected ? TEXT : TEXT);
                if (!selected) {
                    setBackground(row % 2 == 0 ? new Color(0x292C40) : new Color(0x272A3D));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cells);

        table.setDefaultRenderer(Double.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                Object shown = value instanceof Double
                        ? String.format("%.1f", (Double) value) : value;
                super.getTableCellRendererComponent(source, shown, selected, focused, row, column);
                setForeground(TEXT);
                if (!selected) {
                    setBackground(row % 2 == 0 ? new Color(0x292C40) : new Color(0x272A3D));
                }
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
                setForeground(TEXT);
                if (!selected) {
                    setBackground(row % 2 == 0 ? new Color(0x292C40) : new Color(0x272A3D));
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 14));
                return this;
            }
        });
    }
}
