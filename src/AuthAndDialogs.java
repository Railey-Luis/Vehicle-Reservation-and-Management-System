import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class AuthAndDialogs {

    // Modern Tailwind-Inspired Dark Palette
    public static final Color BG_DARK = new Color(11, 15, 25);
    public static final Color BG_CARD = new Color(23, 31, 46);
    public static final Color BG_CARD_HOVER = new Color(30, 41, 59);
    public static final Color BG_INPUT = new Color(6, 9, 19);
    public static final Color BORDER_SUBTLE = new Color(51, 65, 85);
    public static final Color ACCENT_BLUE = new Color(37, 99, 235);
    public static final Color ACCENT_BLUE_HOVER = new Color(29, 78, 216);
    public static final Color ACCENT_RED = new Color(239, 68, 68);
    public static final Color TEXT_WHITE = new Color(248, 250, 252);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);

    // Status Colors
    public static final Color STATUS_EMERALD = new Color(16, 185, 129);
    public static final Color STATUS_AMBER = new Color(245, 158, 11);
    public static final Color STATUS_PURPLE = new Color(168, 85, 247);
    public static final Color STATUS_ROSE = new Color(244, 63, 94);

    // ==================== CUSTOM ROUNDED COMPONENTS ====================

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bgColor;
        private Color borderColor;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setCardColors(Color bg, Color border) {
            this.bgColor = bg;
            this.borderColor = border;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class ModernButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private final int radius;

        public ModernButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = baseColor.brighter();
            this.radius = 12;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 12, 9, 12));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) setBackground(hoverColor);
                    repaint();
                }
                @Override public void mouseExited(MouseEvent e) {
                    setBackground(baseColor);
                    repaint();
                }
            });
            setBackground(baseColor);
        }

        public void setButtonColor(Color c) {
            this.baseColor = c;
            this.hoverColor = c.brighter();
            setBackground(c);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (!isEnabled()) {
                g2.setColor(new Color(51, 65, 85));
            } else if (getModel().isRollover()) {
                g2.setColor(hoverColor);
            } else {
                g2.setColor(baseColor);
            }
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================== ANIMATED SPLASH SCREEN ====================

    public static class SplashPanel extends JPanel {
        private double progress = 0.0;
        private float opacity = 1.0f;
        private final Timer animTimer;

        public SplashPanel(Runnable onFinish) {
            setBackground(new Color(3, 7, 18));
            animTimer = new Timer(16, e -> {
                progress += 0.008;
                if (progress >= 0.85) {
                    opacity = Math.max(0f, (float) (1.0 - (progress - 0.85) / 0.15));
                }
                if (progress >= 1.0) {
                    ((Timer) e.getSource()).stop();
                    onFinish.run();
                }
                repaint();
            });
            animTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));

            int w = getWidth();
            int h = getHeight();
            int roadY = h / 2 + 20;

            g2.setColor(new Color(31, 41, 55));
            g2.drawLine(0, roadY, w, roadY);

            double carX;
            double centerX = (w - 230) / 2.0;
            if (progress < 0.35) {
                double t = progress / 0.35;
                double ease = 1 - Math.pow(1 - t, 3);
                carX = -260 + (centerX + 260) * ease;
            } else if (progress < 0.65) {
                carX = centerX;
            } else {
                double t = (progress - 0.65) / 0.35;
                double ease = t * t;
                carX = centerX + (w + 260 - centerX) * ease;
            }

            int cx = (int) carX;
            int cy = roadY - 68;

            int puffOffset = (int) ((progress * 120) % 30);
            g2.setColor(new Color(156, 163, 175, 160));
            g2.fillOval(cx - 10 - puffOffset, cy + 44 - (puffOffset / 3), 12, 12);
            g2.setColor(new Color(107, 114, 128, 120));
            g2.fillOval(cx - 24 - puffOffset, cy + 40 - (puffOffset / 2), 16, 16);
            g2.setColor(new Color(209, 213, 219, 130));
            g2.fillOval(cx + 32 - puffOffset, cy + 56, 14, 14);

            g2.setColor(new Color(156, 163, 175));
            g2.fillRoundRect(cx + 6, cy + 49, 12, 5, 3, 3);

            GeneralPath body = new GeneralPath();
            body.moveTo(cx + 15, cy + 55);
            body.lineTo(cx + 25, cy + 35);
            body.lineTo(cx + 65, cy + 32);
            body.lineTo(cx + 95, cy + 14);
            body.lineTo(cx + 165, cy + 14);
            body.lineTo(cx + 195, cy + 33);
            body.lineTo(cx + 228, cy + 40);
            body.lineTo(cx + 232, cy + 55);
            body.closePath();
            g2.setColor(ACCENT_RED);
            g2.fill(body);

            g2.setColor(new Color(17, 24, 39));
            GeneralPath win1 = new GeneralPath();
            win1.moveTo(cx + 72, cy + 32);
            win1.lineTo(cx + 98, cy + 18);
            win1.lineTo(cx + 130, cy + 18);
            win1.lineTo(cx + 130, cy + 32);
            win1.closePath();
            g2.fill(win1);

            GeneralPath win2 = new GeneralPath();
            win2.moveTo(cx + 136, cy + 18);
            win2.lineTo(cx + 162, cy + 18);
            win2.lineTo(cx + 185, cy + 32);
            win2.lineTo(cx + 136, cy + 32);
            win2.closePath();
            g2.fill(win2);

            g2.setColor(new Color(255, 255, 255, 215));
            g2.fillRoundRect(cx + 30, cy + 43, 185, 4, 2, 2);

            drawWheel(g2, cx + 62, cy + 58);
            drawWheel(g2, cx + 182, cy + 58);

            g2.setFont(new Font("SansSerif", Font.BOLD, 24));
            g2.setColor(ACCENT_RED);
            String title = "V - T R A C K";
            int textW = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, (w - textW) / 2, roadY + 42);

            g2.dispose();
        }

        private void drawWheel(Graphics2D g2, int x, int y) {
            g2.setColor(new Color(3, 7, 18));
            g2.fillOval(x - 16, y - 16, 32, 32);
            g2.setColor(new Color(107, 114, 128));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(x - 16, y - 16, 32, 32);
            g2.setColor(new Color(209, 213, 219));
            g2.fillOval(x - 7, y - 7, 14, 14);
        }
    }

    // ==================== 1ST PAGE AUTH GATE PANEL (INTEGRATED ADMIN LOGIN) ====================

    public static class AuthPanel extends JPanel {
        private final SystemData store;
        private final Runnable onLoginSuccess;

        // "signup", "login", or "admin"
        private String currentTab = "login";

        private RoundedPanel card;
        private RoundedPanel iconBadge;
        private JLabel gateTitleLabel;
        private JLabel gateSubtitleLabel;
        private ModernButton tabSignupBtn;
        private ModernButton tabLoginBtn;
        private ModernButton tabAdminBtn;
        private JLabel nameFieldLabel;
        private JTextField gateFullNameField;
        private JPanel riderFieldsPanel;
        private JTextField gateDobField;
        private JTextField gatePhoneField;
        private JPasswordField gatePasswordField;
        private JLabel gateErrorLabel;
        private ModernButton gateSubmitBtn;

        public AuthPanel(SystemData store, Runnable onLoginSuccess) {
            this.store = store;
            this.onLoginSuccess = onLoginSuccess;
            buildUI();
            switchAuthTab("login");
        }

        private void buildUI() {
            setLayout(new GridBagLayout());
            setBackground(BG_INPUT);

            int fieldWidth = 390;

            card = new RoundedPanel(24, BG_CARD, BORDER_SUBTLE);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(new EmptyBorder(32, 38, 32, 38));

            // 1. Centered Brand Emblem
            iconBadge = new RoundedPanel(16, ACCENT_BLUE, null);
            iconBadge.setPreferredSize(new Dimension(54, 54));
            iconBadge.setMaximumSize(new Dimension(54, 54));
            iconBadge.setLayout(new GridBagLayout());
            JLabel iconLbl = new JLabel("VT");
            iconLbl.setForeground(Color.WHITE);
            iconLbl.setFont(new Font("SansSerif", Font.BOLD, 20));
            iconBadge.add(iconLbl);
            iconBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

            // 2. Centered Header & Subtitle
            gateTitleLabel = new JLabel("V-Track Rentals", SwingConstants.CENTER);
            gateTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
            gateTitleLabel.setForeground(TEXT_WHITE);
            gateTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            gateTitleLabel.setMaximumSize(new Dimension(fieldWidth, 32));

            gateSubtitleLabel = new JLabel("Sign in to browse and book rental vehicles.", SwingConstants.CENTER);
            gateSubtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            gateSubtitleLabel.setForeground(TEXT_MUTED);
            gateSubtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            gateSubtitleLabel.setMaximumSize(new Dimension(fieldWidth, 20));

            // 3. Integrated 3-Tab Switcher (Sign In | Create Account | Admin Portal)
            RoundedPanel modeTogglePanel = new RoundedPanel(14, BG_INPUT, BORDER_SUBTLE);
            modeTogglePanel.setLayout(new GridLayout(1, 3, 5, 0));
            modeTogglePanel.setBorder(new EmptyBorder(4, 4, 4, 4));
            modeTogglePanel.setPreferredSize(new Dimension(fieldWidth, 42));
            modeTogglePanel.setMaximumSize(new Dimension(fieldWidth, 42));
            modeTogglePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

            tabLoginBtn = new ModernButton("Sign In", ACCENT_BLUE);
            tabSignupBtn = new ModernButton("Create Account", BG_INPUT);
            tabAdminBtn = new ModernButton("Admin Portal", BG_INPUT);

            tabLoginBtn.addActionListener(e -> switchAuthTab("login"));
            tabSignupBtn.addActionListener(e -> switchAuthTab("signup"));
            tabAdminBtn.addActionListener(e -> switchAuthTab("admin"));

            modeTogglePanel.add(tabLoginBtn);
            modeTogglePanel.add(tabSignupBtn);
            modeTogglePanel.add(tabAdminBtn);

            // 4. Symmetrical Input Fields
            gateFullNameField = createStyledTextField();
            gateDobField = createStyledTextField();
            gateDobField.setToolTipText("Format: YYYY-MM-DD (e.g. 2000-05-15)");
            gatePhoneField = createStyledTextField();
            gatePasswordField = new JPasswordField();
            styleInputField(gatePasswordField);

            nameFieldLabel = new JLabel("Full Name / Username");
            JPanel nameGroup = createCenteredFieldGroup(nameFieldLabel, gateFullNameField, fieldWidth);
            JPanel dobGroup = createCenteredFieldGroup(new JLabel("Birth Date (YYYY-MM-DD • Must be 18+)"), gateDobField, fieldWidth);
            JPanel phoneGroup = createCenteredFieldGroup(new JLabel("Contact Number (e.g. 0917 123 4567)"), gatePhoneField, fieldWidth);
            JPanel passGroup = createCenteredFieldGroup(new JLabel("Password"), gatePasswordField, fieldWidth);

            riderFieldsPanel = new JPanel();
            riderFieldsPanel.setLayout(new BoxLayout(riderFieldsPanel, BoxLayout.Y_AXIS));
            riderFieldsPanel.setOpaque(false);
            riderFieldsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            riderFieldsPanel.add(dobGroup);
            riderFieldsPanel.add(Box.createVerticalStrut(12));
            riderFieldsPanel.add(phoneGroup);
            riderFieldsPanel.add(Box.createVerticalStrut(12));

            // 5. Validation Feedback & Primary Submit Button
            gateErrorLabel = new JLabel(" ", SwingConstants.CENTER);
            gateErrorLabel.setForeground(STATUS_ROSE);
            gateErrorLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
            gateErrorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            gateErrorLabel.setMaximumSize(new Dimension(fieldWidth, 20));

            gateSubmitBtn = new ModernButton("Sign In to V-Track", ACCENT_BLUE);
            gateSubmitBtn.setPreferredSize(new Dimension(fieldWidth, 42));
            gateSubmitBtn.setMaximumSize(new Dimension(fieldWidth, 42));
            gateSubmitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            gateSubmitBtn.addActionListener(e -> handleAuthSubmit());

            // Press Enter in Password field to submit immediately
            gatePasswordField.addActionListener(e -> handleAuthSubmit());

            // Assemble Vertically Centered Card Stack
            card.add(iconBadge);
            card.add(Box.createVerticalStrut(10));
            card.add(gateTitleLabel);
            card.add(Box.createVerticalStrut(4));
            card.add(gateSubtitleLabel);
            card.add(Box.createVerticalStrut(18));
            card.add(modeTogglePanel);
            card.add(Box.createVerticalStrut(18));
            card.add(nameGroup);
            card.add(Box.createVerticalStrut(12));
            card.add(riderFieldsPanel);
            card.add(passGroup);
            card.add(Box.createVerticalStrut(12));
            card.add(gateErrorLabel);
            card.add(Box.createVerticalStrut(8));
            card.add(gateSubmitBtn);

            add(card);
        }

        private JPanel createCenteredFieldGroup(JLabel lbl, JComponent field, int width) {
            JPanel group = new JPanel();
            group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
            group.setOpaque(false);
            group.setAlignmentX(Component.CENTER_ALIGNMENT);
            group.setMaximumSize(new Dimension(width, 58));

            lbl.setForeground(TEXT_MUTED);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setPreferredSize(new Dimension(width, 36));
            field.setMaximumSize(new Dimension(width, 36));

            group.add(lbl);
            group.add(Box.createVerticalStrut(5));
            group.add(field);
            return group;
        }

        private void switchAuthTab(String tab) {
            currentTab = tab;
            gateErrorLabel.setText(" ");

            tabLoginBtn.setButtonColor("login".equals(tab) ? ACCENT_BLUE : BG_INPUT);
            tabSignupBtn.setButtonColor("signup".equals(tab) ? ACCENT_BLUE : BG_INPUT);
            tabAdminBtn.setButtonColor("admin".equals(tab) ? STATUS_PURPLE : BG_INPUT);

            if ("signup".equals(tab)) {
                iconBadge.setCardColors(ACCENT_BLUE, null);
                gateTitleLabel.setText("Create Rider Account");
                gateSubtitleLabel.setText("Register an 18+ account to book rental vehicles.");
                nameFieldLabel.setText("Full Name");
                riderFieldsPanel.setVisible(true);
                gateSubmitBtn.setText("Create Customer Account");
                gateSubmitBtn.setButtonColor(ACCENT_BLUE);
            } else if ("admin".equals(tab)) {
                iconBadge.setCardColors(STATUS_PURPLE, null);
                gateTitleLabel.setText("Admin Portal Login");
                gateSubtitleLabel.setText("Authorized fleet administrators only.");
                nameFieldLabel.setText("Admin Username");
                riderFieldsPanel.setVisible(false);
                gateSubmitBtn.setText("Login as Fleet Administrator");
                gateSubmitBtn.setButtonColor(STATUS_PURPLE);
            } else {
                iconBadge.setCardColors(ACCENT_BLUE, null);
                gateTitleLabel.setText("V-Track Rentals");
                gateSubtitleLabel.setText("Sign in to browse and book rental vehicles.");
                nameFieldLabel.setText("Full Name / Username");
                riderFieldsPanel.setVisible(false);
                gateSubmitBtn.setText("Sign In to V-Track");
                gateSubmitBtn.setButtonColor(ACCENT_BLUE);
            }

            // Re-pack card height automatically so nothing is ever clipped
            card.revalidate();
            card.repaint();
            revalidate();
            repaint();
        }

        private void handleAuthSubmit() {
            String fullName = gateFullNameField.getText().trim();
            String password = new String(gatePasswordField.getPassword());
            gateErrorLabel.setText(" ");

            if (fullName.isEmpty() || password.isEmpty()) {
                gateErrorLabel.setText("Please fill in your username and password.");
                return;
            }

            if ("admin".equals(currentTab)) {
                if (SystemData.ADMIN_USER.equals(fullName) && SystemData.ADMIN_PASS.equals(password)) {
                    store.currentUser = new SystemData.User("Fleet Administrator", password, "", "", "admin");
                    onLoginSuccess.run();
                } else {
                    gateErrorLabel.setText("Invalid admin credentials.");
                }
                return;
            }

            if ("signup".equals(currentTab)) {
                String dob = gateDobField.getText().trim();
                String phone = gatePhoneField.getText().trim();

                if (!store.isAtLeast18(dob)) {
                    gateErrorLabel.setText("Rider must be at least 18 years old (YYYY-MM-DD).");
                    return;
                }
                if (phone.isEmpty()) {
                    gateErrorLabel.setText("Please enter your contact number.");
                    return;
                }

                SystemData.User newUser = new SystemData.User(fullName, password, dob, phone, "customer");
                store.users.removeIf(u -> u.name.equalsIgnoreCase(fullName));
                store.users.add(newUser);
                store.currentUser = newUser;
                onLoginSuccess.run();
            } else {
                SystemData.User found = store.users.stream()
                        .filter(u -> u.name.equalsIgnoreCase(fullName) && u.password.equals(password))
                        .findFirst().orElse(null);
                if (found == null) {
                    gateErrorLabel.setText("Account not found or incorrect password.");
                    return;
                }
                store.currentUser = found;
                onLoginSuccess.run();
            }
        }

        public void resetForm() {
            gateFullNameField.setText("");
            gateDobField.setText("");
            gatePhoneField.setText("");
            gatePasswordField.setText("");
            gateErrorLabel.setText(" ");
            switchAuthTab("login");
        }
    }

    // ==================== MODAL DIALOGS ====================

    public static void openBookingDialog(JFrame parent, SystemData store, SystemData.Vehicle vehicle, Runnable onBooked) {
        if (vehicle == null || !"Available".equals(store.getVehicleStatus(vehicle))) {
            JOptionPane.showMessageDialog(parent, "Selected vehicle is not available for booking.");
            return;
        }

        JDialog dialog = new JDialog(parent, "Book Rental Vehicle", true);
        dialog.setSize(450, 410);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_CARD);
        content.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Book Rental Vehicle");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        String seatLabel = vehicle.seater >= 6 ? "6+ Seater" : vehicle.seater + " Seater";
        JLabel vLabel = new JLabel(vehicle.getFullName() + " • " + vehicle.category + " (" + seatLabel + ")");
        vLabel.setForeground(new Color(96, 165, 250));
        vLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        vLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String todayStr = LocalDate.now().toString();
        JTextField startField = createStyledTextField();
        startField.setText(todayStr);
        JTextField endField = createStyledTextField();
        endField.setText(todayStr);

        JPanel quickDates = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickDates.setOpaque(false);
        quickDates.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btn1D = new ModernButton("1 Day", new Color(51, 65, 85));
        JButton btn3D = new ModernButton("3 Days", new Color(51, 65, 85));
        JButton btn7D = new ModernButton("7 Days", new Color(51, 65, 85));
        btn1D.addActionListener(e -> {
            startField.setText(LocalDate.now().toString());
            endField.setText(LocalDate.now().toString());
        });
        btn3D.addActionListener(e -> {
            startField.setText(LocalDate.now().toString());
            endField.setText(LocalDate.now().plusDays(2).toString());
        });
        btn7D.addActionListener(e -> {
            startField.setText(LocalDate.now().toString());
            endField.setText(LocalDate.now().plusDays(6).toString());
        });
        quickDates.add(createMutedLabel("Quick Select:"));
        quickDates.add(btn1D);
        quickDates.add(btn3D);
        quickDates.add(btn7D);

        RoundedPanel summaryBox = new RoundedPanel(14, BG_INPUT, BORDER_SUBTLE);
        summaryBox.setLayout(new BoxLayout(summaryBox, BoxLayout.Y_AXIS));
        summaryBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        summaryBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel riderLabel = new JLabel("Verified Rider: " + store.currentUser.name + " (Age 18+)");
        riderLabel.setForeground(TEXT_MUTED);
        riderLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel costSummaryLabel = new JLabel(String.format("Duration: 1 Day  |  Total Cost: ₱%,.2f", vehicle.price));
        costSummaryLabel.setForeground(STATUS_EMERALD);
        costSummaryLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        summaryBox.add(riderLabel);
        summaryBox.add(Box.createVerticalStrut(6));
        summaryBox.add(costSummaryLabel);

        Runnable recalc = () -> {
            try {
                LocalDate s = LocalDate.parse(startField.getText().trim());
                LocalDate e = LocalDate.parse(endField.getText().trim());
                long days = ChronoUnit.DAYS.between(s, e) + 1;
                if (days <= 0) {
                    costSummaryLabel.setForeground(STATUS_ROSE);
                    costSummaryLabel.setText("End date must be on or after start date.");
                } else {
                    costSummaryLabel.setForeground(STATUS_EMERALD);
                    costSummaryLabel.setText(String.format("Duration: %d %s  |  Total Cost: ₱%,.2f",
                            days, days == 1 ? "Day" : "Days", days * vehicle.price));
                }
            } catch (Exception ex) {
                costSummaryLabel.setForeground(STATUS_ROSE);
                costSummaryLabel.setText("Use YYYY-MM-DD date format.");
            }
        };

        startField.getDocument().addDocumentListener((SimpleDocumentListener) e -> recalc.run());
        endField.getDocument().addDocumentListener((SimpleDocumentListener) e -> recalc.run());

        JPanel dateGrid = new JPanel(new GridLayout(1, 2, 10, 0));
        dateGrid.setOpaque(false);
        dateGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        dateGrid.add(createFieldGroup("Start Date (YYYY-MM-DD)", startField));
        dateGrid.add(createFieldGroup("End Date (YYYY-MM-DD)", endField));

        ModernButton confirmBtn = new ModernButton("Confirm Booking", ACCENT_BLUE);
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        confirmBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        confirmBtn.addActionListener(e -> {
            try {
                LocalDate s = LocalDate.parse(startField.getText().trim());
                LocalDate end = LocalDate.parse(endField.getText().trim());
                long diffDays = ChronoUnit.DAYS.between(s, end) + 1;
                if (diffDays <= 0) {
                    JOptionPane.showMessageDialog(dialog, "End date must be on or after start date.");
                    return;
                }

                double totalAmount = diffDays * vehicle.price;
                String contractId = "VT-" + (1000 + store.random.nextInt(9000));
                String issuedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));

                SystemData.Reservation contract = new SystemData.Reservation(
                        contractId, issuedDate, store.currentUser.name,
                        store.currentUser.phone != null && !store.currentUser.phone.isEmpty() ? store.currentUser.phone : "N/A",
                        vehicle.id, vehicle.getFullName(), startField.getText().trim(), endField.getText().trim(),
                        diffDays, totalAmount, "Pending"
                );

                store.reservations.add(0, contract);
                dialog.dispose();
                onBooked.run();
                openReceiptDialog(parent, store, contract.id);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid dates in YYYY-MM-DD format.");
            }
        });

        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(vLabel);
        content.add(Box.createVerticalStrut(14));
        content.add(quickDates);
        content.add(Box.createVerticalStrut(10));
        content.add(dateGrid);
        content.add(Box.createVerticalStrut(14));
        content.add(summaryBox);
        content.add(Box.createVerticalStrut(16));
        content.add(confirmBtn);

        dialog.add(content);
        dialog.setVisible(true);
    }

    public static void openVehicleDialog(JFrame parent, SystemData store, SystemData.Vehicle existing, Runnable onSaved) {
        JDialog dialog = new JDialog(parent, existing == null ? "Add New Vehicle" : "Edit Vehicle", true);
        dialog.setSize(440, 460);
        dialog.setLocationRelativeTo(parent);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_CARD);
        content.setBorder(new EmptyBorder(22, 26, 22, 26));

        JTextField brandField = createStyledTextField();
        JTextField nameField = createStyledTextField();
        JComboBox<String> catBox = new JComboBox<>(new String[]{"Sedan", "SUV", "Van", "L300/Truck", "Motorcycle", "Jeepney"});
        JComboBox<String> seatBox = new JComboBox<>(new String[]{"1", "3", "4", "5", "6"});
        JTextField priceField = createStyledTextField();
        JTextField imageField = createStyledTextField();
        JCheckBox maintCheck = new JCheckBox("Set under Maintenance (Block Bookings)");
        maintCheck.setOpaque(false);
        maintCheck.setForeground(TEXT_WHITE);
        maintCheck.setFont(new Font("SansSerif", Font.BOLD, 12));

        if (existing != null) {
            brandField.setText(existing.brand);
            nameField.setText(existing.name);
            catBox.setSelectedItem(existing.category);
            seatBox.setSelectedItem(existing.seater >= 6 ? "6" : String.valueOf(existing.seater));
            priceField.setText(String.valueOf((int) existing.price));
            imageField.setText(existing.image);
            maintCheck.setSelected(existing.maintenance);
        }

        ModernButton saveBtn = new ModernButton("Save Vehicle Record", ACCENT_BLUE);
        saveBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        saveBtn.addActionListener(e -> {
            try {
                String brand = brandField.getText().trim();
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int seater = Integer.parseInt(seatBox.getSelectedItem().toString());
                String cat = catBox.getSelectedItem().toString();
                String img = imageField.getText().trim();
                boolean maint = maintCheck.isSelected();

                if (brand.isEmpty() || name.isEmpty() || price <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all required fields properly.");
                    return;
                }

                if (existing != null) {
                    existing.brand = brand;
                    existing.name = name;
                    existing.category = cat;
                    existing.seater = seater;
                    existing.price = price;
                    existing.image = img;
                    existing.maintenance = maint;
                } else {
                    String newId = "VEH-" + (store.vehicles.size() + 1) + "-" + (100 + store.random.nextInt(900));
                    store.vehicles.add(new SystemData.Vehicle(newId, brand, name, cat, seater, price, img, maint));
                }

                onSaved.run();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Daily rate must be a valid number.");
            }
        });

        content.add(createFieldGroup("Brand", brandField));
        content.add(Box.createVerticalStrut(8));
        content.add(createFieldGroup("Model Name", nameField));
        content.add(Box.createVerticalStrut(8));
        content.add(createFieldGroup("Category", catBox));
        content.add(Box.createVerticalStrut(8));
        content.add(createFieldGroup("Seater Capacity", seatBox));
        content.add(Box.createVerticalStrut(8));
        content.add(createFieldGroup("Daily Rate (₱)", priceField));
        content.add(Box.createVerticalStrut(8));
        content.add(createFieldGroup("Image URL", imageField));
        content.add(Box.createVerticalStrut(10));
        content.add(maintCheck);
        content.add(Box.createVerticalStrut(14));
        content.add(saveBtn);

        dialog.add(content);
        dialog.setVisible(true);
    }

    public static void openReceiptDialog(JFrame parent, SystemData store, String id) {
        SystemData.Reservation r = store.reservations.stream().filter(item -> item.id.equals(id)).findFirst().orElse(null);
        if (r == null) return;

        JDialog dialog = new JDialog(parent, "Official Vehicle Rental & Authorization Paper", true);
        dialog.setSize(640, 540);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout());

        JTextArea paperArea = new JTextArea();
        paperArea.setEditable(false);
        paperArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        paperArea.setBackground(Color.WHITE);
        paperArea.setForeground(new Color(17, 24, 39));
        paperArea.setBorder(new EmptyBorder(24, 28, 24, 28));

        String paperText =
                "======================================================================\n" +
                "                         V-TRACK RENTALS PH                           \n" +
                "             Official Vehicle Rental & Authorization Paper            \n" +
                "    Katunayan ng Pag-Upa at Legal na Pahintulot sa Paggamit ng Sasakyan\n" +
                "======================================================================\n\n" +
                String.format("Contract Ref: #%-25s Date Issued: %s\n", r.id, r.issuedDate) +
                "----------------------------------------------------------------------\n" +
                "CERTIFICATE OF RENTAL AUTHORIZATION:\n" +
                "This legal paper certifies that the vehicle described below is\n" +
                "officially rented and operated by " + r.riderName.toUpperCase() + " (Age 18+ Verified Driver).\n" +
                "The driver is authorized to operate this vehicle during the specified\n" +
                "rental duration.\n" +
                "----------------------------------------------------------------------\n\n" +
                "RIDER DETAILS (18+ VERIFIED):\n" +
                "  Full Name  : " + r.riderName + "\n" +
                "  Contact No : " + r.riderPhone + "\n\n" +
                "RENTAL SUMMARY:\n" +
                "  Vehicle    : " + r.vehicleLabel + "\n" +
                String.format("  Period     : %s to %s (%d days)\n", r.startDate, r.endDate, r.days) +
                String.format("  Total Paid : ₱%,.2f\n\n", r.totalAmount) +
                "----------------------------------------------------------------------\n" +
                "By signing below, both parties acknowledge and agree to the rental\n" +
                "details and authorization terms stated above.\n\n\n" +
                "  ____________________________          ____________________________  \n" +
                String.format("  %-28s          V-TRACK AUTHORIZED REPRESENTATIVE\n", r.riderName.toUpperCase()) +
                "  Renter / Driver Signature             Fleet Admin / Signatory\n" +
                "  Date Signed: _______________          Date Signed: _______________\n" +
                "======================================================================";

        paperArea.setText(paperText);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(BG_CARD);
        ModernButton printBtn = new ModernButton("Print Paper", ACCENT_BLUE);
        printBtn.addActionListener(e -> {
            try {
                paperArea.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Print failed: " + ex.getMessage());
            }
        });

        ModernButton closeBtn = new ModernButton("Close", new Color(71, 85, 105));
        closeBtn.addActionListener(e -> dialog.dispose());

        btnPanel.add(printBtn);
        btnPanel.add(closeBtn);

        dialog.add(new JScrollPane(paperArea), BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ==================== SHARED UI STYLING HELPERS ====================

    public static RoundedPanel createStatCard(String label, JLabel valueLabel, Color accentColor) {
        RoundedPanel card = new RoundedPanel(18, BG_CARD, BORDER_SUBTLE);
        card.setLayout(new BorderLayout(8, 6));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel(label);
        title.setForeground(TEXT_MUTED);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));

        valueLabel.setForeground(accentColor);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));

        JPanel indicator = new JPanel();
        indicator.setBackground(accentColor);
        indicator.setPreferredSize(new Dimension(4, 36));

        card.add(indicator, BorderLayout.WEST);
        JPanel textBlock = new JPanel(new GridLayout(2, 1));
        textBlock.setOpaque(false);
        textBlock.add(title);
        textBlock.add(valueLabel);
        card.add(textBlock, BorderLayout.CENTER);
        return card;
    }

    public static JPanel createFieldGroup(String labelText, JComponent field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        group.add(lbl);
        group.add(Box.createVerticalStrut(4));
        group.add(field);
        return group;
    }

    public static JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        styleInputField(tf);
        return tf;
    }

    public static void styleInputField(JComponent field) {
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_WHITE);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        if (field instanceof JTextField) {
            ((JTextField) field).setCaretColor(TEXT_WHITE);
        }
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    public static JLabel createMutedLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_MUTED);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        return lbl;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(new Color(38, 49, 68));
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(30, 58, 138));
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setBackground(BG_INPUT);
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
    }

    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String val = value != null ? value.toString() : "";
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            lbl.setBorder(new EmptyBorder(0, 10, 0, 10));

            if (!isSelected) {
                if (val.contains("Available") || val.contains("Completed")) {
                    lbl.setForeground(STATUS_EMERALD);
                } else if (val.contains("In Use") || val.contains("Approved")) {
                    lbl.setForeground(STATUS_PURPLE);
                } else if (val.contains("Reserved") || val.contains("Pending")) {
                    lbl.setForeground(STATUS_AMBER);
                } else if (val.contains("Maintenance") || val.contains("Rejected") || val.contains("Cancelled")) {
                    lbl.setForeground(STATUS_ROSE);
                } else {
                    lbl.setForeground(TEXT_WHITE);
                }
            }
            return lbl;
        }
    }

    @FunctionalInterface
    public interface SimpleDocumentListener extends DocumentListener {
        void update(DocumentEvent e);
        @Override default void insertUpdate(DocumentEvent e) { update(e); }
        @Override default void removeUpdate(DocumentEvent e) { update(e); }
        @Override default void changedUpdate(DocumentEvent e) { update(e); }
    }
}
