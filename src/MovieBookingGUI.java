import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/** Modern Swing GUI: User/Admin login, registration, thread-safe booking, e-ticket download. */
public class MovieBookingGUI extends JFrame {
    private static final Color ADMIN_COLOR = Ui.NIGHT2;

    private final MovieManager movieManager = new MovieManager();
    private final BookingManager bookingManager = new BookingManager();
    private final UserManager userManager = new UserManager();
    private final ArrayList<Movie> movies;
    private final int rows;
    private final int cols;

    private User currentUser = null;

    // Header
    private final JLabel userBadgeLabel = new JLabel("Not logged in");
    private final Ui.RoundedButton logoutBtn = new Ui.RoundedButton("Logout", Color.WHITE, Color.WHITE, 14).outline();

    // Screen switching
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);

    // Book Tickets tab
    private final DefaultListModel<Movie> movieModel = new DefaultListModel<>();
    private final JList<Movie> movieList = new JList<>(movieModel);
    private final Ui.RoundedButton[][] seatButtons;
    private final boolean[][] selected;
    private final JLabel seatTitle = new JLabel("Select a movie to see its seats", SwingConstants.CENTER);
    private final JLabel summary = new JLabel("Selected: none");
    private final JLabel quotaLabel = new JLabel("Your quota: 0 / 4 booked");

    // My Bookings tab
    private final DefaultTableModel userTableModel = new DefaultTableModel(
            new String[]{"Booking ID", "Customer", "Movie", "Time", "Seats", "Total (BDT)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable userTable = new JTable(userTableModel);

    // Admin dashboard
    private final DefaultTableModel adminTableModel = new DefaultTableModel(
            new String[]{"Booking ID", "Booked By (User)", "Movie", "Show Time", "Seats", "Tickets", "Total (BDT)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable adminTable = new JTable(adminTableModel);
    private final JLabel statBookings = new JLabel("0");
    private final JLabel statTickets = new JLabel("0");
    private final JLabel statRevenue = new JLabel("0.00");

    public MovieBookingGUI() {
        super("Movie Ticket Booking System");
        movies = movieManager.getMovies();
        for (Movie m : movies) movieModel.addElement(m);
        rows = movies.get(0).getSeatMap().getRows();
        cols = movies.get(0).getSeatMap().getCols();
        seatButtons = new Ui.RoundedButton[rows][cols];
        selected = new boolean[rows][cols];

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Ui.BG);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);

        mainContainer.setBackground(Ui.BG);
        mainContainer.add(buildAuthPortal(), "AUTH");
        mainContainer.add(buildUserPortal(), "USER");
        mainContainer.add(buildAdminPortal(), "ADMIN");
        add(mainContainer, BorderLayout.CENTER);

        showAuthPortal();
        setSize(1120, 740);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
    }

    // ================= Header =================

    private JPanel buildHeader() {
        Ui.GradientPanel header = new Ui.GradientPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(14, 26, 14, 26));

        JLabel title = new JLabel("<html><span style='color:#F59E0B'>MOVIE</span> TICKET BOOKING</html>");
        title.setForeground(Color.WHITE);
        title.setFont(Ui.font(Font.BOLD, 22));
        header.add(title, BorderLayout.WEST);

        userBadgeLabel.setForeground(Color.WHITE);
        userBadgeLabel.setFont(Ui.font(Font.PLAIN, 13));
        Ui.RoundedPanel pill = new Ui.RoundedPanel(new FlowLayout(FlowLayout.CENTER, 6, 0), 24,
                new Color(255, 255, 255, 30), 0, 7);
        pill.add(userBadgeLabel);

        logoutBtn.setMargin(new Insets(6, 16, 6, 16));
        logoutBtn.setVisible(false);
        logoutBtn.addActionListener(e -> showAuthPortal());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(pill);
        right.add(logoutBtn);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ================= Authentication =================

    private JPanel buildAuthPortal() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Ui.BG);

        Ui.RoundedPanel card = new Ui.RoundedPanel(new BorderLayout(0, 6), 26, Ui.CARD, 10, 24);
        card.setPreferredSize(new Dimension(500, 570));

        JLabel welcome = new JLabel("Welcome back", SwingConstants.LEFT);
        welcome.setFont(Ui.font(Font.BOLD, 26));
        welcome.setForeground(Ui.INK);
        JLabel sub = new JLabel("Sign in or create an account to book your seats.");
        sub.setFont(Ui.font(Font.PLAIN, 13));
        sub.setForeground(Ui.MUTED);
        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(0, 4, 10, 0));
        head.add(welcome, BorderLayout.NORTH);
        head.add(sub, BorderLayout.CENTER);
        card.add(head, BorderLayout.NORTH);

        JTabbedPane authTabs = new JTabbedPane();
        authTabs.addTab("User Login", buildLoginForm("USER"));
        authTabs.addTab("Admin Login", buildLoginForm("ADMIN"));
        authTabs.addTab("Register", buildRegistrationForm(authTabs));
        Ui.flatTabs(authTabs, Ui.CARD);
        card.add(authTabs, BorderLayout.CENTER);

        wrapper.add(card);
        return wrapper;
    }

    /** Adds a small caption and a field below it as one stacked form row. */
    private void addRow(JPanel p, int row, String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row * 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(row == 0 ? 0 : 12, 0, 5, 0);
        JLabel l = new JLabel(label);
        l.setFont(Ui.font(Font.BOLD, 12));
        l.setForeground(Ui.MUTED);
        p.add(l, g);
        g.gridy = row * 2 + 1;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(field, g);
    }

    private void addTail(JPanel p, int fromRow, JComponent button, JComponent hint) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = fromRow * 2 + 1;
        g.insets = new Insets(22, 0, 0, 0);
        p.add(button, g);
        if (hint != null) {
            g.gridy++;
            g.insets = new Insets(14, 0, 0, 0);
            p.add(hint, g);
        }
        g.gridy++;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(Box.createGlue(), g);
    }

    private JPanel buildLoginForm(String role) {
        boolean admin = role.equals("ADMIN");
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Ui.CARD);
        panel.setBorder(new EmptyBorder(22, 4, 4, 4));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        Ui.styleField(userField);
        Ui.styleField(passField);

        Color accent = admin ? ADMIN_COLOR : Ui.PRIMARY;
        Ui.RoundedButton loginBtn = new Ui.RoundedButton(admin ? "Login as Admin" : "Login as User", accent, Color.WHITE);
        loginBtn.setFont(Ui.font(Font.BOLD, 14));

        JLabel hint = new JLabel(admin ? "Default admin: admin / admin123" : "Demo user: user / user123  (or register)",
                SwingConstants.CENTER);
        hint.setFont(Ui.font(Font.ITALIC, 12));
        hint.setForeground(Ui.MUTED);

        addRow(panel, 0, "USERNAME", userField);
        addRow(panel, 1, "PASSWORD", passField);
        addTail(panel, 2, loginBtn, hint);

        Runnable doLogin = () -> {
            User loggedIn = userManager.login(userField.getText(), new String(passField.getPassword()), role);
            if (loggedIn == null) {
                warn(userManager.getLastError());
                return;
            }
            userField.setText("");
            passField.setText("");
            currentUser = loggedIn;
            if (loggedIn.isAdmin()) showAdminPortal(); else showUserPortal();
        };
        loginBtn.addActionListener(e -> doLogin.run());
        passField.addActionListener(e -> doLogin.run());
        userField.addActionListener(e -> passField.requestFocusInWindow());
        return panel;
    }

    private JPanel buildRegistrationForm(JTabbedPane authTabs) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Ui.CARD);
        panel.setBorder(new EmptyBorder(22, 4, 4, 4));

        JTextField nameField = new JTextField();
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();
        Ui.styleField(nameField);
        Ui.styleField(userField);
        Ui.styleField(passField);
        Ui.styleField(confirmField);

        Ui.RoundedButton registerBtn = new Ui.RoundedButton("Create Account", Ui.PRIMARY, Color.WHITE);
        registerBtn.setFont(Ui.font(Font.BOLD, 14));

        addRow(panel, 0, "FULL NAME", nameField);
        addRow(panel, 1, "USERNAME", userField);
        addRow(panel, 2, "PASSWORD (MIN 4 CHARACTERS)", passField);
        addRow(panel, 3, "CONFIRM PASSWORD", confirmField);
        addTail(panel, 4, registerBtn, null);

        registerBtn.addActionListener(e -> {
            String fullName = nameField.getText();
            String pass = new String(passField.getPassword());
            if (!pass.equals(new String(confirmField.getPassword()))) {
                warn("Passwords do not match!");
                return;
            }
            if (userManager.registerUser(fullName, userField.getText(), pass)) {
                info("Account created", "Welcome, " + fullName.trim() + "!\nYou can now log in from the User Login tab.");
                nameField.setText("");
                userField.setText("");
                passField.setText("");
                confirmField.setText("");
                authTabs.setSelectedIndex(0);
            } else {
                warn(userManager.getLastError());
            }
        });
        return panel;
    }

    // ================= User portal =================

    private JTabbedPane buildUserPortal() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book Tickets", buildBookingTab());
        tabs.addTab("My Bookings", buildMyBookingsTab());
        Ui.flatTabs(tabs, Ui.BG);
        return tabs;
    }

    /** One movie card in the list (paints itself; reads live seat availability). */
    private static class MovieCell extends JComponent implements ListCellRenderer<Movie> {
        private Movie m;
        private boolean sel;

        @Override public Component getListCellRendererComponent(JList<? extends Movie> list, Movie value, int index,
                                                                boolean isSelected, boolean cellHasFocus) {
            m = value;
            sel = isSelected;
            return this;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(300, 92); }

        @Override protected void paintComponent(Graphics g) {
            if (m == null) return;
            Graphics2D g2 = Ui.aa(g);
            int x = 3, y = 4, w = getWidth() - 6, h = getHeight() - 8;
            g2.setColor(sel ? Ui.PRIMARY_SOFT : Color.WHITE);
            g2.fillRoundRect(x, y, w, h, 18, 18);
            g2.setColor(sel ? Ui.PRIMARY : Ui.LINE);
            g2.setStroke(new BasicStroke(sel ? 2f : 1f));
            g2.drawRoundRect(x, y, w - 1, h - 1, 18, 18);

            g2.setFont(Ui.font(Font.BOLD, 15));
            g2.setColor(Ui.INK);
            g2.drawString(m.getName(), x + 16, y + 28);

            g2.setFont(Ui.font(Font.PLAIN, 12));
            g2.setColor(Ui.MUTED);
            g2.drawString(m.getShowTime() + "   |   " + String.format("%.0f BDT", m.getPrice()), x + 16, y + 48);

            SeatMap sm = m.getSeatMap();
            int free = sm.countAvailable(), total = sm.getTotalSeats();
            String label = free == 0 ? "SOLD OUT" : free + " seats left";
            g2.setFont(Ui.font(Font.BOLD, 11));
            g2.setColor(free == 0 ? Ui.TAKEN : Ui.FREE);
            g2.drawString(label, x + w - 16 - g2.getFontMetrics().stringWidth(label), y + 48);

            int bx = x + 16, bw = w - 32, by = y + h - 20;
            g2.setColor(Ui.LINE);
            g2.fillRoundRect(bx, by, bw, 6, 6, 6);
            g2.setColor(free == 0 ? Ui.TAKEN : Ui.FREE);
            g2.fillRoundRect(bx, by, Math.max(free == 0 ? bw : 6, bw * free / total), 6, 6, 6);
            g2.dispose();
        }
    }

    /** Curved glowing cinema screen. */
    private static class ScreenPanel extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(100, 50); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            int w = getWidth(), h = getHeight();
            Path2D curve = new Path2D.Float();
            curve.moveTo(w * 0.10, h - 16);
            curve.quadTo(w * 0.5, -h * 0.35, w * 0.90, h - 16);
            for (int i = 6; i >= 1; i--) {
                g2.setStroke(new BasicStroke(i * 3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(165, 180, 252, 12));
                g2.draw(curve);
            }
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0xC7D2FE));
            g2.draw(curve);
            g2.setFont(Ui.font(Font.BOLD, 11));
            g2.setColor(new Color(0x94A3B8));
            String s = "S C R E E N";
            g2.drawString(s, (w - g2.getFontMetrics().stringWidth(s)) / 2, h - 2);
            g2.dispose();
        }
    }

    private JPanel legendItem(Color c, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JComponent dot = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(14, 14); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(c);
                g2.fillRoundRect(0, 0, 14, 14, 5, 5);
                g2.dispose();
            }
        };
        JLabel l = new JLabel(text);
        l.setFont(Ui.font(Font.PLAIN, 12));
        l.setForeground(new Color(0xCBD5E1));
        p.add(dot);
        p.add(l);
        return p;
    }

    private JPanel buildBookingTab() {
        JPanel tab = new JPanel(new BorderLayout(16, 16));
        tab.setBackground(Ui.BG);
        tab.setBorder(new EmptyBorder(14, 18, 18, 18));

        // Left: movie cards
        movieList.setCellRenderer(new MovieCell());
        movieList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        movieList.setFixedCellHeight(92);
        movieList.setBackground(Ui.CARD);
        movieList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onMovieSelected();
        });
        JScrollPane listScroll = new JScrollPane(movieList);
        Ui.styleScroll(listScroll);
        listScroll.setBorder(null);

        JLabel listTitle = new JLabel("Now Showing");
        listTitle.setFont(Ui.font(Font.BOLD, 17));
        listTitle.setForeground(Ui.INK);
        listTitle.setBorder(new EmptyBorder(2, 4, 10, 0));

        Ui.RoundedPanel left = new Ui.RoundedPanel(new BorderLayout(), 22, Ui.CARD, 6, 12);
        left.setPreferredSize(new Dimension(350, 0));
        left.add(listTitle, BorderLayout.NORTH);
        left.add(listScroll, BorderLayout.CENTER);
        tab.add(left, BorderLayout.WEST);

        // Centre: dark seat hall
        Ui.RoundedPanel hall = new Ui.RoundedPanel(new BorderLayout(10, 10), 22, Ui.NIGHT, 6, 16);
        seatTitle.setFont(Ui.font(Font.BOLD, 16));
        seatTitle.setForeground(Color.WHITE);
        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(seatTitle, BorderLayout.NORTH);
        top.add(new ScreenPanel(), BorderLayout.CENTER);
        hall.add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(rows, cols, 9, 9));
        grid.setOpaque(false);
        JPanel rowLabels = new JPanel(new GridLayout(rows, 1, 9, 9));
        rowLabels.setOpaque(false);
        for (int r = 0; r < rows; r++) {
            JLabel rl = new JLabel(String.valueOf((char) ('A' + r)), SwingConstants.CENTER);
            rl.setFont(Ui.font(Font.BOLD, 13));
            rl.setForeground(new Color(0x64748B));
            rl.setPreferredSize(new Dimension(24, 10));
            rowLabels.add(rl);
            for (int c = 0; c < cols; c++) {
                Ui.RoundedButton b = new Ui.RoundedButton(seatLabel(r, c), Ui.FREE, Color.WHITE, 12);
                b.setMargin(new Insets(0, 0, 0, 0));
                b.setFont(Ui.font(Font.BOLD, 12));
                b.setToolTipText("Row " + (char) ('A' + r) + ", seat " + (c + 1));
                final int rr = r, cc = c;
                b.addActionListener(e -> onSeatClicked(rr, cc));
                seatButtons[r][c] = b;
                grid.add(b);
            }
        }
        JPanel gridWrap = new JPanel(new BorderLayout(8, 0));
        gridWrap.setOpaque(false);
        gridWrap.add(rowLabels, BorderLayout.WEST);
        gridWrap.add(grid, BorderLayout.CENTER);
        hall.add(gridWrap, BorderLayout.CENTER);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 2));
        legend.setOpaque(false);
        legend.add(legendItem(Ui.FREE, "Available"));
        legend.add(legendItem(Ui.GOLD, "Selected"));
        legend.add(legendItem(Ui.TAKEN, "Booked"));
        hall.add(legend, BorderLayout.SOUTH);
        tab.add(hall, BorderLayout.CENTER);

        // Bottom: summary + confirm
        quotaLabel.setFont(Ui.font(Font.BOLD, 13));
        quotaLabel.setForeground(Ui.PRIMARY);
        summary.setFont(Ui.font(Font.BOLD, 14));
        summary.setForeground(Ui.INK);
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 4));
        info.setOpaque(false);
        info.add(quotaLabel);
        JLabel sep = new JLabel("|");
        sep.setForeground(Ui.LINE);
        info.add(sep);
        info.add(summary);

        Ui.RoundedButton bookBtn = new Ui.RoundedButton("Confirm Booking", Ui.FREE, Color.WHITE);
        bookBtn.setFont(Ui.font(Font.BOLD, 14));
        bookBtn.addActionListener(e -> onBook());

        Ui.RoundedPanel bottom = new Ui.RoundedPanel(new BorderLayout(14, 0), 20, Ui.CARD, 6, 8);
        bottom.add(info, BorderLayout.WEST);
        bottom.add(bookBtn, BorderLayout.EAST);
        tab.add(bottom, BorderLayout.SOUTH);
        return tab;
    }

    private JPanel buildMyBookingsTab() {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(Ui.BG);
        tab.setBorder(new EmptyBorder(14, 18, 18, 18));

        Ui.RoundedPanel card = new Ui.RoundedPanel(new BorderLayout(0, 12), 22, Ui.CARD, 6, 16);

        JLabel title = new JLabel("My Active Bookings");
        title.setFont(Ui.font(Font.BOLD, 17));
        title.setForeground(Ui.INK);
        JLabel hint = new JLabel("Maximum " + BookingManager.MAX_TICKETS_PER_USER + " tickets per user");
        hint.setFont(Ui.font(Font.PLAIN, 12));
        hint.setForeground(Ui.MUTED);
        JPanel titles = new JPanel(new BorderLayout(0, 2));
        titles.setOpaque(false);
        titles.add(title, BorderLayout.NORTH);
        titles.add(hint, BorderLayout.CENTER);

        Ui.RoundedButton refreshBtn = new Ui.RoundedButton("Refresh", Ui.PRIMARY, Ui.PRIMARY).outline();
        refreshBtn.addActionListener(e -> refreshUserBookings());
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        Ui.styleTable(userTable);
        JScrollPane sp = new JScrollPane(userTable);
        Ui.styleScroll(sp);
        card.add(sp, BorderLayout.CENTER);

        Ui.RoundedButton ticketBtn = new Ui.RoundedButton("Download E-Ticket", Ui.PRIMARY, Color.WHITE);
        ticketBtn.addActionListener(e -> onDownloadSelected());
        Ui.RoundedButton cancelBtn = new Ui.RoundedButton("Cancel Selected Booking", Ui.TAKEN, Color.WHITE);
        cancelBtn.addActionListener(e -> onUserCancel());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(ticketBtn);
        bottom.add(cancelBtn);
        card.add(bottom, BorderLayout.SOUTH);

        tab.add(card, BorderLayout.CENTER);
        return tab;
    }

    // ================= Admin portal =================

    private JPanel statCard(String caption, JLabel value, Color accent) {
        Ui.RoundedPanel p = new Ui.RoundedPanel(new BorderLayout(0, 4), 20, Ui.CARD, 6, 14);
        JLabel c = new JLabel(caption.toUpperCase());
        c.setFont(Ui.font(Font.BOLD, 11));
        c.setForeground(Ui.MUTED);
        value.setFont(Ui.font(Font.BOLD, 28));
        value.setForeground(accent);
        p.add(c, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildAdminPortal() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Ui.BG);
        panel.setBorder(new EmptyBorder(16, 18, 18, 18));

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("Total bookings", statBookings, Ui.PRIMARY));
        stats.add(statCard("Tickets sold", statTickets, Ui.FREE));
        stats.add(statCard("Revenue (BDT)", statRevenue, Ui.GOLD.darker()));
        panel.add(stats, BorderLayout.NORTH);

        Ui.RoundedPanel card = new Ui.RoundedPanel(new BorderLayout(0, 12), 22, Ui.CARD, 6, 16);
        JLabel title = new JLabel("All Customer Bookings");
        title.setFont(Ui.font(Font.BOLD, 17));
        title.setForeground(Ui.INK);
        Ui.RoundedButton refreshBtn = new Ui.RoundedButton("Refresh", Ui.PRIMARY, Ui.PRIMARY).outline();
        refreshBtn.addActionListener(e -> refreshAdminTable());
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        Ui.styleTable(adminTable);
        JScrollPane sp = new JScrollPane(adminTable);
        Ui.styleScroll(sp);
        card.add(sp, BorderLayout.CENTER);

        Ui.RoundedButton cancelBtn = new Ui.RoundedButton("Cancel Selected Booking", Ui.TAKEN, Color.WHITE);
        cancelBtn.addActionListener(e -> onAdminCancel());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(cancelBtn);
        card.add(bottom, BorderLayout.SOUTH);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    // ================= Navigation =================

    private void showAuthPortal() {
        currentUser = null;
        clearSelection();
        userBadgeLabel.setText("Not logged in");
        logoutBtn.setVisible(false);
        cardLayout.show(mainContainer, "AUTH");
    }

    private void showUserPortal() {
        userBadgeLabel.setText(currentUser.getFullName() + "  (@" + currentUser.getUsername() + ")");
        logoutBtn.setVisible(true);
        clearSelection();
        if (movieList.getSelectedIndex() < 0) movieList.setSelectedIndex(0);
        movieList.repaint();
        refreshSeats();
        refreshUserBookings();
        cardLayout.show(mainContainer, "USER");
    }

    private void showAdminPortal() {
        userBadgeLabel.setText(currentUser.getFullName() + "  [ADMIN]");
        logoutBtn.setVisible(true);
        refreshAdminTable();
        cardLayout.show(mainContainer, "ADMIN");
    }

    // ================= Helpers =================

    private String seatLabel(int r, int c) { return "" + (char) ('A' + r) + (c + 1); }

    private Movie currentMovie() {
        int idx = movieList.getSelectedIndex();
        return idx < 0 ? null : movies.get(idx);
    }

    private ArrayList<String> selectedSeats() {
        ArrayList<String> list = new ArrayList<>();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (selected[r][c]) list.add(seatLabel(r, c));
        return list;
    }

    private void clearSelection() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                selected[r][c] = false;
    }

    private void warn(String msg) { Ui.dialog(this, "Notice", msg, Ui.GOLD, "OK"); }

    private void info(String title, String msg) { Ui.dialog(this, title, msg, Ui.PRIMARY, "OK"); }

    private boolean confirm(String title, String msg) {
        return Ui.dialog(this, title, msg, Ui.TAKEN, "Yes", "No") == 0;
    }

    private void colorSeat(int r, int c) {
        Movie m = currentMovie();
        Ui.RoundedButton b = seatButtons[r][c];
        Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        if (m == null) {
            b.setBackground(new Color(0x334155));
            b.setForeground(new Color(0x94A3B8));
        } else if (m.getSeatMap().isBooked(r, c)) {
            b.setBackground(Ui.TAKEN);
            b.setForeground(Color.WHITE);
            hand = Cursor.getDefaultCursor();
        } else if (selected[r][c]) {
            b.setBackground(Ui.GOLD);
            b.setForeground(Ui.INK);
        } else {
            b.setBackground(Ui.FREE);
            b.setForeground(Color.WHITE);
        }
        b.setCursor(hand);
        b.repaint();
    }

    private void refreshSeats() {
        Movie m = currentMovie();
        seatTitle.setText(m == null ? "Select a movie to see its seats"
                : m.getName() + "  \u2022  " + m.getShowTime());
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                colorSeat(r, c);
        updateSummary();
    }

    private void updateSummary() {
        Movie m = currentMovie();
        ArrayList<String> seats = selectedSeats();
        int used = (currentUser == null) ? 0 : bookingManager.getUserBookedTicketCount(currentUser.getUsername());
        quotaLabel.setText("Your quota: " + used + " / " + BookingManager.MAX_TICKETS_PER_USER + " booked");
        if (m == null || seats.isEmpty()) {
            summary.setText("Selected: none");
        } else {
            summary.setText("Selected: " + String.join(", ", seats)
                    + "   |   Total: " + String.format("%.2f", seats.size() * m.getPrice()) + " BDT");
        }
    }

    private void refreshUserBookings() {
        userTableModel.setRowCount(0);
        if (currentUser == null) return;
        for (Booking b : bookingManager.getBookingsByCustomer(currentUser.getUsername())) {
            userTableModel.addRow(new Object[]{
                    b.getBookingId(),
                    currentUser.getFullName() + " (" + b.getCustomerName() + ")",
                    b.getMovie().getName(),
                    b.getMovie().getShowTime(),
                    String.join(", ", b.getSeats()),
                    String.format("%.2f", b.getTotalPrice())
            });
        }
        updateSummary();
    }

    private void refreshAdminTable() {
        adminTableModel.setRowCount(0);
        ArrayList<Booking> all = bookingManager.getAllBookings();
        int totalTickets = 0;
        double totalRevenue = 0.0;
        for (Booking b : all) {
            int count = b.getSeats().size();
            totalTickets += count;
            totalRevenue += b.getTotalPrice();
            adminTableModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getCustomerName(),
                    b.getMovie().getName(),
                    b.getMovie().getShowTime(),
                    String.join(", ", b.getSeats()),
                    count,
                    String.format("%.2f", b.getTotalPrice())
            });
        }
        statBookings.setText(String.valueOf(all.size()));
        statTickets.setText(String.valueOf(totalTickets));
        statRevenue.setText(String.format("%.2f", totalRevenue));
    }

    // ================= Event handlers =================

    private void onMovieSelected() {
        clearSelection();
        refreshSeats();
    }

    private void onSeatClicked(int r, int c) {
        Movie m = currentMovie();
        if (m == null || m.getSeatMap().isBooked(r, c) || currentUser == null) return;

        if (!selected[r][c]) {
            int alreadyBooked = bookingManager.getUserBookedTicketCount(currentUser.getUsername());
            int currentSelected = selectedSeats().size();
            if (alreadyBooked + currentSelected >= BookingManager.MAX_TICKETS_PER_USER) {
                warn("Limit reached! One user can book a maximum of "
                        + BookingManager.MAX_TICKETS_PER_USER + " tickets in total (you already have "
                        + alreadyBooked + " booked).");
                return;
            }
        }
        selected[r][c] = !selected[r][c];
        colorSeat(r, c);
        updateSummary();
    }

    private void onBook() {
        if (currentUser == null) {
            warn("Please log in first.");
            return;
        }
        Movie m = currentMovie();
        if (m == null) {
            warn("Please select a movie first.");
            return;
        }
        ArrayList<String> seats = selectedSeats();
        if (seats.isEmpty()) {
            warn("Please select at least one seat.");
            return;
        }

        Booking b = bookingManager.bookTickets(currentUser.getUsername(), m, seats);
        if (b == null) {
            warn(bookingManager.getLastError());
            refreshSeats();
            movieList.repaint();
            return;
        }
        clearSelection();
        movieList.repaint();
        refreshSeats();
        refreshUserBookings();

        String details = String.format("Booking ID: %s%nMovie: %s (%s)%nSeats: %s%nTotal: %.2f BDT",
                b.getBookingId(), m.getName(), m.getShowTime(), String.join(", ", b.getSeats()), b.getTotalPrice());
        if (Ui.dialog(this, "Booking Confirmed", details, Ui.FREE, "Save E-Ticket", "Done") == 0) {
            saveTicket(b);
        }
    }

    private void onDownloadSelected() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            warn("Please select one of your bookings from the table first.");
            return;
        }
        String id = (String) userTableModel.getValueAt(row, 0);
        for (Booking b : bookingManager.getBookingsByCustomer(currentUser.getUsername())) {
            if (b.getBookingId().equals(id)) {
                saveTicket(b);
                return;
            }
        }
        warn("Booking not found.");
    }

    /** Renders the booking as a PNG e-ticket and lets the user choose where to save it. */
    private void saveTicket(Booking b) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save e-ticket");
        fc.setFileFilter(new FileNameExtensionFilter("PNG image (*.png)", "png"));
        fc.setSelectedFile(new File("Ticket_" + b.getBookingId() + ".png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".png")) f = new File(f.getParentFile(), f.getName() + ".png");
        if (f.exists() && !confirm("Replace file?", f.getName() + " already exists. Replace it?")) return;
        try {
            ImageIO.write(TicketRenderer.render(b, currentUser.getFullName()), "png", f);
            info("E-ticket saved", "Saved to:\n" + f.getAbsolutePath());
        } catch (IOException ex) {
            warn("Could not save the ticket: " + ex.getMessage());
        }
    }

    private void onUserCancel() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            warn("Please select one of your bookings from the table first.");
            return;
        }
        String id = (String) userTableModel.getValueAt(row, 0);
        if (!confirm("Confirm cancellation", "Cancel booking " + id + "?")) return;
        if (bookingManager.cancelBookingForUser(id, currentUser.getUsername())) {
            info("Cancelled", "Booking " + id + " cancelled. Seats are available again.");
            refreshUserBookings();
            movieList.repaint();
            refreshSeats();
        } else {
            warn("Booking not found.");
        }
    }

    private void onAdminCancel() {
        int row = adminTable.getSelectedRow();
        if (row < 0) {
            warn("Please select a user's booking row from the table first.");
            return;
        }
        String id = (String) adminTableModel.getValueAt(row, 0);
        String user = (String) adminTableModel.getValueAt(row, 1);
        if (!confirm("Confirm admin cancellation", "Cancel booking " + id + " for user '" + user + "'?")) return;
        if (bookingManager.cancelBooking(id)) {
            info("Cancelled", "Booking " + id + " (user: " + user + ") has been cancelled and seats released.");
            refreshAdminTable();
            movieList.repaint();
        } else {
            warn("Booking not found.");
        }
    }

    // ================= Entry point =================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MovieBookingGUI().setVisible(true);
        });
    }
}
