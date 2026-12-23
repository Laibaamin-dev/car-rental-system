package carrental.ui;

import carrental.service.RentalService;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Sign-in screen: brand statement on the left, credentials on the right. */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JTextField user = Ui.field("");
    private final JPasswordField pass = Ui.password();
    private final JLabel error = Ui.label(" ", Theme.sans(Font.PLAIN, 12), Theme.DANGER);

    public LoginFrame() {
        super("Obsidian Rentals - Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(brandSide());
        root.add(formSide());
        setContentPane(root);
    }

    private JPanel brandSide() {
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(Theme.BG);

        JPanel text = new JPanel(new GridLayout(0, 1, 0, 2));
        text.setOpaque(false);
        text.setBorder(new EmptyBorder(56, 56, 0, 40));
        text.add(Ui.eyebrow("Obsidian Rentals"));
        text.add(Ui.label("DRIVE BEYOND", Theme.serif(Font.PLAIN, 44), Theme.TEXT));
        text.add(Ui.label("ORDINARY", Theme.serif(Font.PLAIN, 44), Theme.TEXT));
        text.add(Ui.muted("Bookings, returns and revenue in one place."));
        left.add(text, BorderLayout.NORTH);
        left.add(new CarArt(), BorderLayout.CENTER);
        return left;
    }

    private JPanel formSide() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.PANEL);

        JPanel box = new JPanel(new BorderLayout(0, 22));
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(340, 440));

        JPanel head = new JPanel(new GridLayout(0, 1, 0, 6));
        head.setOpaque(false);
        head.add(Ui.eyebrow("Administrator access"));
        head.add(Ui.title("Sign in", 30));
        box.add(head, BorderLayout.NORTH);

        JPanel fields = Ui.form(new String[]{"Username", "Password"}, new javax.swing.JComponent[]{user, pass});
        box.add(fields, BorderLayout.CENTER);

        JPanel south = new JPanel(new GridLayout(0, 1, 0, 10));
        south.setOpaque(false);
        south.add(error);
        JButton go = Ui.button("Sign in", Ui.PRIMARY);
        go.addActionListener(e -> attempt());
        south.add(go);
        south.add(Ui.label("Demo account: admin / admin123", Theme.sans(Font.PLAIN, 12), Theme.MUTED));
        box.add(south, BorderLayout.SOUTH);

        right.add(box, new GridBagConstraints());
        getRootPane().setDefaultButton(go);
        return right;
    }

    private void attempt() {
        if (RentalService.authenticate(user.getText().trim(), new String(pass.getPassword()))) {
            new MainFrame(user.getText().trim()).setVisible(true);
            dispose();
        } else {
            error.setText("Wrong username or password. Try again.");
            pass.setText("");
            pass.requestFocusInWindow();
        }
    }
}
