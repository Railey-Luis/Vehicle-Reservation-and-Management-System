import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class Main extends JFrame {

    private final SystemData store = new SystemData();
    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);
    private AuthAndDialogs.AuthPanel authPanel;

    // Image Cache for Vehicle Photos
    private final Map<String, ImageIcon> imageCache = new ConcurrentHashMap<>();
    private static final Map<String, String> CATEGORY_FALLBACKS = Map.of(
            "Sedan", "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=800&q=80",
            "SUV", "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=800&q=80",
            "Van", "https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&w=800&q=80",
            "L300/Truck", "https://images.unsplash.com/photo-1601584115197-04ecc0da31d7?auto=format&fit=crop&w=800&q=80",
            "Motorcycle", "https://images.unsplash.com/photo-1558981403-c5f9899a28bc?auto=format&fit=crop&w=800&q=80"
    );

    // Header & Tabs
    private JLabel userDisplayNameLabel;
    private JLabel userDisplayRoleLabel;
    private JTabbedPane mainTabs;
    private JPanel adminTabPanel;

    // Catalog Tab Components
    private JLabel statTotalLabel, statAvailableLabel, statReservedLabel, statMaintenanceLabel;
    private JTextField globalSearchField;
    private JComboBox<String> categoryFilterBox;
    private JComboBox<String> seaterFilterBox;
    private JComboBox<String> sortSelectBox;
    private JPanel fleetCardsGrid;
    private DefaultTableModel fleetTableModel;
    private JTable fleetTable;
    private CardLayout catalogViewLayout;
    private JPanel catalogViewContainer;
    private boolean isCardView = true;

    // Reservations Tab Components
    private JComboBox<String> reservationStatusFilterBox;
    private DefaultTableModel reservationsTableModel;
    private JTable reservationsTable;

    // Admin Tab Components
    private DefaultTableModel adminBookingsTableModel;
    private JTable adminBookingsTable;
    private DefaultTableModel adminFleetTableModel;
    private JTable adminFleetTable;

    public Main() {
        setTitle("V-Track - Philippine Vehicle Rental & Fleet Management System");
        setSize(1240, 820);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        AuthAndDialogs.SplashPanel splashPanel = new AuthAndDialogs.SplashPanel(() -> rootLayout.show(rootPanel, "AUTH"));
        authPanel = new AuthAndDialogs.AuthPanel(store, this::enterMainApp);

        rootPanel.add(splashPanel, "SPLASH");
        rootPanel.add(authPanel, "AUTH");
        rootPanel.add(buildMainAppPanel(), "APP");

        add(rootPanel);
        rootLayout.show(rootPanel, "SPLASH");
    }

    private void logout() {
        store.currentUser = null;
        authPanel.resetForm();
        rootLayout.show(rootPanel, "AUTH");
    }

    private void enterMainApp() {
        userDisplayNameLabel.setText(store.currentUser.name);
        userDisplayRoleLabel.setText(store.currentUser.role.toUpperCase());

        int adminTabIndex = mainTabs.indexOfComponent(adminTabPanel);
        if ("admin".equals(store.currentUser.role)) {
            if (adminTabIndex == -1) {
                mainTabs.addTab("Admin Dashboard", adminTabPanel);
            }
        } else {
            if (adminTabIndex != -1) {
                mainTabs.removeTabAt(adminTabIndex);
            }
        }

        refreshAllViews();
        mainTabs.setSelectedIndex(0);
        rootLayout.show(rootPanel, "APP");
    }

    private JPanel buildMainAppPanel() {
        JPanel appPanel = new JPanel(new BorderLayout());
        appPanel.setBackground(AuthAndDialogs.BG_DARK);

        // Modern Top Navigation Bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AuthAndDialogs.BG_CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AuthAndDialogs.BORDER_SUBTLE),
                new EmptyBorder(12, 24, 12, 24)
        ));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        AuthAndDialogs.RoundedPanel logo = new AuthAndDialogs.RoundedPanel(10, AuthAndDialogs.ACCENT_BLUE, null);
        logo.setPreferredSize(new Dimension(34, 34));
        logo.setLayout(new GridBagLayout());
        JLabel vtLbl = new JLabel("VT");
        vtLbl.setForeground(Color.WHITE);
        vtLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        logo.add(vtLbl);

        JLabel brandTitle = new JLabel("V-Track Fleet & Rental System");
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        brandTitle.setForeground(AuthAndDialogs.TEXT_WHITE);
        brandBox.add(logo);
        brandBox.add(brandTitle);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);

        AuthAndDialogs.RoundedPanel userBadge = new AuthAndDialogs.RoundedPanel(12, AuthAndDialogs.BG_INPUT, AuthAndDialogs.BORDER_SUBTLE);
        userBadge.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        userDisplayNameLabel = new JLabel("Guest User");
        userDisplayNameLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        userDisplayNameLabel.setForeground(AuthAndDialogs.TEXT_WHITE);

        userDisplayRoleLabel = new JLabel("CUSTOMER");
        userDisplayRoleLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        userDisplayRoleLabel.setForeground(AuthAndDialogs.STATUS_EMERALD);

        userBadge.add(userDisplayNameLabel);
        userBadge.add(new JLabel("•") {{ setForeground(AuthAndDialogs.TEXT_MUTED); }});
        userBadge.add(userDisplayRoleLabel);

        AuthAndDialogs.ModernButton logoutBtn = new AuthAndDialogs.ModernButton("Logout", AuthAndDialogs.STATUS_ROSE);
        logoutBtn.addActionListener(e -> logout());

        rightHeader.add(userBadge);
        rightHeader.add(logoutBtn);

        header.add(brandBox, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        mainTabs = new JTabbedPane();
        mainTabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        mainTabs.setBackground(AuthAndDialogs.BG_DARK);
        mainTabs.setForeground(AuthAndDialogs.TEXT_WHITE);

        mainTabs.addTab("Vehicle Fleet", buildCatalogTab());
        mainTabs.addTab("My Bookings & Authorization Papers", buildReservationsTab());
        adminTabPanel = buildAdminTab();

        appPanel.add(header, BorderLayout.NORTH);
        appPanel.add(mainTabs, BorderLayout.CENTER);
        return appPanel;
    }

    // ==================== TAB 1: VEHICLE CATALOG ====================

    private JPanel buildCatalogTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(AuthAndDialogs.BG_DARK);
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        statsGrid.setOpaque(false);
        statTotalLabel = new JLabel("0");
        statAvailableLabel = new JLabel("0");
        statReservedLabel = new JLabel("0");
        statMaintenanceLabel = new JLabel("0");

        statsGrid.add(AuthAndDialogs.createStatCard("Total Vehicles", statTotalLabel, new Color(96, 165, 250)));
        statsGrid.add(AuthAndDialogs.createStatCard("Available Now", statAvailableLabel, AuthAndDialogs.STATUS_EMERALD));
        statsGrid.add(AuthAndDialogs.createStatCard("Reserved / In Use", statReservedLabel, AuthAndDialogs.STATUS_AMBER));
        statsGrid.add(AuthAndDialogs.createStatCard("Under Maintenance", statMaintenanceLabel, AuthAndDialogs.STATUS_ROSE));

        // Filter & Search Bar
        AuthAndDialogs.RoundedPanel filterBar = new AuthAndDialogs.RoundedPanel(14, AuthAndDialogs.BG_CARD, AuthAndDialogs.BORDER_SUBTLE);
        filterBar.setLayout(new BorderLayout());
        filterBar.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterLeft.setOpaque(false);

        globalSearchField = AuthAndDialogs.createStyledTextField();
        globalSearchField.setColumns(16);
        globalSearchField.setToolTipText("Search brand, model, or category");
        globalSearchField.getDocument().addDocumentListener((AuthAndDialogs.SimpleDocumentListener) e -> renderFleet());

        categoryFilterBox = new JComboBox<>(new String[]{"ALL", "Sedan", "SUV", "Van", "L300/Truck", "Motorcycle"});
        categoryFilterBox.addActionListener(e -> renderFleet());

        seaterFilterBox = new JComboBox<>(new String[]{"ALL", "1", "3", "4", "5", "6"});
        seaterFilterBox.addActionListener(e -> renderFleet());

        sortSelectBox = new JComboBox<>(new String[]{"Fleet Order (1-15)", "Vehicle Name", "Price: Low to High", "Price: High to Low"});
        sortSelectBox.addActionListener(e -> renderFleet());

        filterLeft.add(AuthAndDialogs.createMutedLabel("Search:"));
        filterLeft.add(globalSearchField);
        filterLeft.add(AuthAndDialogs.createMutedLabel("Category:"));
        filterLeft.add(categoryFilterBox);
        filterLeft.add(AuthAndDialogs.createMutedLabel("Seater:"));
        filterLeft.add(seaterFilterBox);
        filterLeft.add(AuthAndDialogs.createMutedLabel("Sort:"));
        filterLeft.add(sortSelectBox);

        AuthAndDialogs.ModernButton viewSwitchBtn = new AuthAndDialogs.ModernButton("Switch to Table View", new Color(51, 65, 85));
        viewSwitchBtn.addActionListener(e -> {
            isCardView = !isCardView;
            catalogViewLayout.show(catalogViewContainer, isCardView ? "CARDS" : "TABLE");
            viewSwitchBtn.setText(isCardView ? "Switch to Table View" : "Switch to Card Grid");
        });

        filterBar.add(filterLeft, BorderLayout.WEST);
        filterBar.add(viewSwitchBtn, BorderLayout.EAST);

        topSection.add(statsGrid);
        topSection.add(Box.createVerticalStrut(14));
        topSection.add(filterBar);

        // Center Container (Supports both Visual Photo Card Grid & Table View)
        catalogViewLayout = new CardLayout();
        catalogViewContainer = new JPanel(catalogViewLayout);
        catalogViewContainer.setOpaque(false);

        // 1. Visual Card Grid View
        fleetCardsGrid = new JPanel(new GridLayout(0, 3, 16, 16));
        fleetCardsGrid.setBackground(AuthAndDialogs.BG_DARK);
        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(AuthAndDialogs.BG_DARK);
        gridWrapper.add(fleetCardsGrid, BorderLayout.NORTH);
        JScrollPane cardScroll = new JScrollPane(gridWrapper);
        cardScroll.setBorder(null);
        cardScroll.getVerticalScrollBar().setUnitIncrement(18);

        // 2. Table View
        String[] columns = {"ID", "Brand & Model", "Category", "Capacity", "Daily Rate (₱)", "Status"};
        fleetTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        fleetTable = new JTable(fleetTableModel);
        AuthAndDialogs.styleTable(fleetTable);
        fleetTable.getColumnModel().getColumn(5).setCellRenderer(new AuthAndDialogs.StatusBadgeRenderer());
        fleetTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) bookSelectedFromTable();
            }
        });

        catalogViewContainer.add(cardScroll, "CARDS");
        catalogViewContainer.add(new JScrollPane(fleetTable), "TABLE");

        // Bottom Pickup Hub Card
        AuthAndDialogs.RoundedPanel bottomBar = new AuthAndDialogs.RoundedPanel(14, AuthAndDialogs.BG_CARD, AuthAndDialogs.BORDER_SUBTLE);
        bottomBar.setLayout(new BorderLayout());
        bottomBar.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel hubInfo = new JLabel("Pickup & Return Point: De Joya Compound, Alangilan, Batangas City • Present valid ID & age 18+ verification upon release");
        hubInfo.setForeground(AuthAndDialogs.TEXT_MUTED);
        hubInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));

        AuthAndDialogs.ModernButton bookBtn = new AuthAndDialogs.ModernButton("Book Selected Vehicle", AuthAndDialogs.ACCENT_BLUE);
        bookBtn.addActionListener(e -> bookSelectedFromTable());

        bottomBar.add(hubInfo, BorderLayout.WEST);
        bottomBar.add(bookBtn, BorderLayout.EAST);

        panel.add(topSection, BorderLayout.NORTH);
        panel.add(catalogViewContainer, BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private void bookSelectedFromTable() {
        int row = fleetTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Click 'Book Vehicle' on any card, or select a row in Table View.");
            return;
        }
        String vid = fleetTableModel.getValueAt(row, 0).toString();
        SystemData.Vehicle vehicle = store.vehicles.stream().filter(v -> v.id.equals(vid)).findFirst().orElse(null);
        AuthAndDialogs.openBookingDialog(this, store, vehicle, () -> {
            refreshAllViews();
            mainTabs.setSelectedIndex(1);
        });
    }

    // ==================== TAB 2: RESERVATIONS & PAPERS ====================

    private JPanel buildReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(AuthAndDialogs.BG_DARK);
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel heading = new JLabel("Booking History & Legal Rental Papers");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(AuthAndDialogs.TEXT_WHITE);

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterRight.setOpaque(false);
        reservationStatusFilterBox = new JComboBox<>(new String[]{"ALL", "Pending", "Approved", "Rejected", "Cancelled", "Completed"});
        reservationStatusFilterBox.addActionListener(e -> renderReservations());
        filterRight.add(AuthAndDialogs.createMutedLabel("Filter Status:"));
        filterRight.add(reservationStatusFilterBox);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(filterRight, BorderLayout.EAST);

        String[] cols = {"Contract ID", "Rider", "Vehicle", "Dates & Duration", "Total Amount", "Status"};
        reservationsTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        reservationsTable = new JTable(reservationsTableModel);
        AuthAndDialogs.styleTable(reservationsTable);
        reservationsTable.getColumnModel().getColumn(5).setCellRenderer(new AuthAndDialogs.StatusBadgeRenderer());
        reservationsTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = reservationsTable.getSelectedRow();
                    if (row != -1) {
                        String id = reservationsTableModel.getValueAt(row, 0).toString().replace("#", "");
                        AuthAndDialogs.openReceiptDialog(Main.this, store, id);
                    }
                }
            }
        });

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);

        AuthAndDialogs.ModernButton viewPaperBtn = new AuthAndDialogs.ModernButton("View / Print Authorization Paper", AuthAndDialogs.ACCENT_BLUE);
        viewPaperBtn.addActionListener(e -> {
            int row = reservationsTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a booking from the table first.");
                return;
            }
            String id = reservationsTableModel.getValueAt(row, 0).toString().replace("#", "");
            AuthAndDialogs.openReceiptDialog(this, store, id);
        });

        AuthAndDialogs.ModernButton cancelBtn = new AuthAndDialogs.ModernButton("Cancel Selected Booking", AuthAndDialogs.STATUS_ROSE);
        cancelBtn.addActionListener(e -> {
            int row = reservationsTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a booking to cancel.");
                return;
            }
            String id = reservationsTableModel.getValueAt(row, 0).toString().replace("#", "");
            SystemData.Reservation r = store.reservations.stream().filter(item -> item.id.equals(id)).findFirst().orElse(null);
            if (r != null && ("Pending".equals(r.status) || "Approved".equals(r.status))) {
                r.status = "Cancelled";
                refreshAllViews();
                JOptionPane.showMessageDialog(this, "Booking #" + id + " has been cancelled.");
            } else {
                JOptionPane.showMessageDialog(this, "Only Pending or Approved bookings can be cancelled.");
            }
        });

        actionBar.add(viewPaperBtn);
        actionBar.add(cancelBtn);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(reservationsTable), BorderLayout.CENTER);
        panel.add(actionBar, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== TAB 3: ADMIN DASHBOARD ====================

    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 16));
        panel.setBackground(AuthAndDialogs.BG_DARK);
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));

        // Top Half: User Bookings & In-Use Tracker
        JPanel bookingsSection = new JPanel(new BorderLayout(8, 8));
        bookingsSection.setOpaque(false);

        JLabel bTitle = new JLabel("User Bookings & Vehicles In Use (Approve to mark 'Ginagamit Na / In Use')");
        bTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        bTitle.setForeground(AuthAndDialogs.TEXT_WHITE);

        String[] bCols = {"Contract ID", "Rider & Contact", "Booked Vehicle", "Rental Period", "Total", "Usage Status"};
        adminBookingsTableModel = new DefaultTableModel(bCols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        adminBookingsTable = new JTable(adminBookingsTableModel);
        AuthAndDialogs.styleTable(adminBookingsTable);
        adminBookingsTable.getColumnModel().getColumn(5).setCellRenderer(new AuthAndDialogs.StatusBadgeRenderer());

        JPanel bControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bControls.setOpaque(false);

        AuthAndDialogs.ModernButton paperBtn = new AuthAndDialogs.ModernButton("Paper", AuthAndDialogs.ACCENT_BLUE);
        paperBtn.addActionListener(e -> {
            String id = getSelectedAdminBookingId();
            if (id != null) AuthAndDialogs.openReceiptDialog(this, store, id);
        });

        AuthAndDialogs.ModernButton approveBtn = new AuthAndDialogs.ModernButton("Approve & Mark In Use", AuthAndDialogs.STATUS_EMERALD);
        approveBtn.addActionListener(e -> updateSelectedAdminBookingStatus("Approved"));

        AuthAndDialogs.ModernButton rejectBtn = new AuthAndDialogs.ModernButton("Reject", AuthAndDialogs.STATUS_ROSE);
        rejectBtn.addActionListener(e -> updateSelectedAdminBookingStatus("Rejected"));

        AuthAndDialogs.ModernButton returnBtn = new AuthAndDialogs.ModernButton("Mark Returned", AuthAndDialogs.STATUS_AMBER);
        returnBtn.addActionListener(e -> updateSelectedAdminBookingStatus("Completed"));

        bControls.add(paperBtn);
        bControls.add(approveBtn);
        bControls.add(rejectBtn);
        bControls.add(returnBtn);

        bookingsSection.add(bTitle, BorderLayout.NORTH);
        bookingsSection.add(new JScrollPane(adminBookingsTable), BorderLayout.CENTER);
        bookingsSection.add(bControls, BorderLayout.SOUTH);

        // Bottom Half: Admin Fleet Control
        JPanel fleetSection = new JPanel(new BorderLayout(8, 8));
        fleetSection.setOpaque(false);

        JLabel fTitle = new JLabel("Admin Fleet Control (Inventory & Maintenance)");
        fTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        fTitle.setForeground(AuthAndDialogs.TEXT_WHITE);

        String[] fCols = {"ID", "Vehicle Detail", "Category / Capacity", "Daily Rate", "Live / Maintenance Status", "Active Bookings"};
        adminFleetTableModel = new DefaultTableModel(fCols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        adminFleetTable = new JTable(adminFleetTableModel);
        AuthAndDialogs.styleTable(adminFleetTable);
        adminFleetTable.getColumnModel().getColumn(4).setCellRenderer(new AuthAndDialogs.StatusBadgeRenderer());

        JPanel fControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        fControls.setOpaque(false);

        AuthAndDialogs.ModernButton addVehBtn = new AuthAndDialogs.ModernButton("+ Add New Vehicle", AuthAndDialogs.ACCENT_BLUE);
        addVehBtn.addActionListener(e -> AuthAndDialogs.openVehicleDialog(this, store, null, this::refreshAllViews));

        AuthAndDialogs.ModernButton editVehBtn = new AuthAndDialogs.ModernButton("Edit Selected", new Color(71, 85, 105));
        editVehBtn.addActionListener(e -> {
            int row = adminFleetTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a vehicle to edit.");
                return;
            }
            String vid = adminFleetTableModel.getValueAt(row, 0).toString();
            SystemData.Vehicle v = store.vehicles.stream().filter(item -> item.id.equals(vid)).findFirst().orElse(null);
            if (v != null) AuthAndDialogs.openVehicleDialog(this, store, v, () -> {
                imageCache.remove(v.id); // Clear cached photo in case URL changed
                refreshAllViews();
            });
        });

        AuthAndDialogs.ModernButton delVehBtn = new AuthAndDialogs.ModernButton("Delete Selected", AuthAndDialogs.STATUS_ROSE);
        delVehBtn.addActionListener(e -> {
            int row = adminFleetTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a vehicle to delete.");
                return;
            }
            String vid = adminFleetTableModel.getValueAt(row, 0).toString();
            store.vehicles.removeIf(v -> v.id.equals(vid));
            imageCache.remove(vid);
            refreshAllViews();
        });

        fControls.add(addVehBtn);
        fControls.add(editVehBtn);
        fControls.add(delVehBtn);

        fleetSection.add(fTitle, BorderLayout.NORTH);
        fleetSection.add(new JScrollPane(adminFleetTable), BorderLayout.CENTER);
        fleetSection.add(fControls, BorderLayout.SOUTH);

        panel.add(bookingsSection);
        panel.add(fleetSection);
        return panel;
    }

    // ==================== DATA RENDERING & PHOTO CARDS ====================

    private void refreshAllViews() {
        renderFleet();
        renderReservations();
        renderAdminBookings();
        renderAdminFleet();
    }

    private void renderFleet() {
        int available = 0, reservedOrInUse = 0, maintenance = 0;
        for (SystemData.Vehicle v : store.vehicles) {
            String st = store.getVehicleStatus(v);
            if ("Available".equals(st)) available++;
            else if ("Maintenance".equals(st)) maintenance++;
            else reservedOrInUse++;
        }

        statTotalLabel.setText(String.valueOf(store.vehicles.size()));
        statAvailableLabel.setText(String.valueOf(available));
        statReservedLabel.setText(String.valueOf(reservedOrInUse));
        statMaintenanceLabel.setText(String.valueOf(maintenance));

        String selCat = categoryFilterBox.getSelectedItem().toString();
        String selSeater = seaterFilterBox.getSelectedItem().toString();
        String query = globalSearchField.getText().trim().toLowerCase();
        String sort = sortSelectBox.getSelectedItem().toString();

        List<SystemData.Vehicle> filtered = store.vehicles.stream().filter(v -> {
            boolean matchesCat = "ALL".equals(selCat) || v.category.equals(selCat);
            boolean matchesSeater = "ALL".equals(selSeater) ||
                    ("6".equals(selSeater) ? v.seater >= 6 : String.valueOf(v.seater).equals(selSeater));
            boolean matchesSearch = query.isEmpty() ||
                    (v.brand + " " + v.name + " " + v.category).toLowerCase().contains(query);
            return matchesCat && matchesSeater && matchesSearch;
        }).collect(Collectors.toList());

        if ("Price: Low to High".equals(sort)) {
            filtered.sort(Comparator.comparingDouble(v -> v.price));
        } else if ("Price: High to Low".equals(sort)) {
            filtered.sort((a, b) -> Double.compare(b.price, a.price));
        } else if ("Vehicle Name".equals(sort)) {
            filtered.sort(Comparator.comparing(SystemData.Vehicle::getFullName));
        }

        fleetTableModel.setRowCount(0);
        fleetCardsGrid.removeAll();

        for (SystemData.Vehicle v : filtered) {
            String seatLabel = v.seater >= 6 ? "6+ Seater" : v.seater + " Seater";
            String status = store.getVehicleStatus(v);

            fleetTableModel.addRow(new Object[]{
                    v.id,
                    v.getFullName(),
                    v.category,
                    seatLabel,
                    String.format("₱%,.0f / day", v.price),
                    status
            });

            fleetCardsGrid.add(buildVehicleCard(v, seatLabel, status));
        }

        fleetCardsGrid.revalidate();
        fleetCardsGrid.repaint();
    }

    private JPanel buildVehicleCard(SystemData.Vehicle v, String seatLabel, String status) {
        AuthAndDialogs.RoundedPanel card = new AuthAndDialogs.RoundedPanel(18, AuthAndDialogs.BG_CARD, AuthAndDialogs.BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 0));

        // 1. Top Vehicle Photo Banner (360x165)
        JLabel photoLabel = new JLabel("Loading actual photo...", SwingConstants.CENTER);
        photoLabel.setPreferredSize(new Dimension(360, 165));
        photoLabel.setOpaque(true);
        photoLabel.setBackground(AuthAndDialogs.BG_INPUT);
        photoLabel.setForeground(AuthAndDialogs.TEXT_MUTED);
        photoLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        loadVehiclePhotoAsync(v, photoLabel, 360, 165);

        // 2. Details Section
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(12, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel catLbl = new JLabel(v.category.toUpperCase() + " • " + seatLabel.toUpperCase());
        catLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        catLbl.setForeground(new Color(96, 165, 250));

        Color statusColor = "Available".equals(status) ? AuthAndDialogs.STATUS_EMERALD
                : "In Use".equals(status) ? AuthAndDialogs.STATUS_PURPLE
                : "Reserved".equals(status) ? AuthAndDialogs.STATUS_AMBER
                : AuthAndDialogs.STATUS_ROSE;

        JLabel statusLbl = new JLabel(status);
        statusLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        statusLbl.setForeground(statusColor);

        topRow.add(catLbl, BorderLayout.WEST);
        topRow.add(statusLbl, BorderLayout.EAST);

        JLabel nameLbl = new JLabel(v.getFullName());
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 17));
        nameLbl.setForeground(AuthAndDialogs.TEXT_WHITE);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel priceLbl = new JLabel(String.format("₱%,.0f / day", v.price));
        priceLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        priceLbl.setForeground(AuthAndDialogs.STATUS_EMERALD);
        priceLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean isAvail = "Available".equals(status);
        AuthAndDialogs.ModernButton bookBtn = new AuthAndDialogs.ModernButton(
                isAvail ? "Book Vehicle" : status,
                isAvail ? AuthAndDialogs.ACCENT_BLUE : new Color(51, 65, 85)
        );
        bookBtn.setEnabled(isAvail);
        bookBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        bookBtn.addActionListener(e -> AuthAndDialogs.openBookingDialog(this, store, v, () -> {
            refreshAllViews();
            mainTabs.setSelectedIndex(1);
        }));

        body.add(topRow);
        body.add(Box.createVerticalStrut(6));
        body.add(nameLbl);
        body.add(Box.createVerticalStrut(4));
        body.add(priceLbl);
        body.add(Box.createVerticalStrut(12));
        body.add(bookBtn);

        card.add(photoLabel, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void loadVehiclePhotoAsync(SystemData.Vehicle v, JLabel targetLabel, int width, int height) {
        if (imageCache.containsKey(v.id)) {
            targetLabel.setText("");
            targetLabel.setIcon(imageCache.get(v.id));
            return;
        }

        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() {
                BufferedImage img = fetchImageFromUrl(v.image);
                if (img == null) {
                    String fallbackUrl = CATEGORY_FALLBACKS.getOrDefault(v.category, CATEGORY_FALLBACKS.get("Sedan"));
                    img = fetchImageFromUrl(fallbackUrl);
                }
                if (img == null) return null;

                // Center-crop & scale smoothly to fit the card banner
                BufferedImage scaled = scaleAndCropImage(img, width, height);
                return new ImageIcon(scaled);
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icon = get();
                    if (icon != null) {
                        imageCache.put(v.id, icon);
                        targetLabel.setText("");
                        targetLabel.setIcon(icon);
                    } else {
                        targetLabel.setText(v.brand + " " + v.name + " (" + v.category + ")");
                    }
                } catch (Exception ignored) {
                    targetLabel.setText(v.brand + " " + v.name);
                }
            }
        }.execute();
    }

    private BufferedImage fetchImageFromUrl(String urlStr) {
        if (urlStr == null || urlStr.trim().isEmpty()) return null;
        try {
            return ImageIO.read(URI.create(urlStr.trim()).toURL());
        } catch (Exception e) {
            return null;
        }
    }

    private BufferedImage scaleAndCropImage(BufferedImage src, int targetW, int targetH) {
        double srcRatio = (double) src.getWidth() / src.getHeight();
        double targetRatio = (double) targetW / targetH;

        int cropW = src.getWidth();
        int cropH = src.getHeight();
        int cropX = 0;
        int cropY = 0;

        if (srcRatio > targetRatio) {
            cropW = (int) (src.getHeight() * targetRatio);
            cropX = (src.getWidth() - cropW) / 2;
        } else {
            cropH = (int) (src.getWidth() / targetRatio);
            cropY = (src.getHeight() - cropH) / 2;
        }

        BufferedImage cropped = src.getSubimage(cropX, cropY, cropW, cropH);
        BufferedImage output = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = output.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Round only the top corners to match the card border
        RoundRectangle2D clip = new RoundRectangle2D.Float(0, 0, targetW, targetH + 18, 18, 18);
        g2.setClip(clip);
        g2.drawImage(cropped, 0, 0, targetW, targetH, null);
        g2.dispose();
        return output;
    }

    private void renderReservations() {
        if (store.currentUser == null) return;
        String statusFilter = reservationStatusFilterBox.getSelectedItem().toString();
        boolean isAdmin = "admin".equals(store.currentUser.role);
        String currentRider = store.currentUser.name.trim().toLowerCase();

        reservationsTableModel.setRowCount(0);
        for (SystemData.Reservation r : store.reservations) {
            boolean ownerMatch = isAdmin || r.riderName.trim().toLowerCase().equals(currentRider);
            boolean statusMatch = "ALL".equals(statusFilter) || r.status.equals(statusFilter);
            if (ownerMatch && statusMatch) {
                String displayStatus = "Approved".equals(r.status) ? "Approved (In Use)" : r.status;
                reservationsTableModel.addRow(new Object[]{
                        "#" + r.id,
                        r.riderName,
                        r.vehicleLabel,
                        r.startDate + " to " + r.endDate + " (" + r.days + "d)",
                        String.format("₱%,.0f", r.totalAmount),
                        displayStatus
                });
            }
        }
    }

    private void renderAdminBookings() {
        adminBookingsTableModel.setRowCount(0);
        for (SystemData.Reservation r : store.reservations) {
            String statusDisplay = "Approved".equals(r.status) ? "In Use (Ginagamit Na)"
                    : "Pending".equals(r.status) ? "Pending Approval" : r.status;
            adminBookingsTableModel.addRow(new Object[]{
                    "#" + r.id,
                    r.riderName + " (" + r.riderPhone + ")",
                    r.vehicleLabel,
                    r.startDate + " to " + r.endDate + " (" + r.days + "d)",
                    String.format("₱%,.0f", r.totalAmount),
                    statusDisplay
            });
        }
    }

    private void renderAdminFleet() {
        adminFleetTableModel.setRowCount(0);
        for (SystemData.Vehicle v : store.vehicles) {
            SystemData.Reservation active = store.getActiveBookingForVehicle(v.id);
            long activeCount = store.reservations.stream()
                    .filter(r -> r.vehicleId.equals(v.id) && ("Pending".equals(r.status) || "Approved".equals(r.status)))
                    .count();
            String seatLabel = v.seater >= 6 ? "6+ Seater" : v.seater + " Seater";

            String liveStatus;
            if (v.maintenance) {
                liveStatus = "Under Maintenance";
            } else if (active != null && "Approved".equals(active.status)) {
                liveStatus = "In Use (Ginagamit Na) - Rider: " + active.riderName;
            } else if (active != null && "Pending".equals(active.status)) {
                liveStatus = "Reserved (Pending) - Rider: " + active.riderName;
            } else {
                liveStatus = "Available";
            }

            adminFleetTableModel.addRow(new Object[]{
                    v.id,
                    v.getFullName(),
                    v.category + " (" + seatLabel + ")",
                    String.format("₱%,.0f", v.price),
                    liveStatus,
                    activeCount
            });
        }
    }

    private String getSelectedAdminBookingId() {
        int row = adminBookingsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking row first.");
            return null;
        }
        return adminBookingsTableModel.getValueAt(row, 0).toString().replace("#", "");
    }

    private void updateSelectedAdminBookingStatus(String newStatus) {
        String id = getSelectedAdminBookingId();
        if (id == null) return;
        SystemData.Reservation r = store.reservations.stream().filter(item -> item.id.equals(id)).findFirst().orElse(null);
        if (r != null) {
            r.status = newStatus;
            refreshAllViews();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
