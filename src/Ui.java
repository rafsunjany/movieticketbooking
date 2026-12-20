import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Small modern-look toolkit (flat, rounded widgets) built on plain Swing - no external libraries. */
public final class Ui {
    private Ui() {}

    // ---------- Palette ----------
    public static final Color BG = new Color(0xF4F6FB);
    public static final Color CARD = Color.WHITE;
    public static final Color INK = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color LINE = new Color(0xE2E8F0);
    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_SOFT = new Color(0xEEF2FF);
    public static final Color GOLD = new Color(0xF59E0B);
    public static final Color FREE = new Color(0x10B981);
    public static final Color TAKEN = new Color(0xF43F5E);
    public static final Color NIGHT = new Color(0x0F172A);
    public static final Color NIGHT2 = new Color(0x312E81);

    // ---------- Helpers ----------
    private static String family;

    /** Picks a modern system font when available, otherwise the logical SansSerif. */
    public static Font font(int style, int size) {
        if (family == null) {
            family = "SansSerif";
            try {
                Set<String> names = new HashSet<>(Arrays.asList(
                        GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
                for (String f : new String[]{"Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Roboto", "Ubuntu"}) {
                    if (names.contains(f)) { family = f; break; }
                }
            } catch (Throwable ignored) { }
        }
        return new Font(family, style, size);
    }

    /** Anti-aliased copy of a Graphics context (caller disposes it). */
    public static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    private static Color lighten(Color c) {
        return new Color(Math.min(255, c.getRed() + 22), Math.min(255, c.getGreen() + 22), Math.min(255, c.getBlue() + 22));
    }

    private static Color darken(Color c) {
        return new Color(Math.max(0, c.getRed() - 28), Math.max(0, c.getGreen() - 28), Math.max(0, c.getBlue() - 28));
    }

    /** Readable text colour (dark or white) for a given background. */
    public static Color textOn(Color bg) {
        double lum = (0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue()) / 255.0;
        return lum > 0.62 ? INK : Color.WHITE;
    }

    // ---------- Rounded flat button ----------
    public static class RoundedButton extends JButton {
        private final int arc;
        private boolean hover, press, outline;

        public RoundedButton(String text, Color bg, Color fg) { this(text, bg, fg, 12); }

        public RoundedButton(String text, Color bg, Color fg, int arc) {
            super(text);
            this.arc = arc;
            setBackground(bg);
            setForeground(fg);
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setMargin(new Insets(10, 20, 10, 20));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; press = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { press = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { press = false; repaint(); }
            });
        }

        /** Transparent button with a coloured outline (uses the foreground colour). */
        public RoundedButton outline() { outline = true; return this; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            int w = getWidth(), h = getHeight();
            if (outline) {
                g2.setColor(alpha(getForeground(), hover ? 34 : 0));
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
                g2.setColor(getForeground());
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            } else {
                Color base = getBackground();
                g2.setColor(press ? darken(base) : hover ? lighten(base) : base);
                g2.fillRoundRect(0, 0, w, h, arc, arc);
            }
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(getForeground());
            String t = getText() == null ? "" : getText();
            g2.drawString(t, (w - fm.stringWidth(t)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        @Override public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            Insets m = getMargin();
            String t = getText() == null ? "" : getText();
            return new Dimension(fm.stringWidth(t) + m.left + m.right, fm.getHeight() + m.top + m.bottom);
        }

        @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    }

    // ---------- Rounded card panel with soft shadow ----------
    public static class RoundedPanel extends JPanel {
        private final int arc, shadow;
        private Color borderColor;

        public RoundedPanel(LayoutManager lm, int arc, Color bg, int shadow, int pad) {
            super(lm);
            this.arc = arc;
            this.shadow = shadow;
            setBackground(bg);
            setOpaque(false);
            int p = shadow + pad;
            setBorder(new EmptyBorder(p, p, p, p));
        }

        public RoundedPanel withBorder(Color c) { borderColor = c; return this; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = aa(g);
            int w = getWidth(), h = getHeight();
            for (int i = shadow; i >= 1; i--) {
                g2.setColor(new Color(15, 23, 42, 6));
                int o = shadow - i;
                g2.fillRoundRect(o, o + 2, w - 2 * o, h - 2 * o - 2, arc + i, arc + i);
            }
            g2.setColor(getBackground());
            g2.fillRoundRect(shadow, shadow, w - 2 * shadow, h - 2 * shadow, arc, arc);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(shadow, shadow, w - 2 * shadow - 1, h - 2 * shadow - 1, arc, arc);
            }
            g2.dispose();
        }
    }

    // ---------- Gradient header ----------
    public static class GradientPanel extends JPanel {
        public GradientPanel(LayoutManager lm) { super(lm); setOpaque(true); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, NIGHT, getWidth(), 0, NIGHT2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // ---------- Text fields ----------
    public static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int arc, pad;

        public RoundedBorder(Color color, int arc, int pad) { this.color = color; this.arc = arc; this.pad = pad; }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = aa(g);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(x, y, w - 1, h - 1, arc, arc);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(pad, pad + 5, pad, pad + 5); }
    }

    public static void styleField(JTextComponent f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(INK);
        f.setBackground(Color.WHITE);
        f.setCaretColor(PRIMARY);
        f.setBorder(new RoundedBorder(LINE, 12, 9));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(new RoundedBorder(PRIMARY, 12, 9)); }
            @Override public void focusLost(FocusEvent e) { f.setBorder(new RoundedBorder(LINE, 12, 9)); }
        });
    }

    // ---------- Flat tabs ----------
    public static class FlatTabsUI extends BasicTabbedPaneUI {
        @Override protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(10, 20, 10, 20);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(6, 14, 0, 14);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        @Override protected void paintTabBackground(Graphics g, int tp, int i, int x, int y, int w, int h, boolean sel) { }

        @Override protected void paintTabBorder(Graphics g, int tp, int i, int x, int y, int w, int h, boolean sel) {
            if (sel) {
                Graphics2D g2 = aa(g);
                g2.setColor(PRIMARY);
                g2.fillRoundRect(x + 8, y + h - 3, w - 16, 3, 3, 3);
                g2.dispose();
            }
        }

        @Override protected void paintContentBorder(Graphics g, int tp, int sel) {
            int y = calculateTabAreaHeight(tp, runCount, maxTabHeight) - 1;
            g.setColor(LINE);
            g.drawLine(0, y, tabPane.getWidth(), y);
        }

        @Override protected void paintFocusIndicator(Graphics g, int tp, Rectangle[] rects, int i, Rectangle icon, Rectangle text, boolean sel) { }

        @Override protected int getTabLabelShiftX(int tp, int i, boolean sel) { return 0; }

        @Override protected int getTabLabelShiftY(int tp, int i, boolean sel) { return 0; }

        @Override protected void paintText(Graphics g, int tp, Font font, FontMetrics fm, int i, String title,
                                           Rectangle textRect, boolean sel) {
            Graphics2D g2 = aa(g);
            g2.setFont(font);
            g2.setColor(sel ? PRIMARY : MUTED);
            g2.drawString(title, textRect.x, textRect.y + fm.getAscent());
            g2.dispose();
        }
    }

    public static void flatTabs(JTabbedPane tabs, Color bg) {
        tabs.setUI(new FlatTabsUI());
        tabs.setBackground(bg);
        tabs.setOpaque(true);
        tabs.setFont(font(Font.BOLD, 14));
        tabs.setFocusable(false);
    }

    // ---------- Tables & scroll panes ----------
    public static void styleTable(JTable t) {
        t.setRowHeight(36);
        t.setFont(font(Font.PLAIN, 13));
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(INK);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setForeground(INK);
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                return this;
            }
        });
        JTableHeader hd = t.getTableHeader();
        hd.setReorderingAllowed(false);
        hd.setPreferredSize(new Dimension(0, 40));
        hd.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setOpaque(true);
                setBackground(new Color(0xF1F5F9));
                setForeground(MUTED);
                setFont(font(Font.BOLD, 12));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
    }

    private static JButton zeroButton() {
        JButton b = new JButton();
        Dimension d = new Dimension(0, 0);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);
        return b;
    }

    public static void styleScroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(LINE));
        sp.getViewport().setBackground(Color.WHITE);
        JScrollBar v = sp.getVerticalScrollBar();
        v.setUI(new BasicScrollBarUI() {
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = aa(g);
                g2.setColor(new Color(0xCBD5E1));
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                g2.dispose();
            }
        });
        v.setBackground(Color.WHITE);
        v.setPreferredSize(new Dimension(10, 0));
    }

    // ---------- Modern dialogs ----------
    private static String esc(String s) {
        return s.replace("\r\n", "\n").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    /**
     * Modal message dialog. The first button is the primary one; returns the index of the
     * clicked button, or -1 if the dialog was closed.
     */
    public static int dialog(Component parent, String title, String message, Color accent, String... buttons) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        final int[] result = {-1};

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CARD);

        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setPreferredSize(new Dimension(6, 0));
        root.add(strip, BorderLayout.WEST);

        JLabel head = new JLabel(title);
        head.setFont(font(Font.BOLD, 17));
        head.setForeground(INK);
        JLabel body = new JLabel("<html><body style='width:330px'>" + esc(message) + "</body></html>");
        body.setFont(font(Font.PLAIN, 13));
        body.setForeground(new Color(0x334155));

        JPanel text = new JPanel(new BorderLayout(0, 10));
        text.setOpaque(false);
        text.setBorder(new EmptyBorder(22, 24, 12, 24));
        text.add(head, BorderLayout.NORTH);
        text.add(body, BorderLayout.CENTER);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(6, 24, 18, 24));
        JButton first = null;
        for (int i = 0; i < buttons.length; i++) {
            final int idx = i;
            RoundedButton b = i == 0
                    ? new RoundedButton(buttons[i], accent, textOn(accent))
                    : new RoundedButton(buttons[i], accent, MUTED).outline();
            if (i > 0) b.setForeground(MUTED);
            b.addActionListener(e -> { result[0] = idx; d.dispose(); });
            bar.add(b);
            if (first == null) first = b;
        }

        root.add(text, BorderLayout.CENTER);
        root.add(bar, BorderLayout.SOUTH);
        d.setContentPane(root);
        if (first != null) d.getRootPane().setDefaultButton(first);
        d.pack();
        d.setResizable(false);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
        return result[0];
    }
}
