/**
 * HotelReservationGUI.java
 * Full Swing GUI for the Hotel Reservation System.
 * CodeAlpha Internship — Task 4: Hotel Reservation System (GUI)
 *
 * Panels / Tabs:
 *  1. Dashboard   — live stats, room availability pie
 *  2. Search      — find rooms by dates + category
 *  3. Book        — reservation form
 *  4. My Booking  — look up + receipt
 *  5. Manage      — all bookings table (staff view), check-in/out, payment, cancel
 *  6. Rooms       — room status grid
 */

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class HotelReservationGUI extends JFrame {

    // ── Colours ──────────────────────────────────────────────────────────────
    private static final Color C_BG          = new Color(15,  20,  30);
    private static final Color C_CARD        = new Color(24,  30,  44);
    private static final Color C_CARD2       = new Color(30,  38,  55);
    private static final Color C_ACCENT      = new Color(234,179, 8);    // gold
    private static final Color C_ACCENT2     = new Color(59, 130,246);   // blue
    private static final Color C_GREEN       = new Color(34, 197, 94);
    private static final Color C_RED         = new Color(239, 68, 68);
    private static final Color C_TEXT        = new Color(230,232,238);
    private static final Color C_TEXT_DIM    = new Color(140,148,165);
    private static final Color C_BORDER      = new Color(45,  55, 72);
    private static final Color C_TAB_SEL     = new Color(234,179, 8);
    private static final Color C_INPUT_BG    = new Color(20,  26, 40);

    private static final Font F_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font F_HEADING = new Font("Segoe UI", Font.BOLD,  15);
    private static final Font F_LABEL   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font F_BOLD    = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font F_INPUT   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font F_TABLE   = new Font("Segoe UI", Font.PLAIN, 12);

    private static final DateTimeFormatter D_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ── Data ──────────────────────────────────────────────────────────────────
    private final List<Room>        rooms        = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private int bookingCounter = 1001;
    private static final String BOOKINGS_FILE = "hotel_bookings.csv";

    // ── Components (fields we need across methods) ────────────────────────────
    private JPanel dashPanel, searchPanel, bookPanel, myBookPanel, managePanel, roomsPanel;
    private JLabel statAvailLbl, statOccLbl, statRevLbl, statBookLbl;
    private DefaultTableModel manageTableModel;
    private JTable manageTable;

    // ── Constructor ───────────────────────────────────────────────────────────
    public HotelReservationGUI() {
        initRooms();
        loadBookings();
        buildUI();
        refreshDashboard();
        setVisible(true);
    }

    // ── Hotel Init ────────────────────────────────────────────────────────────
    private void initRooms() {
        for (int i = 101; i <= 110; i++) rooms.add(new Room(i, Room.Category.STANDARD, 1, 2, 79.99));
        for (int i = 201; i <= 208; i++) rooms.add(new Room(i, Room.Category.DELUXE,   2, 3,149.99));
        for (int i = 301; i <= 305; i++) rooms.add(new Room(i, Room.Category.SUITE,    3, 4,299.99));
        rooms.get(2).setStatus(Room.Status.MAINTENANCE); // room 103 in maintenance
    }

    // ── UI Builder ────────────────────────────────────────────────────────────
    private void buildUI() {
        setTitle("🏨  Grand CodeAlpha Hotel — Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout());

        // Header
        add(buildHeader(), BorderLayout.NORTH);

        // Side nav + content
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(C_BG);
        body.add(buildSideNav(), BorderLayout.WEST);

        // Content cards
        JPanel content = new JPanel(new CardLayout());
        content.setBackground(C_BG);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        dashPanel   = buildDashboard();
        searchPanel = buildSearchPanel();
        bookPanel   = buildBookPanel();
        myBookPanel = buildMyBookingPanel();
        managePanel = buildManagePanel();
        roomsPanel  = buildRoomsPanel();

        content.add(dashPanel,   "dashboard");
        content.add(searchPanel, "search");
        content.add(bookPanel,   "book");
        content.add(myBookPanel, "mybooking");
        content.add(managePanel, "manage");
        content.add(roomsPanel,  "rooms");

        body.add(content, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        // Status bar
        add(buildStatusBar(), BorderLayout.SOUTH);

        // Wire nav buttons to card layout
        wireSideNav(content);

        // Window closing — save
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { saveBookings(); }
        });
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(C_CARD);
        h.setPreferredSize(new Dimension(0, 60));
        h.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel title = new JLabel("🏨  GRAND CODEALPHA HOTEL");
        title.setFont(F_TITLE);
        title.setForeground(C_ACCENT);
        h.add(title, BorderLayout.WEST);

        JLabel sub = new JLabel("Hotel Reservation & Management System  •  CodeAlpha Internship");
        sub.setFont(F_SMALL);
        sub.setForeground(C_TEXT_DIM);
        h.add(sub, BorderLayout.EAST);

        return h;
    }

    // ── Side Nav ──────────────────────────────────────────────────────────────
    private final List<JButton> navBtns = new ArrayList<>();

    private JPanel buildSideNav() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(C_CARD);
        nav.setPreferredSize(new Dimension(190, 0));
        nav.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        String[][] items = {
            {"📊", "Dashboard"},
            {"🔍", "Search Rooms"},
            {"📅", "Book a Room"},
            {"🎫", "My Booking"},
            {"🗂", "Manage Bookings"},
            {"🏠", "Room Status"}
        };
        for (String[] item : items) {
            JButton btn = makeNavBtn(item[0] + "  " + item[1]);
            navBtns.add(btn);
            nav.add(btn);
            nav.add(Box.createVerticalStrut(2));
        }
        navBtns.get(0).setBackground(C_CARD2); // dashboard selected by default

        nav.add(Box.createVerticalGlue());

        JButton saveBtn = makeNavBtn("💾  Save & Exit");
        saveBtn.setForeground(new Color(255, 160, 160));
        saveBtn.addActionListener(e -> { saveBookings(); System.exit(0); });
        nav.add(saveBtn);

        return nav;
    }

    private JButton makeNavBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(F_LABEL);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setForeground(C_TEXT_DIM);
        b.setBackground(C_CARD);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!b.getBackground().equals(C_CARD2)) b.setBackground(new Color(32,40,58));
            }
            public void mouseExited(MouseEvent e) {
                if (!b.getBackground().equals(C_CARD2)) b.setBackground(C_CARD);
            }
        });
        return b;
    }

    private void wireSideNav(JPanel content) {
        String[] keys = {"dashboard","search","book","mybooking","manage","rooms"};
        CardLayout cl = (CardLayout) content.getLayout();
        for (int i = 0; i < navBtns.size(); i++) {
            final int idx = i;
            navBtns.get(i).addActionListener(e -> {
                cl.show(content, keys[idx]);
                navBtns.forEach(b -> b.setBackground(C_CARD));
                navBtns.get(idx).setBackground(C_CARD2);
                navBtns.get(idx).setForeground(C_ACCENT);
                navBtns.forEach(b -> { if (b != navBtns.get(idx)) b.setForeground(C_TEXT_DIM); });
                if (idx == 0) refreshDashboard();
                if (idx == 4) refreshManageTable();
                if (idx == 5) refreshRoomsPanel();
            });
        }
    }

    // ── Status Bar ────────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bar.setBackground(C_CARD);
        JLabel lbl = new JLabel("Grand CodeAlpha Hotel  •  23 Rooms  •  3 Categories  •  © CodeAlpha");
        lbl.setFont(F_SMALL);
        lbl.setForeground(C_TEXT_DIM);
        bar.add(lbl);
        return bar;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PANEL 1: DASHBOARD
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel buildDashboard() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(C_BG);

        JLabel title = sectionTitle("📊  Dashboard");
        p.add(title, BorderLayout.NORTH);

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        statAvailLbl = new JLabel("–");
        statOccLbl   = new JLabel("–");
        statRevLbl   = new JLabel("–");
        statBookLbl  = new JLabel("–");
        stats.add(statCard("🟢 Available Rooms",  statAvailLbl, C_GREEN));
        stats.add(statCard("🔴 Occupied Rooms",   statOccLbl,   C_RED));
        stats.add(statCard("💰 Revenue Collected",statRevLbl,   C_ACCENT));
        stats.add(statCard("📋 Total Bookings",   statBookLbl,  C_ACCENT2));

        // Centre: pie chart + room category table
        JPanel centre = new JPanel(new GridLayout(1, 2, 16, 0));
        centre.setOpaque(false);
        centre.add(buildPiePanel());
        centre.add(buildCategoryTable());

        p.add(stats,  BorderLayout.NORTH);
        p.add(centre, BorderLayout.CENTER);
        return p;
    }

    private JPanel statCard(String label, JLabel valueLbl, Color accent) {
        JPanel c = roundCard();
        c.setLayout(new BorderLayout(0, 6));
        c.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel lbl = new JLabel(label);
        lbl.setFont(F_SMALL);
        lbl.setForeground(C_TEXT_DIM);

        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(accent);
        valueLbl.setHorizontalAlignment(SwingConstants.LEFT);

        c.add(lbl,      BorderLayout.NORTH);
        c.add(valueLbl, BorderLayout.CENTER);
        return c;
    }

    /** Simple custom pie chart drawn in a panel */
    private JPanel buildPiePanel() {
        JPanel card = roundCard();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JLabel title = new JLabel("Room Availability", SwingConstants.CENTER);
        title.setFont(F_HEADING);
        title.setForeground(C_TEXT);
        card.add(title, BorderLayout.NORTH);

        JPanel pie = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                long avail = rooms.stream().filter(Room::isAvailable).count();
                long occ   = rooms.stream().filter(r -> r.getStatus()==Room.Status.OCCUPIED).count();
                long maint = rooms.stream().filter(r -> r.getStatus()==Room.Status.MAINTENANCE).count();
                long total = rooms.size();
                if (total == 0) return;

                int cx = getWidth()/2, cy = getHeight()/2;
                int r  = Math.min(cx,cy) - 20;

                Color[] colours = {C_GREEN, C_RED, C_ACCENT};
                long[]  vals    = {avail, occ, maint};
                String[] labels = {"Available","Occupied","Maint."};

                double start = -90;
                for (int i = 0; i < vals.length; i++) {
                    double arc = 360.0 * vals[i] / total;
                    g2.setColor(colours[i]);
                    g2.fill(new Arc2D.Double(cx-r, cy-r, 2*r, 2*r, start, arc, Arc2D.PIE));
                    // Label
                    double mid = Math.toRadians(start + arc/2);
                    int lx = cx + (int)((r*0.65)*Math.cos(mid));
                    int ly = cy + (int)((r*0.65)*Math.sin(mid));
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g2.drawString(vals[i]+"%", lx-12, ly+4);
                    start += arc;
                }

                // Legend
                int legendY = cy + r + 16;
                int legendX = cx - 90;
                for (int i = 0; i < 3; i++) {
                    g2.setColor(colours[i]);
                    g2.fillRoundRect(legendX + i*68, legendY, 12, 12, 4, 4);
                    g2.setColor(C_TEXT);
                    g2.setFont(F_SMALL);
                    g2.drawString(labels[i], legendX + i*68 + 16, legendY + 10);
                }
                g2.dispose();
            }
        };
        pie.setOpaque(false);
        card.add(pie, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCategoryTable() {
        JPanel card = roundCard();
        card.setLayout(new BorderLayout(0,8));
        card.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JLabel title = new JLabel("Room Categories", SwingConstants.LEFT);
        title.setFont(F_HEADING);
        title.setForeground(C_TEXT);
        card.add(title, BorderLayout.NORTH);

        String[] cols = {"Category","Rooms","Price/Night","Available"};
        Object[][] data = {
            {"Standard","10","$79.99", countAvail(Room.Category.STANDARD)},
            {"Deluxe",  "8", "$149.99",countAvail(Room.Category.DELUXE)},
            {"Suite",   "5", "$299.99",countAvail(Room.Category.SUITE)},
        };

        JTable tbl = styledTable(data, cols);
        JScrollPane sp = new JScrollPane(tbl);
        styleScrollPane(sp);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void refreshDashboard() {
        long avail = rooms.stream().filter(Room::isAvailable).count();
        long occ   = rooms.stream().filter(r -> r.getStatus()==Room.Status.OCCUPIED).count();
        double rev = reservations.stream()
                .filter(r -> r.isPaymentPaid() && r.getStatus()!=Reservation.Status.CANCELLED)
                .mapToDouble(Reservation::getGrandTotal).sum();
        statAvailLbl.setText(String.valueOf(avail));
        statOccLbl  .setText(String.valueOf(occ));
        statRevLbl  .setText("$" + String.format("%.0f", rev));
        statBookLbl .setText(String.valueOf(reservations.size()));
        dashPanel.repaint();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PANEL 2: SEARCH ROOMS
    // ─────────────────────────────────────────────────────────────────────────
    private JTextField srchCheckIn, srchCheckOut;
    private JComboBox<String> srchCategory;
    private DefaultTableModel srchTableModel;

    private JPanel buildSearchPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(C_BG);
        p.add(sectionTitle("🔍  Search Available Rooms"), BorderLayout.NORTH);

        // Search form card
        JPanel form = roundCard();
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 14));
        form.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        srchCheckIn  = styledField("dd/MM/yyyy", 10);
        srchCheckOut = styledField("dd/MM/yyyy", 10);
        srchCategory = styledCombo(new String[]{"All Categories","Standard","Deluxe","Suite"});

        form.add(label("Check-In:")); form.add(srchCheckIn);
        form.add(label("Check-Out:")); form.add(srchCheckOut);
        form.add(label("Category:")); form.add(srchCategory);

        JButton searchBtn = accentButton("🔍  Search");
        searchBtn.addActionListener(e -> doSearch());
        form.add(searchBtn);

        // Results table
        String[] cols = {"Room #","Floor","Category","Capacity","Price/Night","Status"};
        srchTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = styledTable(srchTableModel);
        JScrollPane sp = new JScrollPane(tbl);
        styleScrollPane(sp);

        // Book from search
        JButton bookFromSearch = accentButton("📅  Book Selected Room");
        bookFromSearch.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) { showMsg("Please select a room to book."); return; }
            String roomNo = srchTableModel.getValueAt(row, 0).toString();
            // Switch to book panel and pre-fill room
            navBtns.get(2).doClick();
            bookRoomField.setText(roomNo);
            if (!srchCheckIn.getText().isBlank())  bookCheckIn.setText(srchCheckIn.getText());
            if (!srchCheckOut.getText().isBlank()) bookCheckOut.setText(srchCheckOut.getText());
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bottom.setOpaque(false);
        bottom.add(bookFromSearch);

        JPanel centre = new JPanel(new BorderLayout(0,8));
        centre.setOpaque(false);
        centre.add(form, BorderLayout.NORTH);
        centre.add(sp,   BorderLayout.CENTER);
        centre.add(bottom, BorderLayout.SOUTH);

        p.add(centre, BorderLayout.CENTER);
        return p;
    }

    private void doSearch() {
        LocalDate ci = parseDate(srchCheckIn.getText());
        LocalDate co = parseDate(srchCheckOut.getText());
        if (ci == null || co == null) { showMsg("Please enter valid dates (dd/MM/yyyy)."); return; }
        if (!co.isAfter(ci))          { showMsg("Check-out must be after check-in."); return; }

        String catStr = (String) srchCategory.getSelectedItem();
        Room.Category cat = switch (catStr) {
            case "Standard" -> Room.Category.STANDARD;
            case "Deluxe"   -> Room.Category.DELUXE;
            case "Suite"    -> Room.Category.SUITE;
            default         -> null;
        };

        List<Room> avail = getAvailableRooms(ci, co, cat);
        srchTableModel.setRowCount(0);
        for (Room r : avail)
            srchTableModel.addRow(new Object[]{r.getRoomNumber(), r.getFloorNumber(),
                    r.getCategory(), r.getCapacity()+" guests",
                    "$"+String.format("%.2f",r.getPricePerNight()), r.getStatus()});

        if (avail.isEmpty()) showMsg("No rooms available for the selected criteria.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PANEL 3: BOOK A ROOM
    // ─────────────────────────────────────────────────────────────────────────
    private JTextField bookName, bookEmail, bookPhone, bookGuests, bookCheckIn, bookCheckOut, bookRoomField;
    private JComboBox<String> bookCategory;
    private JTextArea bookReceiptArea;

    private JPanel buildBookPanel() {
        JPanel p = new JPanel(new BorderLayout(16, 16));
        p.setBackground(C_BG);
        p.add(sectionTitle("📅  Make a Reservation"), BorderLayout.NORTH);

        // Form card
        JPanel form = roundCard();
        form.setLayout(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        bookName     = styledField("Full Name", 20);
        bookEmail    = styledField("Email Address", 20);
        bookPhone    = styledField("Phone Number", 15);
        bookGuests   = styledField("Number of Guests", 5);
        bookCheckIn  = styledField("dd/MM/yyyy", 10);
        bookCheckOut = styledField("dd/MM/yyyy", 10);
        bookCategory = styledCombo(new String[]{"Standard ($79.99/night)","Deluxe ($149.99/night)","Suite ($299.99/night)"});
        bookRoomField = styledField("Auto-assigned (or from Search)", 20);
        bookRoomField.setEditable(false);
        bookRoomField.setBackground(new Color(18,24,38));

        addFormRow(form, gc, 0, "👤  Guest Name:",    bookName);
        addFormRow(form, gc, 1, "📧  Email:",         bookEmail);
        addFormRow(form, gc, 2, "📱  Phone:",         bookPhone);
        addFormRow(form, gc, 3, "👥  Guests:",        bookGuests);
        addFormRow(form, gc, 4, "📅  Check-In:",      bookCheckIn);
        addFormRow(form, gc, 5, "📅  Check-Out:",     bookCheckOut);
        addFormRow(form, gc, 6, "🏠  Category:",      bookCategory);
        addFormRow(form, gc, 7, "🔑  Room:",          bookRoomField);

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        JButton findRoom  = secondaryButton("Find Room");
        JButton confirmBtn = accentButton("✔  Confirm Booking");
        JButton clearBtn  = secondaryButton("✖  Clear");
        btnRow.add(findRoom);
        btnRow.add(confirmBtn);
        btnRow.add(clearBtn);

        gc.gridx=0; gc.gridy=8; gc.gridwidth=2; gc.insets=new Insets(14,6,6,6);
        form.add(btnRow, gc);

        findRoom.addActionListener(e  -> autoFindRoom());
        confirmBtn.addActionListener(e -> confirmBooking());
        clearBtn.addActionListener(e  -> clearBookForm());

        // Receipt area
        bookReceiptArea = new JTextArea(12, 40);
        bookReceiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        bookReceiptArea.setEditable(false);
        bookReceiptArea.setBackground(C_INPUT_BG);
        bookReceiptArea.setForeground(C_TEXT);
        bookReceiptArea.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        JScrollPane rsp = new JScrollPane(bookReceiptArea);
        styleScrollPane(rsp);
        JPanel receiptCard = roundCard();
        receiptCard.setLayout(new BorderLayout());
        receiptCard.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        JLabel rcptTitle = new JLabel("  Booking Receipt");
        rcptTitle.setFont(F_HEADING); rcptTitle.setForeground(C_ACCENT);
        receiptCard.add(rcptTitle, BorderLayout.NORTH);
        receiptCard.add(rsp, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, form, receiptCard);
        split.setDividerLocation(420);
        split.setOpaque(false);
        split.setBackground(C_BG);
        split.setBorder(null);

        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private void addFormRow(JPanel form, GridBagConstraints gc, int row, String lbl, JComponent field) {
        gc.gridx=0; gc.gridy=row; gc.gridwidth=1; gc.weightx=0; gc.insets=new Insets(6,6,6,6);
        JLabel l = label(lbl);
        l.setPreferredSize(new Dimension(160,26));
        form.add(l, gc);
        gc.gridx=1; gc.weightx=1;
        form.add(field, gc);
        gc.weightx=0;
    }

    private void autoFindRoom() {
        LocalDate ci = parseDate(bookCheckIn.getText());
        LocalDate co = parseDate(bookCheckOut.getText());
        if (ci == null || co == null) { showMsg("Enter valid dates first."); return; }
        if (!co.isAfter(ci))          { showMsg("Check-out must be after check-in."); return; }

        Room.Category cat = switch (bookCategory.getSelectedIndex()) {
            case 1 -> Room.Category.DELUXE;
            case 2 -> Room.Category.SUITE;
            default -> Room.Category.STANDARD;
        };
        int guests = 1;
        try { guests = Integer.parseInt(bookGuests.getText().trim()); } catch (NumberFormatException ignored){}

        final int g = guests;
        List<Room> avail = getAvailableRooms(ci, co, cat).stream()
                .filter(r -> r.getCapacity() >= g).collect(Collectors.toList());

        if (avail.isEmpty()) {
            bookRoomField.setText("No rooms available");
        } else {
            bookRoomField.setText(String.valueOf(avail.get(0).getRoomNumber()));
            showMsg("Found Room " + avail.get(0).getRoomNumber() + " — " + avail.get(0).getCategory());
        }
    }

    private void confirmBooking() {
        String name  = bookName.getText().trim();
        String email = bookEmail.getText().trim();
        String phone = bookPhone.getText().trim();
        String guestsTxt = bookGuests.getText().trim();
        LocalDate ci = parseDate(bookCheckIn.getText());
        LocalDate co = parseDate(bookCheckOut.getText());

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) { showMsg("Please fill in all guest details."); return; }
        if (ci == null || co == null) { showMsg("Enter valid dates (dd/MM/yyyy)."); return; }
        if (!co.isAfter(ci))          { showMsg("Check-out must be after check-in."); return; }

        int guests = 1;
        try { guests = Integer.parseInt(guestsTxt); } catch (NumberFormatException e) { showMsg("Enter a valid guest count."); return; }

        // Find/verify room
        String roomTxt = bookRoomField.getText().trim();
        Room selectedRoom = null;
        if (!roomTxt.isEmpty() && !roomTxt.startsWith("No") && !roomTxt.startsWith("Auto")) {
            try {
                int rn = Integer.parseInt(roomTxt);
                selectedRoom = rooms.stream().filter(r -> r.getRoomNumber()==rn).findFirst().orElse(null);
            } catch (NumberFormatException ignored){}
        }
        if (selectedRoom == null) {
            // Auto-find
            Room.Category cat = switch (bookCategory.getSelectedIndex()) {
                case 1 -> Room.Category.DELUXE;
                case 2 -> Room.Category.SUITE;
                default -> Room.Category.STANDARD;
            };
            final int g = guests;
            List<Room> avail = getAvailableRooms(ci, co, cat).stream()
                    .filter(r -> r.getCapacity() >= g).collect(Collectors.toList());
            if (avail.isEmpty()) { showMsg("No rooms available for selected criteria."); return; }
            selectedRoom = avail.get(0);
        }
        // Check still available
        List<Room> avail2 = getAvailableRooms(ci, co, null);
        final Room finalRoom = selectedRoom;
        if (avail2.stream().noneMatch(r -> r.getRoomNumber()==finalRoom.getRoomNumber())) {
            showMsg("Room " + finalRoom.getRoomNumber() + " is no longer available."); return;
        }

        // Create booking
        String id = "BK" + (bookingCounter++);
        Reservation res = new Reservation(id, name, email, phone, selectedRoom, ci, co, guests);
        selectedRoom.setStatus(Room.Status.OCCUPIED);
        reservations.add(res);

        // Show receipt in text area
        bookReceiptArea.setText(buildReceiptText(res));

        // Payment dialog
        String[] options = {"Pay Now (Full)", "Pay Later"};
        int choice = JOptionPane.showOptionDialog(this,
                "Booking confirmed!\nBooking ID: " + id + "\nTotal: $" + String.format("%.2f", res.getGrandTotal()),
                "Booking Confirmed",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);
        if (choice == 0) {
            res.setPaymentPaid(true);
            bookReceiptArea.setText(buildReceiptText(res));
            showMsg("Payment of $" + String.format("%.2f", res.getGrandTotal()) + " received. Thank you!");
        }

        refreshDashboard();
        refreshManageTable();
    }

    private void clearBookForm() {
        bookName.setText(""); bookEmail.setText(""); bookPhone.setText("");
        bookGuests.setText(""); bookCheckIn.setText(""); bookCheckOut.setText("");
        bookRoomField.setText(""); bookReceiptArea.setText("");
        bookCategory.setSelectedIndex(0);
    }

    private String buildReceiptText(Reservation r) {
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════════\n");
        sb.append("   GRAND CODEALPHA HOTEL\n");
        sb.append("   BOOKING CONFIRMATION\n");
        sb.append("══════════════════════════════════════\n");
        sb.append(String.format("  Booking ID   : %s%n", r.getBookingId()));
        sb.append(String.format("  Guest        : %s%n", r.getGuestName()));
        sb.append(String.format("  Email        : %s%n", r.getGuestEmail()));
        sb.append(String.format("  Phone        : %s%n", r.getGuestPhone()));
        sb.append("──────────────────────────────────────\n");
        sb.append(String.format("  Room         : %d (%s)%n", r.getRoom().getRoomNumber(), r.getRoom().getCategory()));
        sb.append(String.format("  Guests       : %d%n",       r.getNumberOfGuests()));
        sb.append(String.format("  Check-In     : %s%n",       r.getCheckIn().format(D_FMT)));
        sb.append(String.format("  Check-Out    : %s%n",       r.getCheckOut().format(D_FMT)));
        sb.append(String.format("  Nights       : %d%n",       r.getNights()));
        sb.append("──────────────────────────────────────\n");
        sb.append(String.format("  Rate/Night   : $%.2f%n",    r.getRoom().getPricePerNight()));
        sb.append(String.format("  Sub-Total    : $%.2f%n",    r.getTotalAmount()));
        sb.append(String.format("  Tax (10%%)   : $%.2f%n",    r.getTaxAmount()));
        sb.append(String.format("  GRAND TOTAL  : $%.2f%n",    r.getGrandTotal()));
        sb.append("──────────────────────────────────────\n");
        sb.append(String.format("  Status       : %s%n",       r.getStatus()));
        sb.append(String.format("  Payment      : %s%n",       r.isPaymentPaid() ? "PAID ✔" : "PENDING"));
        sb.append("══════════════════════════════════════\n");
        return sb.toString();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PANEL 4: MY BOOKING
    // ─────────────────────────────────────────────────────────────────────────
    private JTextField myBkIdField;
    private JTextArea myBkReceiptArea;

    private JPanel buildMyBookingPanel() {
        JPanel p = new JPanel(new BorderLayout(0,16));
        p.setBackground(C_BG);
        p.add(sectionTitle("🎫  View My Booking"), BorderLayout.NORTH);

        JPanel form = roundCard();
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 16));
        myBkIdField = styledField("e.g. BK1001", 16);
        JButton lookupBtn = accentButton("🔍  Lookup");
        lookupBtn.addActionListener(e -> lookupBooking());
        form.add(label("Booking ID:")); form.add(myBkIdField); form.add(lookupBtn);

        myBkReceiptArea = new JTextArea();
        myBkReceiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        myBkReceiptArea.setEditable(false);
        myBkReceiptArea.setBackground(C_INPUT_BG);
        myBkReceiptArea.setForeground(C_TEXT);
        myBkReceiptArea.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        JScrollPane sp = new JScrollPane(myBkReceiptArea);
        styleScrollPane(sp);

        p.add(form, BorderLayout.NORTH);
        p.add(sp,   BorderLayout.CENTER);
        return p;
    }

    private void lookupBooking() {
        String id = myBkIdField.getText().trim().toUpperCase();
        Reservation res = findReservation(id);
        if (res == null) { myBkReceiptArea.setText("  ⚠  Booking not found: " + id); return; }
        myBkReceiptArea.setText(buildReceiptText(res));
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PANEL 5: MANAGE BOOKINGS
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel buildManagePanel() {
        JPanel p = new JPanel(new BorderLayout(0,12));
        p.setBackground(C_BG);
        p.add(sectionTitle("🗂  Manage Bookings"), BorderLayout.NORTH);

        String[] cols = {"Booking ID","Guest","Room","Category","Check-In","Check-Out","Total","Status","Paid"};
        manageTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        manageTable = styledTable(manageTableModel);
        manageTable.setRowHeight(26);
        // Colour rows by status
        manageTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = manageTableModel.getValueAt(row, 7).toString();
                setBackground(sel ? C_ACCENT2 : switch(status) {
                    case "CANCELLED"   -> new Color(60,25,25);
                    case "CHECKED_IN"  -> new Color(20,50,30);
                    case "CHECKED_OUT" -> new Color(25,30,50);
                    default            -> C_CARD;
                });
                setForeground(C_TEXT);
                setBorder(BorderFactory.createEmptyBorder(0,6,0,6));
                return this;
            }
        });
        JScrollPane sp = new JScrollPane(manageTable);
        styleScrollPane(sp);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        actions.setOpaque(false);
        JButton checkInBtn  = accentButton("✅ Check-In");
        JButton checkOutBtn = accentButton("🚪 Check-Out");
        JButton payBtn      = secondaryButton("💳 Pay");
        JButton cancelBtn   = new JButton("❌ Cancel");
        styleRedButton(cancelBtn);
        JButton refreshBtn  = secondaryButton("🔄 Refresh");

        checkInBtn .addActionListener(e -> doCheckIn());
        checkOutBtn.addActionListener(e -> doCheckOut());
        payBtn     .addActionListener(e -> doPay());
        cancelBtn  .addActionListener(e -> doCancel());
        refreshBtn .addActionListener(e -> refreshManageTable());

        actions.add(checkInBtn); actions.add(checkOutBtn);
        actions.add(payBtn); actions.add(cancelBtn); actions.add(refreshBtn);

        p.add(sp,      BorderLayout.CENTER);
        p.add(actions, BorderLayout.SOUTH);
        refreshManageTable();
        return p;
    }

    private void refreshManageTable() {
        manageTableModel.setRowCount(0);
        for (Reservation r : reservations) {
            manageTableModel.addRow(new Object[]{
                    r.getBookingId(), r.getGuestName(),
                    r.getRoom().getRoomNumber(), r.getRoom().getCategory(),
                    r.getCheckIn().format(D_FMT), r.getCheckOut().format(D_FMT),
                    "$"+String.format("%.2f",r.getGrandTotal()),
                    r.getStatus().toString(), r.isPaymentPaid() ? "✔ Paid" : "⏳ Pending"
            });
        }
    }

    private Reservation getSelectedReservation() {
        int row = manageTable.getSelectedRow();
        if (row < 0) { showMsg("Please select a booking first."); return null; }
        String id = manageTableModel.getValueAt(row, 0).toString();
        return findReservation(id);
    }

    private void doCheckIn() {
        Reservation r = getSelectedReservation();
        if (r == null) return;
        if (r.getStatus() != Reservation.Status.CONFIRMED) { showMsg("Only CONFIRMED bookings can check in. Current: " + r.getStatus()); return; }
        r.setStatus(Reservation.Status.CHECKED_IN);
        refreshManageTable(); refreshDashboard();
        showMsg("✅  Guest '" + r.getGuestName() + "' checked in to Room " + r.getRoom().getRoomNumber());
    }

    private void doCheckOut() {
        Reservation r = getSelectedReservation();
        if (r == null) return;
        if (r.getStatus() != Reservation.Status.CHECKED_IN) { showMsg("Guest is not currently checked in."); return; }
        if (!r.isPaymentPaid()) {
            String[] opts = {"Pay & Check-Out","Cancel"};
            int ch = JOptionPane.showOptionDialog(this,
                    "Outstanding balance: $" + String.format("%.2f", r.getGrandTotal()) + "\nProcess payment?",
                    "Payment Required", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, opts, opts[0]);
            if (ch != 0) return;
            r.setPaymentPaid(true);
        }
        r.setStatus(Reservation.Status.CHECKED_OUT);
        r.getRoom().setStatus(Room.Status.AVAILABLE);
        refreshManageTable(); refreshDashboard();
        showMsg("🚪  Guest '" + r.getGuestName() + "' checked out. Thank you!");
    }

    private void doPay() {
        Reservation r = getSelectedReservation();
        if (r == null) return;
        if (r.isPaymentPaid()) { showMsg("Payment already completed."); return; }
        if (r.getStatus() == Reservation.Status.CANCELLED) { showMsg("Cannot pay a cancelled booking."); return; }
        String[] methods = {"Credit Card","Debit Card","Cash","Online Transfer"};
        String method = (String) JOptionPane.showInputDialog(this,
                "Amount Due: $" + String.format("%.2f", r.getGrandTotal()) + "\nSelect payment method:",
                "Process Payment", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (method == null) return;
        r.setPaymentPaid(true);
        refreshManageTable(); refreshDashboard();
        showMsg("💳  Payment of $" + String.format("%.2f", r.getGrandTotal()) + " via " + method + " — received!");
    }

    private void doCancel() {
        Reservation r = getSelectedReservation();
        if (r == null) return;
        if (r.getStatus() == Reservation.Status.CANCELLED) { showMsg("Already cancelled."); return; }
        if (r.getStatus() == Reservation.Status.CHECKED_IN) { showMsg("Cannot cancel an active check-in."); return; }
        int ch = JOptionPane.showConfirmDialog(this,
                "Cancel booking " + r.getBookingId() + " for " + r.getGuestName() + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (ch != JOptionPane.YES_OPTION) return;
        r.setStatus(Reservation.Status.CANCELLED);
        r.getRoom().setStatus(Room.Status.AVAILABLE);
        double refund = r.isPaymentPaid() ? r.getGrandTotal()*0.8 : 0;
        refreshManageTable(); refreshDashboard();
        String msg = "Booking cancelled.";
        if (refund > 0) msg += "\nRefund of $" + String.format("%.2f",refund) + " (80% policy) will be processed.";
        showMsg(msg);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PANEL 6: ROOM STATUS
    // ─────────────────────────────────────────────────────────────────────────
    private JPanel roomsGrid;

    private JPanel buildRoomsPanel() {
        JPanel p = new JPanel(new BorderLayout(0,12));
        p.setBackground(C_BG);
        p.add(sectionTitle("🏠  Room Status Map"), BorderLayout.NORTH);

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        legend.setOpaque(false);
        legend.add(legendItem(C_GREEN, "Available"));
        legend.add(legendItem(C_RED,   "Occupied"));
        legend.add(legendItem(C_ACCENT,"Maintenance"));
        p.add(legend, BorderLayout.SOUTH);

        roomsGrid = new JPanel(new GridLayout(0, 5, 10, 10));
        roomsGrid.setOpaque(false);
        roomsGrid.setBorder(BorderFactory.createEmptyBorder(8,0,8,0));

        JScrollPane sp = new JScrollPane(roomsGrid);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        p.add(sp, BorderLayout.CENTER);

        refreshRoomsPanel();
        return p;
    }

    private void refreshRoomsPanel() {
        if (roomsGrid == null) return;
        roomsGrid.removeAll();
        // Sort by room number
        List<Room> sorted = rooms.stream()
                .sorted(Comparator.comparingInt(Room::getRoomNumber))
                .collect(Collectors.toList());

        for (Room r : sorted) {
            Color bg = switch(r.getStatus()) {
                case AVAILABLE   -> new Color(20,50,30);
                case OCCUPIED    -> new Color(60,20,20);
                case MAINTENANCE -> new Color(55,45,10);
            };
            Color fg = switch(r.getStatus()) {
                case AVAILABLE   -> C_GREEN;
                case OCCUPIED    -> C_RED;
                case MAINTENANCE -> C_ACCENT;
            };
            String icon = switch(r.getStatus()) {
                case AVAILABLE   -> "🟢";
                case OCCUPIED    -> "🔴";
                case MAINTENANCE -> "🟡";
            };

            JPanel card = new JPanel(new GridLayout(4,1,0,2));
            card.setBackground(bg);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(fg.darker(), 1, true),
                    BorderFactory.createEmptyBorder(8,8,8,8)));

            JLabel numLbl = new JLabel(icon + " Room " + r.getRoomNumber(), SwingConstants.CENTER);
            numLbl.setFont(F_BOLD); numLbl.setForeground(fg);

            JLabel catLbl = new JLabel(r.getCategory().toString(), SwingConstants.CENTER);
            catLbl.setFont(F_SMALL); catLbl.setForeground(C_TEXT_DIM);

            JLabel priceLbl = new JLabel("$"+String.format("%.0f",r.getPricePerNight())+"/night", SwingConstants.CENTER);
            priceLbl.setFont(F_SMALL); priceLbl.setForeground(C_TEXT_DIM);

            JLabel statusLbl = new JLabel(r.getStatus().toString(), SwingConstants.CENTER);
            statusLbl.setFont(new Font("Segoe UI",Font.BOLD,10)); statusLbl.setForeground(fg);

            card.add(numLbl); card.add(catLbl); card.add(priceLbl); card.add(statusLbl);
            roomsGrid.add(card);
        }
        roomsGrid.revalidate();
        roomsGrid.repaint();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    private List<Room> getAvailableRooms(LocalDate ci, LocalDate co, Room.Category cat) {
        Set<Integer> booked = reservations.stream()
                .filter(r -> r.getStatus() != Reservation.Status.CANCELLED)
                .filter(r -> r.getCheckIn().isBefore(co) && r.getCheckOut().isAfter(ci))
                .map(r -> r.getRoom().getRoomNumber()).collect(Collectors.toSet());
        return rooms.stream()
                .filter(r -> r.getStatus() != Room.Status.MAINTENANCE)
                .filter(r -> !booked.contains(r.getRoomNumber()))
                .filter(r -> cat == null || r.getCategory() == cat)
                .collect(Collectors.toList());
    }

    private Reservation findReservation(String id) {
        return reservations.stream()
                .filter(r -> r.getBookingId().equalsIgnoreCase(id))
                .findFirst().orElse(null);
    }

    private long countAvail(Room.Category cat) {
        return rooms.stream().filter(r -> r.getCategory()==cat && r.isAvailable()).count();
    }

    private LocalDate parseDate(String s) {
        try { return LocalDate.parse(s.trim(), D_FMT); }
        catch (DateTimeParseException e) { return null; }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PERSISTENCE
    // ─────────────────────────────────────────────────────────────────────────

    private void saveBookings() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            pw.println("bookingId,guestName,guestEmail,guestPhone,roomNumber,checkIn,checkOut,guests,status,paid");
            for (Reservation r : reservations) {
                pw.printf("%s,%s,%s,%s,%d,%s,%s,%d,%s,%b%n",
                        r.getBookingId(), r.getGuestName(), r.getGuestEmail(), r.getGuestPhone(),
                        r.getRoom().getRoomNumber(), r.getCheckIn(), r.getCheckOut(),
                        r.getNumberOfGuests(), r.getStatus(), r.isPaymentPaid());
            }
        } catch (IOException e) { System.err.println("Save failed: " + e.getMessage()); }
    }

    private void loadBookings() {
        File f = new File(BOOKINGS_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", 10);
                if (p.length < 10) continue;
                Room room = rooms.stream()
                        .filter(r -> r.getRoomNumber()==Integer.parseInt(p[4].trim()))
                        .findFirst().orElse(null);
                if (room == null) continue;
                Reservation res = new Reservation(
                        p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                        room, LocalDate.parse(p[5].trim()), LocalDate.parse(p[6].trim()),
                        Integer.parseInt(p[7].trim()));
                res.setStatus(Reservation.Status.valueOf(p[8].trim()));
                res.setPaymentPaid(Boolean.parseBoolean(p[9].trim()));
                reservations.add(res);
                try {
                    int n = Integer.parseInt(p[0].trim().replace("BK",""));
                    if (n >= bookingCounter) bookingCounter = n+1;
                } catch (NumberFormatException ignored) {}
            }
        } catch (Exception e) { System.err.println("Load failed: " + e.getMessage()); }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  SWING STYLE HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel roundCard() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_CARD);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 18));
        l.setForeground(C_TEXT);
        l.setBorder(BorderFactory.createEmptyBorder(0,0,8,0));
        return l;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(F_LABEL);
        l.setForeground(C_TEXT_DIM);
        return l;
    }

    private JTextField styledField(String placeholder, int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(F_INPUT);
        tf.setBackground(C_INPUT_BG);
        tf.setForeground(C_TEXT);
        tf.setCaretColor(C_TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6,10,6,10)));
        tf.putClientProperty("placeholder", placeholder);
        return tf;
    }

    private JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(F_INPUT);
        cb.setBackground(C_INPUT_BG);
        cb.setForeground(C_TEXT);
        ((JLabel)cb.getRenderer()).setBackground(C_INPUT_BG);
        return cb;
    }

    private JButton accentButton(String text) {
        JButton b = new JButton(text);
        b.setFont(F_BOLD);
        b.setBackground(C_ACCENT);
        b.setForeground(new Color(20,20,20));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,18,8,18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(C_ACCENT.darker()); }
            public void mouseExited (MouseEvent e) { b.setBackground(C_ACCENT); }
        });
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(F_BOLD);
        b.setBackground(C_CARD2);
        b.setForeground(C_TEXT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,18,8,18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(45,55,75)); }
            public void mouseExited (MouseEvent e) { b.setBackground(C_CARD2); }
        });
        return b;
    }

    private void styleRedButton(JButton b) {
        b.setFont(F_BOLD);
        b.setBackground(new Color(80,20,20));
        b.setForeground(C_RED);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,18,8,18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JTable styledTable(Object[][] data, String[] cols) {
        DefaultTableModel m = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        return styledTable(m);
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(F_TABLE);
        t.setBackground(C_CARD);
        t.setForeground(C_TEXT);
        t.setGridColor(C_BORDER);
        t.setRowHeight(24);
        t.setSelectionBackground(C_ACCENT2);
        t.setSelectionForeground(Color.WHITE);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setFont(F_BOLD);
        t.getTableHeader().setBackground(C_CARD2);
        t.getTableHeader().setForeground(C_ACCENT);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,C_BORDER));
        t.setFillsViewportHeight(true);
        return t;
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBackground(C_CARD);
        sp.getViewport().setBackground(C_CARD);
        sp.setBorder(BorderFactory.createLineBorder(C_BORDER,1,true));
        sp.getVerticalScrollBar().setBackground(C_CARD2);
    }

    private JPanel legendItem(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI",Font.PLAIN,16));
        dot.setForeground(color);
        JLabel lbl = new JLabel(text);
        lbl.setFont(F_LABEL); lbl.setForeground(C_TEXT_DIM);
        p.add(dot); p.add(lbl);
        return p;
    }

    private void showMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Hotel System", JOptionPane.INFORMATION_MESSAGE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MAIN
    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(HotelReservationGUI::new);
    }
}
