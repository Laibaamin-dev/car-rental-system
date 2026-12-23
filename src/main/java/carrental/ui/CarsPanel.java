package carrental.ui;

import carrental.model.Car;
import carrental.service.RentalException;
import carrental.service.RentalService;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Fleet management: search, add, edit, send to maintenance and remove vehicles. */
public class CarsPanel extends Page {
    private static final long serialVersionUID = 1L;
    private static final String ALL = "All categories";

    private final DefaultTableModel model =
            Ui.model("ID", "Vehicle", "Category", "Year", "Plate", "Seats", "Rate / day", "Status");
    private final JTable table = Ui.table(model);
    private final JTextField search = Ui.searchField("Search by model, plate or ID");
    private final JComboBox<String> category;

    public CarsPanel() {
        setLayout(new BorderLayout(0, 16));

        String[] cats = new String[RentalService.CATEGORIES.length + 1];
        cats[0] = ALL;
        System.arraycopy(RentalService.CATEGORIES, 0, cats, 1, RentalService.CATEGORIES.length);
        category = Ui.combo(cats);
        search.setPreferredSize(new Dimension(280, 38));
        category.setPreferredSize(new Dimension(180, 38));
        Ui.onChange(search, this::refresh);
        category.addActionListener(e -> refresh());

        JPanel left = Ui.hbox(12, search, category);
        Ui.widths(table, 60, 200, 110, 70, 110, 70, 110, 130);

        JButton add = Ui.button("Add vehicle", Ui.PRIMARY);
        JButton edit = Ui.button("Edit", Ui.GHOST);
        JButton maint = Ui.button("Maintenance", Ui.GHOST);
        JButton del = Ui.button("Delete", Ui.DANGER);
        add.addActionListener(e -> openDialog(null));
        edit.addActionListener(e -> {
            String id = selectedId();
            if (id != null) openDialog(RentalService.findCar(id));
        });
        maint.addActionListener(e -> {
            String id = selectedId();
            if (id == null) return;
            try {
                RentalService.toggleMaintenance(id);
                refresh();
            } catch (RentalException ex) {
                Ui.message(this, "Can't change status", ex.getMessage());
            }
        });
        del.addActionListener(e -> {
            String id = selectedId();
            if (id == null) return;
            if (Ui.confirm(this, "Delete vehicle", "Remove " + RentalService.carName(id) + " from the fleet?")) {
                try {
                    RentalService.deleteCar(id);
                    refresh();
                } catch (RentalException ex) {
                    Ui.message(this, "Can't delete", ex.getMessage());
                }
            }
        });

        JPanel right = Ui.hbox(10, edit, maint, del, add);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        add(bar, BorderLayout.NORTH);
        add(Ui.scroll(table), BorderLayout.CENTER);
    }

    private String selectedId() {
        int r = table.getSelectedRow();
        if (r < 0) {
            Ui.message(this, "Select a vehicle", "Choose a vehicle in the table first.");
            return null;
        }
        return (String) model.getValueAt(r, 0);
    }

    private void openDialog(Car existing) {
        JTextField brand = Ui.field(existing == null ? "" : existing.getBrand());
        JTextField mod = Ui.field(existing == null ? "" : existing.getModel());
        JComboBox<String> cat = Ui.combo(RentalService.CATEGORIES);
        if (existing != null) cat.setSelectedItem(existing.getCategory());
        JTextField year = Ui.field(existing == null ? "" : String.valueOf(existing.getYear()));
        JTextField plate = Ui.field(existing == null ? "" : existing.getPlate());
        JTextField seats = Ui.field(existing == null ? "" : String.valueOf(existing.getSeats()));
        JTextField rate = Ui.field(existing == null ? "" : String.valueOf(existing.getDailyRate()));

        JPanel body = Ui.form(
                new String[]{"Brand", "Model", "Category", "Model year", "Plate number", "Seats", "Daily rate"},
                new JComponent[]{brand, mod, cat, year, plate, seats, rate});
        body.setPreferredSize(new Dimension(380, 520));

        while (Ui.dialog(this, existing == null ? "Add vehicle" : "Edit vehicle", body, "Save", "Cancel")) {
            try {
                Car draft = new Car(existing == null ? null : existing.getId(), brand.getText(), mod.getText(),
                        (String) cat.getSelectedItem(), Integer.parseInt(year.getText().trim()),
                        plate.getText(), Integer.parseInt(seats.getText().trim()),
                        Double.parseDouble(rate.getText().trim()));
                RentalService.saveCar(draft);
                refresh();
                return;
            } catch (NumberFormatException ex) {
                Ui.message(this, "Check the form", "Year, seats and daily rate must be numbers.");
            } catch (RentalException ex) {
                Ui.message(this, "Check the form", ex.getMessage());
            }
        }
    }

    @Override
    public void refresh() {
        String q = search.getText().trim().toLowerCase();
        String cat = (String) category.getSelectedItem();
        model.setRowCount(0);
        for (Car c : RentalService.cars()) {
            if (!ALL.equals(cat) && !c.getCategory().equals(cat)) continue;
            String hay = (c.getId() + " " + c.getFullName() + " " + c.getPlate() + " " + c.getCategory()).toLowerCase();
            if (!q.isEmpty() && !hay.contains(q)) continue;
            model.addRow(new Object[]{c.getId(), c.getFullName(), c.getCategory(), String.valueOf(c.getYear()),
                    c.getPlate(), String.valueOf(c.getSeats()), RentalService.money(c.getDailyRate()),
                    c.getStatus().name()});
        }
    }
}
