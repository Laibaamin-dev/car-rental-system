package carrental;

import carrental.ui.LoginFrame;
import carrental.ui.Theme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. Sign in with admin / admin123. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Theme.install();
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("Look and feel not applied: " + ex);
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
