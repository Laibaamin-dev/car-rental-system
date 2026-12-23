package carrental.ui;

import carrental.model.Booking;
import carrental.model.Car;
import carrental.model.Customer;
import carrental.service.RentalException;
import carrental.service.RentalService;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Create new bookings on the left, browse and cancel existing ones on the right. */
public class BookingsPanel extends Page {
    private static final long serialVersionUID = 1L;
    private static final String[] FILTERS = {"All bookings", "Active", "Overdue", "Returned", "Cancelled"};

    private final JComboBox<Customer> customerBox = Ui.combo(new Customer[0]);
    private final JComboBox<Car> carBox = Ui.combo(new Car[0]);
    private final JTextField start = Ui.field(LocalDate.now().toString());
    private final JTextField end = Ui.field(LocalDate.now().plusDays(3).toString());
    private final JLabel estimate = Ui.label(" ", Theme.serif(Font.PLAIN, 22), Theme.TEXT);
    private final JLabel estimateNote = Ui.muted(" ");

    private final DefaultTableModel model =
            Ui.model("Booking", "Customer", "Vehicle", "Pick-up", "Due", "Total", "Status");
    private final JTable table = Ui.table(model);
    private final JComboBox<String> filter = Ui.combo(FILTERS);

    public BookingsPanel() {
        setLayout(new BorderLayout(18, 0));
        add(formCard(), BorderLayout.WEST);
        add(listSide(), BorderLayout.CENTER);

        Ui.onChange(start, this::updateEstimate);
        Ui.onChange(end, this::updateEstimate);
        carBox.addActionListener(e -> updateEstimate());
        filter.addActionListener(e -> fillTable());
    }

    private Ui.Card formCard() {
        Ui.Card card = new Ui.Card(new BorderLayout(0, 18));
        card.setPreferredSize(new Dimension(330, 10));
        card.add(Ui.title("New booking", 20), BorderLayout.NORTH);

        JPanel form = Ui.form(new String[]{"Customer", "Vehicle", "Pick-up date (yyyy-MM-dd)", "Return date (yyyy-MM-dd)"},
                new JComponent[]{customerBox, carBox, start, end});
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(form, BorderLayout.NORTH);
        card.add(wrap, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 12));
        south.setOpaque(false);
        JPanel est = new JPanel(new BorderLayout(0, 2));
        est.setOpaque(false);
        est.add(Ui.caption("Estimated total"), BorderLayout.NORTH);
        est.add(estimate, BorderLayout.CENTER);
        est.add(estimateNote, BorderLayout.SOUTH);
        south.add(est, BorderLayout.NORTH);
        JButton confirm = Ui.button("Confirm booking", Ui.PRIMARY);
        confirm.addActionListener(e -> createBooking());
        south.add(confirm, BorderLayout.SOUTH);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private JPanel listSide() {
        JPanel side = new JPanel(new BorderLayout(0, 16));
        side.setOpaque(false);

        filter.setPreferredSize(new Dimension(200, 38));
        JPanel left = Ui.hbox(0, filter);
        Ui.widths(table, 80, 120, 140, 80, 80, 90, 105);

        JButton cancel = Ui.button("Cancel booking", Ui.DANGER);
        cancel.addActionListener(e -> cancelSelected());
        JPanel right = Ui.hbox(0, cancel);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        side.add(bar, BorderLayout.NORTH);
        side.add(Ui.scroll(table), BorderLayout.CENTER);
        return side;
    }

    private void updateEstimate() {
        Car car = (Car) carBox.getSelectedItem();
        if (car == null) {
            estimate.setText(RentalService.money(0));
            estimateNote.setText("No vehicle is available right now.");
            return;
        }
        try {
            LocalDate s = RentalService.parseDate(start.getText());
            LocalDate e = RentalService.parseDate(end.getText());
            long days = Math.max(1, ChronoUnit.DAYS.between(s, e));
            estimate.setText(RentalService.money(days * car.getDailyRate()));
            estimateNote.setText(days + " day(s) at " + RentalService.money(car.getDailyRate()) + " per day");
        } catch (RentalException ex) {
            estimate.setText(RentalService.money(0));
            estimateNote.setText("Enter dates as yyyy-MM-dd.");
        }
    }

    private void createBooking() {
        Customer cu = (Customer) customerBox.getSelectedItem();
        Car car = (Car) carBox.getSelectedItem();
        if (cu == null || car == null) {
            Ui.message(this, "Missing details", "Choose a customer and an available vehicle.");
            return;
        }
        try {
            Booking b = RentalService.createBooking(cu.getId(), car.getId(),
                    RentalService.parseDate(start.getText()), RentalService.parseDate(end.getText()));
            Ui.message(this, "Booking confirmed", b.getId() + " for " + cu.getName() + "\n"
                    + car.getFullName() + ", " + b.getDays() + " day(s)\nTotal: "
                    + RentalService.money(b.getBaseCost()));
            refresh();
        } catch (RentalException ex) {
            Ui.message(this, "Can't book", ex.getMessage());
        }
    }

    private void cancelSelected() {
        int r = table.getSelectedRow();
        if (r < 0) {
            Ui.message(this, "Select a booking", "Choose a booking in the table first.");
            return;
        }
        String id = (String) model.getValueAt(r, 0);
        if (Ui.confirm(this, "Cancel booking", "Cancel booking " + id + " and free the vehicle?")) {
            try {
                RentalService.cancelBooking(id);
                refresh();
            } catch (RentalException ex) {
                Ui.message(this, "Can't cancel", ex.getMessage());
            }
        }
    }

    private static String shortDate(LocalDate d) {
        return d.format(java.time.format.DateTimeFormatter.ofPattern("d MMM"));
    }

    private void fillTable() {
        String f = (String) filter.getSelectedItem();
        model.setRowCount(0);
        for (Booking b : RentalService.bookings()) {
            String status = RentalService.displayStatus(b);
            boolean show = "All bookings".equals(f) || status.equalsIgnoreCase(f);
            if (!show) continue;
            model.addRow(new Object[]{b.getId(), RentalService.customerName(b.getCustomerId()),
                    RentalService.carName(b.getCarId()), shortDate(b.getStartDate()), shortDate(b.getEndDate()),
                    RentalService.money(b.getTotal()), status});
        }
    }

    @Override
    public void refresh() {
        List<Customer> customers = RentalService.customers();
        customerBox.setModel(new DefaultComboBoxModel<Customer>(customers.toArray(new Customer[0])));
        List<Car> cars = RentalService.availableCars();
        carBox.setModel(new DefaultComboBoxModel<Car>(cars.toArray(new Car[0])));
        fillTable();
        updateEstimate();
    }
}
