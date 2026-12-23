package carrental.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

/** Design tokens: an obsidian black surface set with violet light, serif display type. */
public final class Theme {
    private Theme() { }

    public static final Color BG = new Color(0x07070A);
    public static final Color SIDEBAR = new Color(0x0A0A0F);
    public static final Color PANEL = new Color(0x101017);
    public static final Color PANEL_ALT = new Color(0x171722);
    public static final Color BORDER = new Color(0x2B2438);
    public static final Color HAIRLINE = new Color(0x1C1827);
    public static final Color ACCENT = new Color(0x8B5CF6);
    public static final Color ACCENT_HOVER = new Color(0xA78BFA);
    public static final Color ACCENT_DIM = new Color(0x241B40);
    public static final Color TEXT = new Color(0xF2F0F7);
    public static final Color MUTED = new Color(0x8E8A9C);
    public static final Color OK = new Color(0x4ADE80);
    public static final Color WARN = new Color(0xFBBF24);
    public static final Color DANGER = new Color(0xF87171);

    private static final String SERIF = pick("Georgia", "Palatino Linotype", "Cambria", "Times New Roman", Font.SERIF);
    private static final String SANS = pick("Segoe UI", "Inter", "Helvetica Neue", "Arial", Font.SANS_SERIF);

    private static String pick(String... families) {
        java.util.Set<String> installed = new java.util.HashSet<String>(java.util.Arrays.asList(
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : families) {
            if (installed.contains(f)) return f;
        }
        return families[families.length - 1];
    }

    public static Font serif(int style, float size) {
        return new Font(SERIF, style, 12).deriveFont(size);
    }

    public static Font sans(int style, float size) {
        return new Font(SANS, style, 12).deriveFont(size);
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        UIManager.put("ToolTip.background", PANEL_ALT);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", new javax.swing.border.LineBorder(BORDER));
        UIManager.put("Panel.background", BG);
    }
}
