package carrental.ui;

import carrental.model.Customer;
import carrental.service.RentalException;
import carrental.service.RentalService;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Customer records: search, register, edit and remove drivers. */
public class CustomersPanel extends Page {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel model =
            Ui.model("ID", "Name", "Phone", "Email", "Licence no.", "Rentals");
    private final JTable table = Ui.table(model);
    private final JTextField search = Ui.searchField("Search by name, phone or licence");

    public CustomersPanel() {
        setLayout(new BorderLayout(0, 16));
        search.setPreferredSize(new Dimension(300, 38));
        Ui.onChange(search, this::refresh);

        JPanel left = Ui.hbox(12, search);
        Ui.widths(table, 70, 180, 140, 250, 120, 80);

        JButton add = Ui.button("Add customer", Ui.PRIMARY);
        JButton edit = Ui.button("Edit", Ui.GHOST);
        JButton del = Ui.button("Delete", Ui.DANGER);
        add.addActionListener(e -> openDialog(null));
        edit.addActionListener(e -> {
            String id = selectedId();
            if (id != null) openDialog(RentalService.findCustomer(id));
        });
        del.addActionListener(e -> {
            String id = selectedId();
            if (id == null) return;
            if (Ui.confirm(this, "Delete customer", "Remove " + RentalService.customerName(id) + "?")) {
                try {
                    RentalService.deleteCustomer(id);
                    refresh();
                } catch (RentalException ex) {
                    Ui.message(this, "Can't delete", ex.getMessage());
                }
            }
        });

        JPanel right = Ui.hbox(10, edit, del, add);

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
            Ui.message(this, "Select a customer", "Choose a customer in the table first.");
            return null;
        }
        return (String) model.getValueAt(r, 0);
    }

    private void openDialog(Customer existing) {
        JTextField name = Ui.field(existing == null ? "" : existing.getName());
        JTextField phone = Ui.field(existing == null ? "" : existing.getPhone());
        JTextField email = Ui.field(existing == null ? "" : existing.getEmail());
        JTextField lic = Ui.field(existing == null ? "" : existing.getLicenseNo());
        JPanel body = Ui.form(new String[]{"Full name", "Phone", "Email", "Driving licence no."},
                new JComponent[]{name, phone, email, lic});
        body.setPreferredSize(new Dimension(380, 330));

        while (Ui.dialog(this, existing == null ? "Add customer" : "Edit customer", body, "Save", "Cancel")) {
            try {
                RentalService.saveCustomer(new Customer(existing == null ? null : existing.getId(),
                        name.getText(), phone.getText(), email.getText(), lic.getText()));
                refresh();
                return;
            } catch (RentalException ex) {
                Ui.message(this, "Check the form", ex.getMessage());
            }
        }
    }

    @Override
    public void refresh() {
        String q = search.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (Customer c : RentalService.customers()) {
            String hay = (c.getId() + " " + c.getName() + " " + c.getPhone() + " " + c.getLicenseNo()).toLowerCase();
            if (!q.isEmpty() && !hay.contains(q)) continue;
            model.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getEmail(), c.getLicenseNo(),
                    String.valueOf(RentalService.rentalCount(c.getId()))});
        }
    }
}
