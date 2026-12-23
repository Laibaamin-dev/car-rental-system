package carrental.ui;

import carrental.model.Booking;
import carrental.service.RentalService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Landing page: hero banner, headline numbers, latest bookings and fleet status. */
public class DashboardPanel extends Page {
    private static final long serialVersionUID = 1L;

    private final Ui.StatTile fleet = new Ui.StatTile("Total fleet", true);
    private final Ui.StatTile available = new Ui.StatTile("Available now", false);
    private final Ui.StatTile active = new Ui.StatTile("Active rentals", false);
    private final Ui.StatTile overdue = new Ui.StatTile("Overdue returns", false);
    private final Ui.StatTile revenue = new Ui.StatTile("Revenue collected", false);
    private final DefaultTableModel model =
            Ui.model("Booking", "Customer", "Vehicle", "Return due", "Total", "Status");
    private final FleetBars bars = new FleetBars();

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(hero(), BorderLayout.NORTH);

        Ui.Card strip = new Ui.Card(new GridLayout(1, 5));
        strip.setBorder(new EmptyBorder(18, 0, 18, 0));
        strip.add(fleet);
        strip.add(available);
        strip.add(active);
        strip.add(overdue);
        strip.add(revenue);
        top.add(strip, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        Ui.Card recent = new Ui.Card(new BorderLayout(0, 14));
        recent.add(Ui.title("Recent bookings", 18), BorderLayout.NORTH);
        JTable table = Ui.table(model);
        Ui.widths(table, 80, 130, 150, 100, 90, 90);
        recent.add(Ui.scroll(table), BorderLayout.CENTER);

        Ui.Card status = new Ui.Card(new BorderLayout(0, 14));
        status.add(Ui.title("Fleet status", 18), BorderLayout.NORTH);
        status.add(bars, BorderLayout.CENTER);
        status.setPreferredSize(new Dimension(300, 10));

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.weightx = 1;
        gc.gridx = 0;
        row.add(recent, gc);
        gc.gridx = 1;
        gc.weightx = 0;
        gc.insets = new java.awt.Insets(0, 18, 0, 0);
        row.add(status, gc);
        add(row, BorderLayout.CENTER);
    }

    private Ui.Card hero() {
        Ui.Card hero = new Ui.Card(new BorderLayout());
        hero.setBorder(new EmptyBorder(0, 32, 0, 0));
        hero.setPreferredSize(new Dimension(10, 176));
        JPanel text = new JPanel(new GridLayout(0, 1, 0, 2));
        text.setOpaque(false);
        text.setBorder(new EmptyBorder(30, 0, 24, 20));
        text.setPreferredSize(new Dimension(380, 10));
        text.add(Ui.eyebrow("Beyond velocity"));
        text.add(Ui.label("ENGINEERED", Theme.serif(Font.PLAIN, 34), Theme.TEXT));
        text.add(Ui.label("TO PERFORM", Theme.serif(Font.PLAIN, 34), Theme.TEXT));
        text.add(Ui.muted("Every booking, return and rate in one command desk."));
        hero.add(text, BorderLayout.WEST);
        hero.add(new CarArt(), BorderLayout.CENTER);
        return hero;
    }

    @Override
    public void refresh() {
        RentalService.Stats s = RentalService.stats();
        fleet.set(String.valueOf(s.totalCars), "VEHICLES");
        available.set(String.valueOf(s.available), "READY");
        active.set(String.valueOf(s.active), "OUT");
        overdue.set(String.valueOf(s.overdue), "LATE");
        revenue.set(RentalService.money(s.revenue), "");
        bars.set(s.available, s.rented, s.maintenance);

        model.setRowCount(0);
        List<Booking> all = RentalService.bookings();
        for (int i = 0; i < Math.min(6, all.size()); i++) {
            Booking b = all.get(i);
            model.addRow(new Object[]{b.getId(), RentalService.customerName(b.getCustomerId()),
                    RentalService.carName(b.getCarId()), b.getEndDate().toString(),
                    RentalService.money(b.getTotal()), RentalService.displayStatus(b)});
        }
    }

    /** Three horizontal bars showing how the fleet is split between ready, rented and in the workshop. */
    private static final class FleetBars extends JComponent {
        private static final long serialVersionUID = 1L;
        private int avail, rented, maint;

        void set(int a, int r, int m) {
            avail = a;
            rented = r;
            maint = m;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int total = Math.max(1, avail + rented + maint);
            String[] names = {"Available", "Rented", "In maintenance"};
            int[] values = {avail, rented, maint};
            Color[] colors = {Theme.OK, Theme.ACCENT, Theme.WARN};
            int w = getWidth();
            for (int i = 0; i < 3; i++) {
                int y = 8 + i * 58;
                g2.setFont(Theme.sans(Font.PLAIN, 13));
                g2.setColor(Theme.TEXT);
                g2.drawString(names[i], 0, y + 12);
                g2.setFont(Theme.sans(Font.BOLD, 13));
                String n = String.valueOf(values[i]);
                g2.drawString(n, w - g2.getFontMetrics().stringWidth(n), y + 12);
                g2.setColor(Theme.HAIRLINE);
                g2.fillRoundRect(0, y + 22, w, 8, 8, 8);
                g2.setColor(colors[i]);
                g2.fillRoundRect(0, y + 22, Math.max(values[i] == 0 ? 0 : 8, w * values[i] / total), 8, 8, 8);
            }
            int util = Math.round(100f * rented / total);
            g2.setFont(Theme.serif(Font.PLAIN, 26));
            g2.setColor(Theme.TEXT);
            g2.drawString(util + "%", 0, 8 + 3 * 58 + 22);
            g2.setFont(Theme.sans(Font.BOLD, 11));
            g2.setColor(Theme.MUTED);
            g2.drawString("FLEET UTILISATION", 0, 8 + 3 * 58 + 40);
            g2.dispose();
        }
    }
}
