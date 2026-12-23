package carrental.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.BorderLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/** Factory for the themed Swing components used throughout the application. */
public final class Ui {
    private Ui() { }

    public static final int PRIMARY = 0;
    public static final int GHOST = 1;
    public static final int DANGER = 2;

    // ----------------------------------------------------------------- labels

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel eyebrow(String text) {
        return label(text.toUpperCase(), Theme.sans(Font.BOLD, 11), Theme.ACCENT_HOVER);
    }

    public static JLabel title(String text, float size) {
        return label(text.toUpperCase(), Theme.serif(Font.PLAIN, size), Theme.TEXT);
    }

    public static JLabel muted(String text) {
        return label(text, Theme.sans(Font.PLAIN, 13), Theme.MUTED);
    }

    public static JLabel caption(String text) {
        return label(text.toUpperCase(), Theme.sans(Font.BOLD, 11), Theme.MUTED);
    }

    // ---------------------------------------------------------------- buttons

    public static JButton button(String text, int style) {
        return new StyledButton(text.toUpperCase(), style);
    }

    private static final class StyledButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final int style;
        private boolean hover;

        StyledButton(String text, int style) {
            super(text);
            this.style = style;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(Theme.sans(Font.BOLD, 12));
            setForeground(style == PRIMARY ? Color.WHITE : (style == DANGER ? Theme.DANGER : Theme.TEXT));
            setBorder(new EmptyBorder(10, 22, 10, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }

                @Override
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = style == DANGER ? Theme.DANGER : Theme.ACCENT;
            int w = getWidth();
            int h = getHeight();
            if (style == PRIMARY) {
                g2.setColor(hover ? Theme.ACCENT_HOVER : Theme.ACCENT);
                g2.fillRoundRect(0, 0, w, h, 8, 8);
            } else {
                if (hover) {
                    g2.setColor(Theme.alpha(base, 40));
                    g2.fillRoundRect(0, 0, w, h, 8, 8);
                }
                g2.setColor(hover ? base : (style == DANGER ? Theme.alpha(base, 130) : Theme.BORDER));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ----------------------------------------------------------------- inputs

    private static CompoundBorder fieldBorder(boolean focused) {
        return new CompoundBorder(new LineBorder(focused ? Theme.ACCENT : Theme.BORDER, 1),
                new EmptyBorder(8, 10, 8, 10));
    }

    public static <T extends JTextField> T style(final T f) {
        f.setBackground(Theme.PANEL_ALT);
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.ACCENT_HOVER);
        f.setSelectionColor(Theme.ACCENT);
        f.setSelectedTextColor(Color.WHITE);
        f.setFont(Theme.sans(Font.PLAIN, 13));
        f.setBorder(fieldBorder(false));
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { f.setBorder(fieldBorder(true)); }

            @Override
            public void focusLost(FocusEvent e) { f.setBorder(fieldBorder(false)); }
        });
        return f;
    }

    public static JTextField field(String text) {
        return style(new JTextField(text));
    }

    public static JPasswordField password() {
        return style(new JPasswordField());
    }

    public static JTextField searchField(final String hint) {
        JTextField f = new JTextField() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Theme.MUTED);
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                    g2.drawString(hint, in.left, y);
                    g2.dispose();
                }
            }
        };
        return style(f);
    }

    public static void onChange(JTextComponent c, final Runnable r) {
        c.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { r.run(); }

            @Override
            public void removeUpdate(DocumentEvent e) { r.run(); }

            @Override
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> box = new JComboBox<T>(items);
        styleCombo(box);
        return box;
    }

    public static void styleCombo(JComboBox<?> box) {
        box.setUI(new DarkComboUI());
        box.setBackground(Theme.PANEL_ALT);
        box.setForeground(Theme.TEXT);
        box.setFont(Theme.sans(Font.PLAIN, 13));
        box.setBorder(new LineBorder(Theme.BORDER, 1));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setBorder(new EmptyBorder(8, 10, 8, 10));
                setBackground(selected ? Theme.ACCENT_DIM : Theme.PANEL_ALT);
                setForeground(Theme.TEXT);
                return this;
            }
        });
    }

    private static final class DarkComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.PANEL_ALT);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(Theme.MUTED);
                    g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(30, 30));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Theme.PANEL_ALT);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup p = new BasicComboPopup(comboBox) {
                private static final long serialVersionUID = 1L;

                @Override
                protected JScrollPane createScroller() {
                    JScrollPane sp = super.createScroller();
                    sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
                    sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
                    sp.getViewport().setBackground(Theme.PANEL_ALT);
                    return sp;
                }
            };
            p.setBorder(new LineBorder(Theme.BORDER, 1));
            p.getList().setBackground(Theme.PANEL_ALT);
            return p;
        }
    }

    // -------------------------------------------------------- scroll and table

    private static final class SlimScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = Theme.BORDER;
            trackColor = Theme.PANEL;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) { return zero(); }

        @Override
        protected JButton createIncreaseButton(int orientation) { return zero(); }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(Theme.PANEL);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? Theme.ACCENT : new Color(0x3A3150));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            g2.dispose();
        }
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(Theme.BORDER, 1));
        sp.getViewport().setBackground(Theme.PANEL);
        sp.setBackground(Theme.PANEL);
        JScrollBar v = sp.getVerticalScrollBar();
        v.setUI(new SlimScrollBarUI());
        v.setPreferredSize(new Dimension(10, 0));
        v.setUnitIncrement(16);
        JScrollBar h = sp.getHorizontalScrollBar();
        h.setUI(new SlimScrollBarUI());
        h.setPreferredSize(new Dimension(0, 10));
        return sp;
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setBackground(Theme.PANEL);
        t.setForeground(Theme.TEXT);
        t.setFont(Theme.sans(Font.PLAIN, 13));
        t.setRowHeight(40);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(Theme.ACCENT_DIM);
        t.setSelectionForeground(Theme.TEXT);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new HeaderRenderer());
        t.setDefaultRenderer(Object.class, new CellRenderer());
        return t;
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), false, false, r, c);
            setBackground(new Color(0x0C0C12));
            setForeground(Theme.MUTED);
            setFont(Theme.sans(Font.BOLD, 11));
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    private static boolean isStatus(String s) {
        return s.equals("AVAILABLE") || s.equals("RETURNED") || s.equals("RENTED") || s.equals("ACTIVE")
                || s.equals("MAINTENANCE") || s.equals("OVERDUE") || s.equals("CANCELLED");
    }

    private static Color statusColor(String s) {
        switch (s) {
            case "AVAILABLE":
            case "RETURNED":
                return Theme.OK;
            case "RENTED":
            case "ACTIVE":
                return Theme.ACCENT_HOVER;
            case "MAINTENANCE":
                return Theme.WARN;
            case "OVERDUE":
                return Theme.DANGER;
            case "CANCELLED":
                return Theme.MUTED;
            default:
                return Theme.TEXT;
        }
    }

    private static final class CellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            String s = v == null ? "" : v.toString();
            setBackground(sel ? Theme.ACCENT_DIM : Theme.PANEL);
            setForeground(statusColor(s));
            setFont(isStatus(s) ? Theme.sans(Font.BOLD, 11) : Theme.sans(Font.PLAIN, 13));
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Theme.HAIRLINE), new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    // ------------------------------------------------------------ cards, tiles

    /** Rounded dark panel with a violet-tinted hairline border. */
    public static class Card extends JPanel {
        private static final long serialVersionUID = 1L;

        public Card(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(new EmptyBorder(18, 20, 18, 20));
        }

        public Card() {
            this(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.PANEL);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
        }

        @Override
        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
            super.paintChildren(g2);
            g2.dispose();
        }
    }

    /** A large serif number with a small unit and a caption, like the spec strip of a showroom page. */
    public static class StatTile extends JPanel {
        private static final long serialVersionUID = 1L;
        private final JLabel value = label("0", Theme.serif(Font.PLAIN, 30), Theme.TEXT);
        private final JLabel unit = label("", Theme.sans(Font.PLAIN, 12), Theme.MUTED);

        public StatTile(String caption, boolean first) {
            super(new BorderLayout(0, 6));
            setOpaque(false);
            setBorder(new CompoundBorder(
                    first ? new EmptyBorder(0, 0, 0, 0) : new MatteBorder(0, 1, 0, 0, Theme.BORDER),
                    new EmptyBorder(4, 24, 4, 12)));
            unit.setBorder(new EmptyBorder(0, 8, 0, 0));
            FlowLayout fl = new FlowLayout(FlowLayout.LEFT, 0, 0);
            fl.setAlignOnBaseline(true);
            JPanel row = new JPanel(fl);
            row.setOpaque(false);
            row.add(value);
            row.add(unit);
            add(row, BorderLayout.NORTH);
            add(caption(caption), BorderLayout.SOUTH);
        }

        public void set(String v, String u) {
            value.setText(v);
            unit.setText(u);
        }
    }

    /** Horizontal row with a fixed gap between components and none at the ends. */
    public static JPanel hbox(int gap, Component... parts) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.X_AXIS));
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) p.add(javax.swing.Box.createHorizontalStrut(gap));
            p.add(parts[i]);
        }
        return p;
    }

    /** Sets relative column widths so short columns stay narrow and names get room. */
    public static void widths(JTable t, int... w) {
        for (int i = 0; i < w.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
    }

    // ------------------------------------------------------------ forms, dialogs

    public static JPanel form(String[] labels, JComponent[] inputs) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        int y = 0;
        for (int i = 0; i < labels.length; i++) {
            gc.gridy = y++;
            gc.insets = new Insets(i == 0 ? 0 : 14, 0, 6, 0);
            p.add(caption(labels[i]), gc);
            gc.gridy = y++;
            gc.insets = new Insets(0, 0, 0, 0);
            p.add(inputs[i], gc);
        }
        return p;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    private static JComponent wrapped(String text) {
        JLabel l = new JLabel("<html><div style='width:320px'>" + escape(text) + "</div></html>");
        l.setFont(Theme.sans(Font.PLAIN, 13));
        l.setForeground(Theme.TEXT);
        return l;
    }

    public static void message(Component parent, String title, String text) {
        dialog(parent, title, wrapped(text), "OK", null);
    }

    public static boolean confirm(Component parent, String title, String text) {
        return dialog(parent, title, wrapped(text), "Confirm", "Cancel");
    }

    /** Shows a dark modal dialog. Returns true when the primary button was pressed. */
    public static boolean dialog(Component parent, String title, JComponent body, String okText, String cancelText) {
        Window owner = parent instanceof Window ? (Window) parent
                : (parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        final JDialog d = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        final boolean[] ok = {false};
        d.setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.PANEL);
        root.setBorder(new CompoundBorder(new LineBorder(Theme.ACCENT, 1), new EmptyBorder(24, 28, 22, 28)));
        root.add(label(title.toUpperCase(), Theme.serif(Font.PLAIN, 20), Theme.TEXT), BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        if (cancelText != null) {
            JButton cancel = button(cancelText, GHOST);
            cancel.addActionListener(e -> d.dispose());
            buttons.add(cancel);
        }
        JButton okBtn = button(okText, PRIMARY);
        okBtn.addActionListener(e -> {
            ok[0] = true;
            d.dispose();
        });
        buttons.add(okBtn);
        root.add(buttons, BorderLayout.SOUTH);

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        root.getActionMap().put("close", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) { d.dispose(); }
        });

        d.setContentPane(root);
        d.getRootPane().setDefaultButton(okBtn);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        return ok[0];
    }
}
