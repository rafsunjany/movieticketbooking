import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Draws a booking as a downloadable e-ticket image (PNG): perforated stub, barcode and all details. */
public final class TicketRenderer {
    private TicketRenderer() {}

    private static final Color LABEL = new Color(0xA5B4FC);

    public static BufferedImage render(Booking b, String holderName) {
        final int W = 960, H = 380, M = 24;
        final int tx = M, ty = M, tw = W - 2 * M, th = H - 2 * M;
        final int perf = tx + 650;
        final int right = tx + tw;

        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // soft shadow (with the notch circles cut out so they stay transparent)
        for (int i = 10; i >= 1; i--) {
            Area sh = new Area(new RoundRectangle2D.Float(tx - i, ty - i + 6, tw + 2 * i, th + 2 * i, 28 + i, 28 + i));
            sh.subtract(new Area(new Ellipse2D.Float(perf - 16, ty - 16, 32, 32)));
            sh.subtract(new Area(new Ellipse2D.Float(perf - 16, ty + th - 16, 32, 32)));
            g.setColor(new Color(15, 23, 42, 8));
            g.fill(sh);
        }

        // ticket body with half-circle notches at the perforation
        Area shape = new Area(new RoundRectangle2D.Float(tx, ty, tw, th, 28, 28));
        shape.subtract(new Area(new Ellipse2D.Float(perf - 16, ty - 16, 32, 32)));
        shape.subtract(new Area(new Ellipse2D.Float(perf - 16, ty + th - 16, 32, 32)));
        g.setPaint(new GradientPaint(tx, ty, new Color(0x1E1B4B), right, ty + th, new Color(0x4F46E5)));
        g.fill(shape);

        g.setClip(shape);
        g.setColor(new Color(255, 255, 255, 10));
        g.fillOval(tx + 360, ty - 130, 380, 380);
        g.setColor(new Color(255, 255, 255, 22));
        g.fillRect(perf, ty, right - perf, th);
        g.setClip(null);

        // perforation
        g.setColor(new Color(255, 255, 255, 120));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{8f, 8f}, 0f));
        g.drawLine(perf, ty + 22, perf, ty + th - 22);
        g.setStroke(new BasicStroke(1f));

        // ---- left: details ----
        int x0 = tx + 36;
        g.setFont(Ui.font(Font.BOLD, 13));
        g.setColor(Ui.GOLD);
        g.drawString("CINEMA E-TICKET", x0, ty + 46);

        g.setFont(fit(g, b.getMovie().getName(), Font.BOLD, 44, perf - x0 - 30));
        g.setColor(Color.WHITE);
        g.drawString(b.getMovie().getName(), x0, ty + 102);

        g.setColor(new Color(255, 255, 255, 50));
        g.drawLine(x0, ty + 128, perf - 30, ty + 128);

        field(g, "SHOW TIME", b.getMovie().getShowTime(), x0, ty + 166, 200);
        field(g, "TICKETS", String.valueOf(b.getSeats().size()), x0 + 220, ty + 166, 140);
        field(g, "TOTAL", String.format("%.2f BDT", b.getTotalPrice()), x0 + 380, ty + 166, 200);
        field(g, "HOLDER", holderName, x0, ty + 238, 200);
        field(g, "SEATS", String.join(", ", b.getSeats()), x0 + 220, ty + 238, perf - x0 - 250);

        g.setFont(Ui.font(Font.PLAIN, 11));
        g.setColor(new Color(255, 255, 255, 150));
        g.drawString("Please show this e-ticket at the entrance. Non-transferable.", x0, ty + th - 22);

        // ---- right: stub ----
        int cx = (perf + right) / 2;
        g.setFont(Ui.font(Font.BOLD, 13));
        g.setColor(Ui.GOLD);
        centered(g, "ADMIT", cx, ty + 46);
        int n = b.getSeats().size();
        g.setFont(Ui.font(Font.BOLD, 30));
        g.setColor(Color.WHITE);
        centered(g, n + (n == 1 ? " SEAT" : " SEATS"), cx, ty + 90);

        // barcode derived from the booking ID (same ID always gives the same bars)
        Random rnd = new Random(b.getBookingId().hashCode());
        int bx = perf + 30, bw = right - perf - 60, by = ty + 116, bh = 96;
        g.setColor(new Color(255, 255, 255, 235));
        int x = bx;
        while (x < bx + bw) {
            int barW = 1 + rnd.nextInt(4);
            if (x + barW > bx + bw) break;
            g.fillRect(x, by, barW, bh);
            x += barW + 1 + rnd.nextInt(3);
        }

        g.setFont(Ui.font(Font.BOLD, 11));
        g.setColor(LABEL);
        centered(g, "BOOKING ID", cx, ty + 244);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        g.setColor(Color.WHITE);
        centered(g, b.getBookingId(), cx, ty + 274);

        g.dispose();
        return img;
    }

    private static void field(Graphics2D g, String label, String value, int x, int y, int maxW) {
        g.setFont(Ui.font(Font.BOLD, 11));
        g.setColor(LABEL);
        g.drawString(label, x, y);
        g.setFont(fit(g, value, Font.BOLD, 22, maxW));
        g.setColor(Color.WHITE);
        g.drawString(value, x, y + 28);
    }

    private static void centered(Graphics2D g, String s, int cx, int y) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    /** Largest font (up to startSize) for which the text still fits in maxW. */
    private static Font fit(Graphics2D g, String s, int style, int startSize, int maxW) {
        int size = startSize;
        while (size > 12 && g.getFontMetrics(Ui.font(style, size)).stringWidth(s) > maxW) size--;
        return Ui.font(style, size);
    }
}
