package carrental.ui;

import carrental.service.RentalService;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Revenue figures from completed rentals, with a CSV export of every booking. */
public class ReportsPanel extends Page {
    private static final long serialVersionUID = 1L;

    private final Ui.StatTile revenue = new Ui.StatTile("Total revenue", true);
    private final Ui.StatTile completed = new Ui.StatTile("Completed rentals", false);
    private final Ui.StatTile average = new Ui.StatTile("Average rental", false);
    private final Ui.StatTile lateFees = new Ui.StatTile("Late fees collected", false);
    private final DefaultTableModel byCategory = Ui.model("Category", "Rentals", "Revenue");
    private final DefaultTableModel byVehicle = Ui.model("Vehicle", "Rentals", "Revenue");

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 18));

        Ui.Card strip = new Ui.Card(new GridLayout(1, 4));
        strip.setBorder(new EmptyBorder(18, 0, 18, 0));
        strip.add(revenue);
        strip.add(completed);
        strip.add(average);
        strip.add(lateFees);

        JButton export = Ui.button("Export bookings (CSV)", Ui.PRIMARY);
        export.addActionListener(e -> export());
        JPanel exportRow = new JPanel(new BorderLayout());
        exportRow.setOpaque(false);
        exportRow.add(export, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(exportRow, BorderLayout.NORTH);
        top.add(strip, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 18, 0));
        grid.setOpaque(false);
        grid.add(tableCard("Revenue by category", byCategory));
        grid.add(tableCard("Revenue by vehicle", byVehicle));
        add(grid, BorderLayout.CENTER);
    }

    private Ui.Card tableCard(String title, DefaultTableModel m) {
        Ui.Card c = new Ui.Card(new BorderLayout(0, 14));
        c.add(Ui.title(title, 18), BorderLayout.NORTH);
        c.add(Ui.scroll(Ui.table(m)), BorderLayout.CENTER);
        return c;
    }

    private void export() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("bookings-report.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            RentalService.exportCsv(fc.getSelectedFile());
            Ui.message(this, "Report saved", "Saved to " + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException ex) {
            Ui.message(this, "Couldn't save", ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        RentalService.Stats s = RentalService.stats();
        revenue.set(RentalService.money(s.revenue), "");
        completed.set(String.valueOf(s.completed), "RENTALS");
        average.set(RentalService.money(s.completed == 0 ? 0 : s.revenue / s.completed), "");
        lateFees.set(RentalService.money(s.lateFees), "");

        byCategory.setRowCount(0);
        for (RentalService.ReportRow r : RentalService.revenueByCategory()) {
            byCategory.addRow(new Object[]{r.label, String.valueOf(r.count), RentalService.money(r.revenue)});
        }
        byVehicle.setRowCount(0);
        for (RentalService.ReportRow r : RentalService.revenueByVehicle()) {
            byVehicle.addRow(new Object[]{r.label, String.valueOf(r.count), RentalService.money(r.revenue)});
        }
    }
}
