package carrental.ui;

import carrental.model.Booking;
import carrental.service.RentalException;
import carrental.service.RentalService;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Check-in desk: pick an active rental, set the return date and see the late fee before confirming. */
public class ReturnsPanel extends Page {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel model =
            Ui.model("Booking", "Customer", "Vehicle", "Pick-up", "Return due", "Status");
    private final JTable table = Ui.table(model);
    private final JTextField returnDate = Ui.field(LocalDate.now().toString());
    private final Ui.StatTile rental = new Ui.StatTile("Rental charge", true);
    private final Ui.StatTile late = new Ui.StatTile("Late fee", false);
    private final Ui.StatTile total = new Ui.StatTile("Total due", false);

    public ReturnsPanel() {
        setLayout(new BorderLayout(0, 18));
        add(Ui.scroll(table), BorderLayout.CENTER);

        Ui.Card desk = new Ui.Card(new BorderLayout(24, 0));
        desk.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel dateBox = new JPanel(new BorderLayout(0, 6));
        dateBox.setOpaque(false);
        dateBox.add(Ui.caption("Return date (yyyy-MM-dd)"), BorderLayout.NORTH);
        dateBox.add(returnDate, BorderLayout.CENTER);
        dateBox.setPreferredSize(new Dimension(220, 60));
        JPanel dateWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        dateWrap.setOpaque(false);
        dateWrap.add(dateBox);
        desk.add(dateWrap, BorderLayout.WEST);

        JPanel tiles = new JPanel(new GridLayout(1, 3));
        tiles.setOpaque(false);
        tiles.add(rental);
        tiles.add(late);
        tiles.add(total);
        desk.add(tiles, BorderLayout.CENTER);

        JButton go = Ui.button("Process return", Ui.PRIMARY);
        go.addActionListener(e -> process());
        JPanel goWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        goWrap.setOpaque(false);
        goWrap.add(go);
        desk.add(goWrap, BorderLayout.EAST);
        add(desk, BorderLayout.SOUTH);

        Ui.onChange(returnDate, this::updateSummary);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSummary();
        });
    }

    private Booking selected() {
        int r = table.getSelectedRow();
        return r < 0 ? null : RentalService.findBooking((String) model.getValueAt(r, 0));
    }

    private void updateSummary() {
        Booking b = selected();
        if (b == null) {
            rental.set("-", "");
            late.set("-", "");
            total.set("-", "");
            return;
        }
        try {
            LocalDate d = RentalService.parseDate(returnDate.getText());
            long days = RentalService.lateDays(b, d);
            double fee = RentalService.lateFee(b, d);
            rental.set(RentalService.money(b.getBaseCost()), b.getDays() + " DAYS");
            late.set(RentalService.money(fee), days + " DAYS LATE");
            total.set(RentalService.money(b.getBaseCost() + fee), "");
        } catch (RentalException ex) {
            late.set("-", "CHECK DATE");
            total.set("-", "");
        }
    }

    private void process() {
        Booking b = selected();
        if (b == null) {
            Ui.message(this, "Select a rental", "Choose an active rental in the table first.");
            return;
        }
        try {
            Booking done = RentalService.returnCar(b.getId(), RentalService.parseDate(returnDate.getText()));
            Ui.message(this, "Return complete", done.getId() + " is back in the fleet.\n\nRental: "
                    + RentalService.money(done.getBaseCost()) + "\nLate fee: " + RentalService.money(done.getLateFee())
                    + "\nTotal collected: " + RentalService.money(done.getTotal()));
            refresh();
        } catch (RentalException ex) {
            Ui.message(this, "Can't process return", ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Booking b : RentalService.activeBookings()) {
            model.addRow(new Object[]{b.getId(), RentalService.customerName(b.getCustomerId()),
                    RentalService.carName(b.getCarId()), b.getStartDate().toString(), b.getEndDate().toString(),
                    RentalService.displayStatus(b)});
        }
        returnDate.setText(LocalDate.now().toString());
        if (model.getRowCount() > 0) table.setRowSelectionInterval(0, 0);
        updateSummary();
    }
}
