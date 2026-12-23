package carrental.ui;

import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Base class for every screen shown in the main window. */
public abstract class Page extends JPanel {
    private static final long serialVersionUID = 1L;

    protected Page() {
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(new Insets(6, 32, 28, 32)));
    }

    /** Reload data from the service layer. Called every time the page is shown. */
    public abstract void refresh();
}
