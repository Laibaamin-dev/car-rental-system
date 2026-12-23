package carrental.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Main window: sidebar navigation on the left, one page at a time on the right. */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<String, Page>();
    private final Map<String, String> subtitles = new LinkedHashMap<String, String>();
    private final JLabel pageTitle = Ui.title("", 30);
    private final JLabel pageEyebrow = Ui.eyebrow("");

    public MainFrame(String username) {
        super("Obsidian Rentals");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 800);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);

        pages.put("Dashboard", new DashboardPanel());
        pages.put("Vehicles", new CarsPanel());
        pages.put("Customers", new CustomersPanel());
        pages.put("Bookings", new BookingsPanel());
        pages.put("Returns", new ReturnsPanel());
        pages.put("Reports", new ReportsPanel());
        subtitles.put("Dashboard", "Fleet overview");
        subtitles.put("Vehicles", "Fleet management");
        subtitles.put("Customers", "Driver records");
        subtitles.put("Bookings", "Reservations");
        subtitles.put("Returns", "Check-in desk");
        subtitles.put("Reports", "Performance");

        content.setBackground(Theme.BG);
        for (Map.Entry<String, Page> e : pages.entrySet()) {
            content.add(e.getValue(), e.getKey());
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(sidebar(username), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BG);
        right.add(header(), BorderLayout.NORTH);
        right.add(content, BorderLayout.CENTER);
        root.add(right, BorderLayout.CENTER);
        setContentPane(root);

        show("Dashboard");
    }

    private void show(String key) {
        pages.get(key).refresh();
        cards.show(content, key);
        pageTitle.setText(key.toUpperCase());
        pageEyebrow.setText(subtitles.get(key).toUpperCase());
    }

    private JPanel header() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(Theme.BG);
        h.setBorder(new EmptyBorder(26, 32, 16, 32));
        JPanel left = new JPanel(new GridLayout(0, 1, 0, 4));
        left.setOpaque(false);
        left.add(pageEyebrow);
        left.add(pageTitle);
        h.add(left, BorderLayout.WEST);
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"));
        JLabel d = Ui.muted(date);
        d.setVerticalAlignment(JLabel.BOTTOM);
        h.add(d, BorderLayout.EAST);
        return h;
    }

    private JPanel sidebar(String username) {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(236, 0));
        side.setBorder(new MatteBorder(0, 0, 0, 1, Theme.HAIRLINE));

        JPanel logo = new JPanel(new BorderLayout(12, 0));
        logo.setOpaque(false);
        logo.setBorder(new EmptyBorder(28, 26, 30, 20));
        logo.add(new LogoMark(), BorderLayout.WEST);
        JPanel words = new JPanel(new GridLayout(0, 1));
        words.setOpaque(false);
        words.add(Ui.label("OBSIDIAN", Theme.serif(Font.PLAIN, 19), Theme.TEXT));
        words.add(Ui.label("RENTALS", Theme.sans(Font.BOLD, 11), Theme.ACCENT_HOVER));
        logo.add(words, BorderLayout.CENTER);

        JPanel nav = new JPanel(new GridLayout(0, 1));
        nav.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        boolean first = true;
        for (final String key : pages.keySet()) {
            NavButton b = new NavButton(key);
            b.addActionListener(e -> show(key));
            group.add(b);
            nav.add(b);
            if (first) {
                b.setSelected(true);
                first = false;
            }
        }
        JPanel navWrap = new JPanel(new BorderLayout());
        navWrap.setOpaque(false);
        navWrap.add(nav, BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(logo, BorderLayout.NORTH);
        top.add(navWrap, BorderLayout.CENTER);
        side.add(top, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout(0, 12));
        foot.setOpaque(false);
        foot.setBorder(new EmptyBorder(16, 26, 26, 20));
        JPanel who = new JPanel(new GridLayout(0, 1));
        who.setOpaque(false);
        who.add(Ui.label(username, Theme.sans(Font.BOLD, 13), Theme.TEXT));
        who.add(Ui.label("Administrator", Theme.sans(Font.PLAIN, 12), Theme.MUTED));
        foot.add(who, BorderLayout.NORTH);
        javax.swing.JButton out = Ui.button("Sign out", Ui.GHOST);
        out.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        foot.add(out, BorderLayout.SOUTH);
        side.add(foot, BorderLayout.SOUTH);
        return side;
    }

    private static final class NavButton extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private boolean hover;

        NavButton(String text) {
            super(text.toUpperCase());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setFont(Theme.sans(Font.BOLD, 12));
            setBorder(new CompoundBorder(new EmptyBorder(0, 0, 0, 0), new EmptyBorder(15, 30, 15, 12)));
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
            if (isSelected()) {
                g2.setColor(Theme.ACCENT_DIM);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.ACCENT);
                g2.fillRect(0, 0, 3, getHeight());
            } else if (hover) {
                g2.setColor(Theme.alpha(Theme.ACCENT, 20));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            g2.dispose();
            setForeground(isSelected() || hover ? Theme.TEXT : Theme.MUTED);
            super.paintComponent(g);
        }
    }

    /** Two concentric rings with a violet sweep, a small nod to the reference brand mark. */
    private static final class LogoMark extends JComponent {
        private static final long serialVersionUID = 1L;

        LogoMark() { setPreferredSize(new Dimension(36, 36)); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(1.6f));
            g2.setColor(Theme.TEXT);
            g2.draw(new Ellipse2D.Double(2, 6, 32, 24));
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new Ellipse2D.Double(7, 10, 22, 16));
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.ACCENT);
            g2.draw(new Arc2D.Double(2, 6, 32, 24, 200, 110, Arc2D.OPEN));
            g2.dispose();
        }
    }
}
