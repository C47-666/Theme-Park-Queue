package com.cjlu.park.gui;

import com.cjlu.park.gui.components.Transition;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import javax.swing.event.MouseInputAdapter;
import java.awt.geom.RoundRectangle2D;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * One palette for the whole application: deep navy glass, cyan and violet
 * light, bright text. Everything is defined here so the seven screens stay
 * consistent, including the hover and focus behaviour shared by tables and
 * form controls.
 */
public final class Theme {

    public static final Color BACKGROUND = new Color(0x0C, 0x11, 0x24);
    public static final Color BACKGROUND_DARK = new Color(0x0A, 0x0E, 0x1C);
    public static final Color SURFACE = new Color(0x1A, 0x23, 0x40, 214);
    public static final Color SURFACE_SOLID = new Color(0x16, 0x1E, 0x38);
    public static final Color SURFACE_LIGHT = new Color(0x20, 0x2B, 0x4A, 230);
    public static final Color BORDER = new Color(0x2E, 0x3D, 0x63, 210);
    public static final Color GRID = new Color(0x2A, 0x3A, 0x5E, 130);

    public static final Color TEXT = new Color(0xEA, 0xF0, 0xFF);
    public static final Color MUTED = new Color(0x8F, 0xA3, 0xC8);
    public static final Color PRIMARY = new Color(0x4A, 0x9E, 0xFF);
    public static final Color PRIMARY_DARK = new Color(0x2B, 0x6E, 0xBD);
    public static final Color PRIMARY_FOREGROUND = Color.WHITE;
    public static final Color CYAN = new Color(0x3D, 0xE0, 0xF0);
    public static final Color VIOLET = new Color(0xA7, 0x6B, 0xFF);

    public static final Color SIDEBAR = new Color(0x16, 0x1A, 0x2E, 238);
    public static final Color SIDEBAR_SELECTED = new Color(0x24, 0x33, 0x52, 240);
    public static final Color ACCENT = new Color(0x7C, 0x6B, 0xE8);
    public static final Color DANGER = new Color(0xFF, 0x6B, 0x8A);
    public static final Color SUCCESS = new Color(0x34, 0xD3, 0x99);
    public static final Color TRACK = new Color(0x2C, 0x3A, 0x5E);

    private static final String FAMILY = "Helvetica Neue";
    private static final String HOVER_ROW = "theme.hoverRow";

    private Theme() {
    }

    public static Font regular(int size) {
        return new Font(FAMILY, Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font(FAMILY, Font.BOLD, size);
    }

    public static JLabel heading(String text) {
        return new com.cjlu.park.gui.components.GradientLabel(text, CYAN, VIOLET);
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
        pane.getViewport().setBackground(new Color(0x16, 0x1E, 0x38));
        pane.setBackground(new Color(0x16, 0x1E, 0x38));
        return pane;
    }

    /** Consistent look for text fields, spinners and combo boxes. */
    public static void styleInput(JComponent field) {
        field.setFont(regular(13));
        field.setBackground(new Color(0x16, 0x1E, 0x38));
        field.setForeground(TEXT);
        field.setOpaque(true);
        field.setPreferredSize(new java.awt.Dimension(230, 32));

        boolean editable = field instanceof javax.swing.JTextField
                || field instanceof javax.swing.JComboBox<?>
                || field instanceof javax.swing.JSpinner;
        if (editable) {
            field.setBorder(focusBorder(field));
        }

        if (field instanceof javax.swing.JSpinner) {
            javax.swing.JSpinner spinner = (javax.swing.JSpinner) field;
            java.awt.Component editor = spinner.getEditor();
            if (editor instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) editor).setOpaque(true);
                editor.setBackground(new Color(0x16, 0x1E, 0x38));
            }
            if (editor instanceof javax.swing.JSpinner.DefaultEditor) {
                javax.swing.JTextField text = ((javax.swing.JSpinner.DefaultEditor) editor)
                        .getTextField();
                text.setBackground(new Color(0x16, 0x1E, 0x38));
                text.setForeground(TEXT);
                text.setCaretColor(TEXT);
                text.setBorder(new EmptyBorder(4, 8, 4, 8));
            }
        }
        if (field instanceof javax.swing.JComboBox<?>) {
            javax.swing.JComboBox<?> combo = (javax.swing.JComboBox<?>) field;
            // Metal paints the arrow button light regardless of the palette;
            // the basic UI draws it from the component background instead.
            combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI());
            combo.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(javax.swing.JList<? extends Object> list,
                                                              Object value, int index,
                                                              boolean selected, boolean focused) {
                    super.getListCellRendererComponent(list, value, index, selected, focused);
                    setBackground(selected ? new Color(0x2B, 0x3B, 0x60) : new Color(0x16, 0x1E, 0x38));
                    setForeground(TEXT);
                    return this;
                }
            });
        }
    }

    private static Border focusBorder(JComponent field) {
        Transition focus = new Transition(field, value -> field.repaint());
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                focus.to(1f);
            }

            @Override
            public void focusLost(FocusEvent event) {
                focus.to(0f);
            }
        });
        return new Border() {
            @Override
            public Insets getBorderInsets(Component component) {
                return new Insets(5, 9, 5, 9);
            }

            @Override
            public boolean isBorderOpaque() {
                return false;
            }

            @Override
            public void paintBorder(Component component, Graphics g,
                                    int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x35, 0x47, 0x70));
                g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, 8, 8));

                float f = focus.value();
                if (f > 0f) {
                    g2.setColor(new Color(0x4A, 0x9E, 0xFF, (int) (55 * f)));
                    g2.setStroke(new BasicStroke(4f));
                    g2.draw(new RoundRectangle2D.Float(x - 1, y - 1, width + 1, height + 1, 9, 9));
                    g2.setColor(new Color(0x3D, 0xE0, 0xF0, (int) (200 * f)));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(new RoundRectangle2D.Float(x - 1, y - 1, width + 1, height + 1, 9, 9));
                }
                g2.dispose();
            }
        };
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
        table.setBackground(new Color(0x16, 0x1E, 0x38));
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(0x24, 0x3B, 0x63));
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        installRowHover(table);

        JTableHeader header = table.getTableHeader();
        header.setFont(bold(12));
        header.setForeground(MUTED);
        header.setBackground(new Color(0x1C, 0x27, 0x46));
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
                setBackground(new Color(0x1C, 0x27, 0x46));
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return this;
            }
        });

        table.setDefaultRenderer(Object.class, stripedRenderer());
        table.setDefaultRenderer(Double.class, numberRenderer(true));
        table.setDefaultRenderer(Integer.class, numberRenderer(false));
    }

    private static void installRowHover(JTable table) {
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.addMouseMotionListener(new MouseInputAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                setHoverRow(table, table.rowAtPoint(event.getPoint()));
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                setHoverRow(table, table.rowAtPoint(event.getPoint()));
            }
        });
        table.addMouseListener(new MouseInputAdapter() {
            @Override
            public void mouseExited(MouseEvent event) {
                setHoverRow(table, -1);
            }
        });
    }

    private static void setHoverRow(JTable table, int row) {
        Object current = table.getClientProperty(HOVER_ROW);
        if (current == null || !current.equals(row)) {
            table.putClientProperty(HOVER_ROW, row);
            table.repaint();
        }
    }

    public static Color rowBackground(JTable table, int row, boolean selected) {
        if (selected) {
            return new Color(0x24, 0x3B, 0x63);
        }
        Object hovered = table.getClientProperty(HOVER_ROW);
        if (hovered instanceof Integer && hovered.equals(row)) {
            return new Color(0x1F, 0x30, 0x54);
        }
        return row % 2 == 0 ? new Color(0x16, 0x1E, 0x38) : new Color(0x19, 0x23, 0x40);
    }

    private static DefaultTableCellRenderer stripedRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused,
                                                           int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setForeground(TEXT);
                setBackground(rowBackground(source, row, selected));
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
                setBackground(rowBackground(source, row, selected));
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 10, 0, 14));
                return this;
            }
        };
    }
}
