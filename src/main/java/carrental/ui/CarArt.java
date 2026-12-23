package carrental.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

/**
 * Shows the car photo (carrental/ui/car.png, a transparent cut-out) under a violet glow.
 * To use another car, replace car.png with a transparent PNG of any car seen from the side.
 */
public class CarArt extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final BufferedImage CAR = load();

    private transient BufferedImage cache;
    private int cacheWidth;

    public CarArt() {
        setOpaque(false);
    }

    private static BufferedImage load() {
        try {
            URL url = CarArt.class.getResource("/carrental/ui/car.png");
            return url == null ? null : ImageIO.read(url);
        } catch (IOException ex) {
            System.err.println("Could not load the car image: " + ex);
            return null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        int w = getWidth();
        int h = getHeight();

        glow(g2, w * 0.5, h * 0.72, w * 0.5, h * 0.72, 95, Theme.ACCENT);

        if (CAR != null) {
            double aspect = (double) CAR.getWidth() / CAR.getHeight();
            int tw = (int) Math.min(w * 0.90, h * 0.90 * aspect);
            int th = (int) Math.round(tw / aspect);
            int x = (w - tw) / 2;
            int y = h - th - (int) (h * 0.07);

            // contact shadow and violet light on the floor under the car
            glow(g2, w * 0.5, y + th * 0.99, tw * 0.58, th * 0.09, 150, Color.BLACK);
            glow(g2, w * 0.5, y + th * 1.02, tw * 0.66, th * 0.12, 120, Theme.ACCENT);

            g2.drawImage(scaled(tw, th), x, y, null);
        }
        g2.dispose();
    }

    /** Soft elliptical light: full colour in the middle fading to nothing at the edge. */
    private static void glow(Graphics2D g2, double cx, double cy, double rx, double ry, int alpha, Color c) {
        AffineTransform base = g2.getTransform();
        g2.translate(cx, cy);
        g2.scale(rx, ry);
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(0f, 0f), 1f, new float[]{0f, 1f},
                new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha),
                            new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
        g2.fill(new Rectangle2D.Double(-1, -1, 2, 2));
        g2.setTransform(base);
    }

    /** Scales in halving steps so the big photo stays sharp when shrunk a lot. */
    private BufferedImage scaled(int tw, int th) {
        if (cache != null && cacheWidth == tw) {
            return cache;
        }
        BufferedImage cur = CAR;
        while (cur.getWidth() / 2 >= tw) {
            cur = resize(cur, cur.getWidth() / 2, cur.getHeight() / 2);
        }
        cache = resize(cur, tw, th);
        cacheWidth = tw;
        return cache;
    }

    private static BufferedImage resize(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, out.getWidth(), out.getHeight(), null);
        g.dispose();
        return out;
    }
}
