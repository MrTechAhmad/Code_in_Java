package main;

import donor.Donor;
import donor.InvalidBloodGroupException;
import donor.Person;
import hospital.BloodRequest;
import hospital.Hospital;
import retailer.Retailer;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * BloodDonorGUI - Main Swing Application Window.
 * OOP Concepts: Event-driven programming, Composition, Inner classes,
 *               ActionListener, Polymorphism in GUI components
 */
public class BloodDonorGUI extends JFrame {

    // ── Colors & Fonts (Design Constants) ─────────────────────────────────────
    private static final Color PRIMARY_RED   = new Color(180, 30, 30);
    private static final Color DARK_BG       = new Color(30, 30, 40);
    private static final Color CARD_BG       = new Color(45, 45, 58);
    private static final Color ACCENT_WHITE  = new Color(240, 240, 245);
    private static final Color SUCCESS_GREEN = new Color(46, 160, 67);
    private static final Color BORDER_COLOR  = new Color(70, 70, 85);
    private static final Font  TITLE_FONT    = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font  LABEL_FONT    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  BUTTON_FONT   = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font  TABLE_FONT    = new Font("Segoe UI", Font.PLAIN, 12);

    // ── Core data objects (application state) ────────────────────────────────
    private Retailer currentRetailer;
    private List<Hospital> hospitals;
    private List<Retailer> retailers;

    // ── UI Panels ─────────────────────────────────────────────────────────────
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JPanel sideNav;

    // ── Table models ─────────────────────────────────────────────────────────
    private DefaultTableModel donorTableModel;
    private DefaultTableModel retailerTableModel;
    private DefaultTableModel hospitalTableModel;
    private DefaultTableModel requestTableModel;
    private DefaultTableModel searchTableModel;

    // ── Stats labels ─────────────────────────────────────────────────────────
    private JLabel lblTotalDonors;
    private JLabel lblAvailDonors;
    private JLabel lblTotalRetailers;
    private JLabel lblTotalHospitals;

    // ── Constructor ───────────────────────────────────────────────────────────

    public BloodDonorGUI() {
        // Init data
        hospitals   = new ArrayList<>();
        retailers   = new ArrayList<>();
        currentRetailer = null;

        showLoginScreen();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  LOGIN SCREEN
    // ══════════════════════════════════════════════════════════════════════════

    private void showLoginScreen() {
        setTitle("Blood Donor Finder System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 360);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(DARK_BG);

        // Top banner
        JPanel banner = new JPanel();
        banner.setBackground(PRIMARY_RED);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 0));
        JLabel title = new JLabel("🩸 Blood Donor Finder System");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);
        banner.add(title);

        // Form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLbl = styledLabel("Username:");
        JTextField userField = styledField();
        JLabel passLbl = styledLabel("Password:");
        JPasswordField passField = new JPasswordField(15);
        styleTextField(passField);

        JButton loginBtn = createButton("Login", PRIMARY_RED);
        JButton adminBtn = createButton("Enter as Admin", new Color(60, 100, 180));

        gbc.gridx = 0; gbc.gridy = 0; form.add(userLbl, gbc);
        gbc.gridx = 1; form.add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(passLbl, gbc);
        gbc.gridx = 1; form.add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(loginBtn, gbc);
        gbc.gridy = 3;
        form.add(adminBtn, gbc);

        // Footer
        JLabel footer = new JLabel("COMSATS University — OOP Project (CSC241)", JLabel.CENTER);
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        footer.setForeground(new Color(150, 150, 170));
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        // Login logic
        loginBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());
            if (u.equals("user") && p.equals("1234")) {
                dispose();
                initMainWindow(false);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid credentials!\nUse  user / 1234", "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        adminBtn.addActionListener(e -> {
            String p = JOptionPane.showInputDialog(this, "Enter admin password:", "Admin Access",
                    JOptionPane.PLAIN_MESSAGE);
            if ("admin123".equals(p)) {
                dispose();
                initMainWindow(true);
            } else if (p != null) {
                JOptionPane.showMessageDialog(this, "Wrong password.", "Access Denied",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        root.add(banner, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  MAIN WINDOW
    // ══════════════════════════════════════════════════════════════════════════

    private void initMainWindow(boolean isAdmin) {
        setTitle("Blood Donor Finder System" + (isAdmin ? " [Admin]" : ""));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(DARK_BG);

        // ── Top bar ──
        JPanel topBar = createTopBar(isAdmin);

        // ── Side navigation ──
        sideNav = createSideNav(isAdmin);

        // ── Main content area (CardLayout) ──
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(DARK_BG);

        // Add all panels
        mainPanel.add(buildDashboardPanel(), "DASHBOARD");
        mainPanel.add(buildAddDonorPanel(), "ADD_DONOR");
        mainPanel.add(buildDonorsListPanel(), "DONORS_LIST");
        mainPanel.add(buildSearchPanel(), "SEARCH");
        mainPanel.add(buildRetailerPanel(), "RETAILER");
        mainPanel.add(buildHospitalPanel(), "HOSPITAL");
        mainPanel.add(buildBloodRequestPanel(), "BLOOD_REQUEST");
        if (isAdmin) mainPanel.add(buildStatsPanel(), "STATS");

        root.add(topBar, BorderLayout.NORTH);
        root.add(sideNav, BorderLayout.WEST);
        root.add(mainPanel, BorderLayout.CENTER);

        setContentPane(root);
        setVisible(true);

        cardLayout.show(mainPanel, "DASHBOARD");
    }

    // ── Top Bar ──────────────────────────────────────────────────────────────

    private JPanel createTopBar(boolean isAdmin) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(PRIMARY_RED);
        bar.setPreferredSize(new Dimension(0, 55));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel logo = new JLabel("🩸  Blood Donor Finder System");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);

        JLabel role = new JLabel(isAdmin ? "🔑 Admin Mode" : "👤 User Mode");
        role.setFont(LABEL_FONT);
        role.setForeground(new Color(255, 200, 200));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setBackground(new Color(140, 20, 20));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            dispose();
            new BloodDonorGUI();
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        right.setOpaque(false);
        right.add(role);
        right.add(logoutBtn);

        bar.add(logo, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Side Navigation ──────────────────────────────────────────────────────

    private JPanel createSideNav(boolean isAdmin) {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(CARD_BG);
        nav.setPreferredSize(new Dimension(190, 0));
        nav.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));

        String[][] items = {
            {"🏠", "Dashboard", "DASHBOARD"},
            {"➕", "Add Donor", "ADD_DONOR"},
            {"📋", "Donors List", "DONORS_LIST"},
            {"🔍", "Search Donors", "SEARCH"},
            {"🏪", "Retailers", "RETAILER"},
            {"🏥", "Hospitals", "HOSPITAL"},
            {"🩸", "Blood Request", "BLOOD_REQUEST"},
        };

        for (String[] item : items) {
            nav.add(navButton(item[0] + "  " + item[1], item[2]));
            nav.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        if (isAdmin) {
            nav.add(navButton("📊  Statistics", "STATS"));
        }

        nav.add(Box.createVerticalGlue());
        return nav;
    }

    private JButton navButton(String text, String card) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(ACCENT_WHITE);
        btn.setBackground(CARD_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(PRIMARY_RED); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(CARD_BG); }
        });
        btn.addActionListener(e -> {
            cardLayout.show(mainPanel, card);
            if ("DONORS_LIST".equals(card)) refreshDonorTable();
            if ("STATS".equals(card)) updateStatLabels();
        });
        return btn;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  DASHBOARD PANEL
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Dashboard — Overview");
        heading.setFont(TITLE_FONT);
        heading.setForeground(ACCENT_WHITE);

        // Stat cards row
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setOpaque(false);

        lblTotalDonors    = statCard("Total Donors",    "0", PRIMARY_RED);
        lblAvailDonors    = statCard("Available",        "0", SUCCESS_GREEN);
        lblTotalRetailers = statCard("Retailers",        "0", new Color(60, 100, 200));
        lblTotalHospitals = statCard("Hospitals",        "0", new Color(150, 80, 200));

        cards.add(lblTotalDonors.getParent());
        cards.add(lblAvailDonors.getParent());
        cards.add(lblTotalRetailers.getParent());
        cards.add(lblTotalHospitals.getParent());

        // Quick info panel
        JPanel info = new JPanel(new BorderLayout());
        info.setBackground(CARD_BG);
        info.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel infoTitle = new JLabel("Quick Guide");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        infoTitle.setForeground(ACCENT_WHITE);

        JTextArea infoText = new JTextArea(
            "Welcome to the Blood Donor Finder System!\n\n" +
            "• Add Donor      — Register a new blood donor with full medical details\n" +
            "• Donors List    — Browse all registered donors and update status\n" +
            "• Search Donors  — Find donors by blood group or compatibility\n" +
            "• Retailers      — Register blood collection centers\n" +
            "• Hospitals      — Register hospitals and link them to retailers\n" +
            "• Blood Request  — Hospitals can request blood and see matching donors\n\n" +
            "Data is automatically persisted to donors.dat on each operation."
        );
        infoText.setFont(LABEL_FONT);
        infoText.setForeground(new Color(200, 200, 215));
        infoText.setBackground(CARD_BG);
        infoText.setEditable(false);
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);

        info.add(infoTitle, BorderLayout.NORTH);
        info.add(infoText, BorderLayout.CENTER);

        p.add(heading, BorderLayout.NORTH);
        p.add(cards, BorderLayout.CENTER);
        p.add(info, BorderLayout.SOUTH);

        updateStatLabels();
        return p;
    }

    /** Helper — creates stat card and returns the number label for later updates */
    private JLabel statCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(18, 16, 18, 16)));

        JLabel num = new JLabel(value);
        num.setFont(new Font("Segoe UI", Font.BOLD, 32));
        num.setForeground(accent);

        JLabel lbl = new JLabel(title);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(new Color(180, 180, 195));

        card.add(num, BorderLayout.CENTER);
        card.add(lbl, BorderLayout.SOUTH);
        return num;
    }

    private void updateStatLabels() {
        int total = currentRetailer != null ? currentRetailer.getRegisteredDonors().size() : 0;
        long avail = currentRetailer != null ? currentRetailer.getAvailableDonorsCount() : 0;
        if (lblTotalDonors    != null) lblTotalDonors.setText(String.valueOf(total));
        if (lblAvailDonors    != null) lblAvailDonors.setText(String.valueOf(avail));
        if (lblTotalRetailers != null) lblTotalRetailers.setText(String.valueOf(retailers.size()));
        if (lblTotalHospitals != null) lblTotalHospitals.setText(String.valueOf(hospitals.size()));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ADD DONOR PANEL
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildAddDonorPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = sectionTitle("➕  Register New Donor");
        p.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Fields
        JTextField nameField     = styledField();
        JTextField fatherField   = styledField();
        JTextField cnicField     = styledField();
        cnicField.setToolTipText("Format: XXXXX-XXXXXXX-X");
        JTextField addressField  = styledField();
        JTextField contactField  = styledField();
        contactField.setToolTipText("Format: 03XX-XXXXXXX");
        JTextField ageField      = styledField();
        JComboBox<String> bloodGroupBox = new JComboBox<>(
                new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        styleCombo(bloodGroupBox);
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        styleCombo(genderBox);
        JComboBox<String> statusBox = new JComboBox<>(
                new String[]{"Healthy", "Mild Condition", "Under Medication", "Unavailable"});
        styleCombo(statusBox);
        JCheckBox availBox = new JCheckBox("Mark as Available");
        availBox.setFont(LABEL_FONT);
        availBox.setForeground(ACCENT_WHITE);
        availBox.setBackground(CARD_BG);
        availBox.setSelected(true);

        String[][] fields = {
            {"Full Name *", ""}, {"Father's Name *", ""},
            {"CNIC *", ""}, {"Address", ""},
            {"Contact Number *", ""}, {"Age *", ""}
        };
        JTextField[] inputs = {nameField, fatherField, cnicField, addressField, contactField, ageField};

        for (int i = 0; i < fields.length; i++) {
            int col = (i % 2) * 2;
            int row = i / 2;
            gbc.gridx = col; gbc.gridy = row; gbc.weightx = 0;
            form.add(styledLabel(fields[i][0]), gbc);
            gbc.gridx = col + 1; gbc.weightx = 1;
            form.add(inputs[i], gbc);
        }

        int r = 3;
        addFormRow(form, gbc, 0, r, "Blood Group *", bloodGroupBox);
        addFormRow(form, gbc, 2, r, "Gender *", genderBox);
        r++;
        addFormRow(form, gbc, 0, r, "Health Status", statusBox);
        gbc.gridx = 2; gbc.gridy = r; form.add(availBox, gbc);

        // Buttons
        r++;
        JButton saveBtn   = createButton("💾  Save Donor", SUCCESS_GREEN);
        JButton clearBtn  = createButton("🔄  Clear Form", new Color(90, 90, 110));
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.add(saveBtn);
        btnRow.add(clearBtn);
        gbc.gridx = 0; gbc.gridy = r; gbc.gridwidth = 4;
        form.add(btnRow, gbc);

        // Save action
        saveBtn.addActionListener(e -> {
            try {
                // Validation
                if (nameField.getText().trim().isEmpty())
                    throw new IllegalArgumentException("Full name is required.");
                if (cnicField.getText().trim().isEmpty())
                    throw new IllegalArgumentException("CNIC is required.");
                int age = Integer.parseInt(ageField.getText().trim());

                Donor donor = new Donor(
                        nameField.getText().trim(),
                        fatherField.getText().trim(),
                        cnicField.getText().trim(),
                        addressField.getText().trim(),
                        contactField.getText().trim(),
                        (String) bloodGroupBox.getSelectedItem(),
                        (String) statusBox.getSelectedItem(),
                        age,
                        (String) genderBox.getSelectedItem()
                );
                donor.setAvailable(availBox.isSelected());

                // Upcasting Demo: treating Donor as Person
                Person p2 = donor; // upcasting
                System.out.println("[Upcasting] Person.getRole(): " + ((Donor) p2).getRole()); // downcasting

                if (currentRetailer == null) {
                    JOptionPane.showMessageDialog(p,
                            "Please register a Retailer first before adding donors.",
                            "No Retailer", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                boolean added = currentRetailer.addDonor(donor);
                if (added) {
                    JOptionPane.showMessageDialog(p,
                            "Donor registered successfully!\n" + donor.getDisplayInfo(),
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearFields(nameField, fatherField, cnicField, addressField,
                                contactField, ageField);
                    updateStatLabels();
                } else {
                    JOptionPane.showMessageDialog(p,
                            "Donor with this CNIC already exists.",
                            "Duplicate Entry", JOptionPane.WARNING_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(p, "Age must be a valid number.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            } catch (InvalidBloodGroupException ex) {
                JOptionPane.showMessageDialog(p, ex.getMessage(), "Invalid Blood Group",
                        JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(p, ex.getMessage(), "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        clearBtn.addActionListener(e -> clearFields(nameField, fatherField, cnicField,
                addressField, contactField, ageField));

        JScrollPane scroll = new JScrollPane(form);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  DONORS LIST PANEL
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildDonorsListPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(sectionTitle("📋  Registered Donors"), BorderLayout.NORTH);

        String[] cols = {"ID","Name","Father Name","CNIC","Blood Group","Age",
                          "Gender","Contact","Health Status","Available"};
        donorTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildStyledTable(donorTableModel);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // Toolbar
        JButton refreshBtn = createButton("🔄 Refresh", new Color(60, 100, 200));
        JButton removeBtn  = createButton("🗑️ Remove Selected", PRIMARY_RED);
        JButton exportBtn  = createButton("📤 Export to Text", new Color(80, 130, 80));

        refreshBtn.addActionListener(e -> refreshDonorTable());
        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(p, "Select a donor to remove.", "Selection Required",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) donorTableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(p,
                    "Remove donor ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION && currentRetailer != null) {
                currentRetailer.removeDonorById(id);
                refreshDonorTable();
                updateStatLabels();
            }
        });
        exportBtn.addActionListener(e -> {
            if (currentRetailer != null) {
                currentRetailer.exportDonorsToText("donors_export.txt");
                JOptionPane.showMessageDialog(p, "Exported to donors_export.txt", "Done",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setOpaque(false);
        toolbar.add(refreshBtn); toolbar.add(removeBtn); toolbar.add(exportBtn);

        p.add(toolbar, BorderLayout.SOUTH);
        p.add(scroll, BorderLayout.CENTER);

        refreshDonorTable();
        return p;
    }

    private void refreshDonorTable() {
        if (donorTableModel == null) return;
        donorTableModel.setRowCount(0);
        if (currentRetailer != null) {
            for (Donor d : currentRetailer.getRegisteredDonors()) {
                donorTableModel.addRow(d.toTableRow());
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SEARCH PANEL
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildSearchPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(sectionTitle("🔍  Search Donors"), BorderLayout.NORTH);

        // Search controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        controls.setBackground(CARD_BG);
        controls.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel filterLabel = styledLabel("Search by:");
        JComboBox<String> filterBox = new JComboBox<>(
                new String[]{"Blood Group (Exact)", "Blood Group (Compatible)", "Name", "CNIC"});
        styleCombo(filterBox);
        filterBox.setPreferredSize(new Dimension(200, 32));

        JTextField searchField = styledField();
        searchField.setPreferredSize(new Dimension(200, 32));
        searchField.setToolTipText("Enter search value");

        JButton searchBtn = createButton("🔍  Search", PRIMARY_RED);
        JButton clearBtn  = createButton("Clear", new Color(90, 90, 110));

        controls.add(filterLabel);
        controls.add(filterBox);
        controls.add(styledLabel("Value:"));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(clearBtn);

        // Results table
        String[] cols = {"ID","Name","Blood Group","Age","Gender","Contact","Available","Can Donate To"};
        searchTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildStyledTable(searchTableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        JLabel resultCount = new JLabel("Results: 0");
        resultCount.setForeground(new Color(180, 180, 195));
        resultCount.setFont(LABEL_FONT);
        resultCount.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 0));

        searchBtn.addActionListener(e -> {
            if (currentRetailer == null) {
                JOptionPane.showMessageDialog(p, "No retailer registered yet.", "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            searchTableModel.setRowCount(0);
            String val = searchField.getText().trim();
            String filter = (String) filterBox.getSelectedItem();
            List<Donor> results = new ArrayList<>();

            try {
                if (val.isEmpty() && !filter.contains("Blood Group"))
                    throw new IllegalArgumentException("Please enter a search value.");

                if (filter.equals("Blood Group (Exact)")) {
                    String bg = val.isEmpty() ? (String) filterBox.getSelectedItem() : val.toUpperCase();
                    results = currentRetailer.searchByBloodGroup(val.toUpperCase());
                } else if (filter.equals("Blood Group (Compatible)")) {
                    results = currentRetailer.searchCompatibleDonors(val.toUpperCase());
                } else if (filter.equals("Name")) {
                    results = currentRetailer.searchByName(val);
                } else {
                    // CNIC search
                    Donor found = currentRetailer.searchByCNIC(val);
                    if (found != null) results.add(found);
                }

                for (Donor d : results) {
                    searchTableModel.addRow(new Object[]{
                            d.getDonorId(), d.getName(), d.getBloodGroup(),
                            d.getAge(), d.getGender(), d.getContactNumber(),
                            d.isAvailable() ? "Yes" : "No",
                            String.join(", ", d.canDonateTo())
                    });
                }
                resultCount.setText("Results: " + results.size());

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(p, ex.getMessage(), "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            searchTableModel.setRowCount(0);
            resultCount.setText("Results: 0");
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(resultCount, BorderLayout.WEST);

        p.add(controls, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  RETAILER PANEL
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildRetailerPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 15));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(sectionTitle("🏪  Blood Collection Centers (Retailers)"), BorderLayout.NORTH);

        // Registration form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(new CompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER_COLOR),
                        "Register New Retailer", TitledBorder.LEFT, TitledBorder.TOP,
                        LABEL_FONT, ACCENT_WHITE),
                BorderFactory.createEmptyBorder(10, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField rName     = styledField();
        JTextField rFather   = styledField();
        JTextField rCnic     = styledField();
        JTextField rAddress  = styledField();
        JTextField rContact  = styledField();
        JTextField rLicense  = styledField();

        addFormRow(form, gbc, 0, 0, "Center Name *", rName);
        addFormRow(form, gbc, 2, 0, "Owner Father Name", rFather);
        addFormRow(form, gbc, 0, 1, "CNIC *", rCnic);
        addFormRow(form, gbc, 2, 1, "Contact *", rContact);
        addFormRow(form, gbc, 0, 2, "Address", rAddress);
        addFormRow(form, gbc, 2, 2, "License No. *", rLicense);

        JButton regBtn = createButton("✅  Register Retailer", SUCCESS_GREEN);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        form.add(regBtn, gbc);

        // Table
        String[] cols = {"ID","Name","Father Name","CNIC","Address","Contact","License","Donors"};
        retailerTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildStyledTable(retailerTableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scroll.setPreferredSize(new Dimension(0, 180));

        regBtn.addActionListener(e -> {
            try {
                if (rName.getText().trim().isEmpty() || rLicense.getText().trim().isEmpty())
                    throw new IllegalArgumentException("Name and License are required.");

                Retailer r2 = new Retailer(
                        rName.getText().trim(), rFather.getText().trim(),
                        rCnic.getText().trim(), rAddress.getText().trim(),
                        rContact.getText().trim(), rLicense.getText().trim()
                );
                retailers.add(r2);
                if (currentRetailer == null) {
                    currentRetailer = r2;
                    currentRetailer.loadDonorsFromFile();
                }
                retailerTableModel.addRow(r2.toTableRow());
                updateStatLabels();
                clearFields(rName, rFather, rCnic, rAddress, rContact, rLicense);
                JOptionPane.showMessageDialog(p, "Retailer registered!\n" + r2.getDisplayInfo(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(p, ex.getMessage(), "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel tableSection = new JPanel(new BorderLayout(5, 5));
        tableSection.setOpaque(false);
        JLabel tLbl = styledLabel("Registered Retailers:");
        tableSection.add(tLbl, BorderLayout.NORTH);
        tableSection.add(scroll, BorderLayout.CENTER);

        p.add(form, BorderLayout.NORTH);
        p.add(tableSection, BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HOSPITAL PANEL
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildHospitalPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 15));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(sectionTitle("🏥  Hospitals"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(new CompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER_COLOR),
                        "Register New Hospital", TitledBorder.LEFT, TitledBorder.TOP,
                        LABEL_FONT, ACCENT_WHITE),
                BorderFactory.createEmptyBorder(10, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField hName    = styledField();
        JTextField hAddr    = styledField();
        JTextField hLicense = styledField();
        JTextField hContact = styledField();

        addFormRow(form, gbc, 0, 0, "Hospital Name *", hName);
        addFormRow(form, gbc, 2, 0, "License No. *", hLicense);
        addFormRow(form, gbc, 0, 1, "Address", hAddr);
        addFormRow(form, gbc, 2, 1, "Contact *", hContact);

        JButton regBtn = createButton("✅  Register Hospital", SUCCESS_GREEN);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        form.add(regBtn, gbc);

        String[] cols = {"ID","Name","Address","License","Contact","Linked Retailer"};
        hospitalTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildStyledTable(hospitalTableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        regBtn.addActionListener(e -> {
            try {
                if (hName.getText().trim().isEmpty())
                    throw new IllegalArgumentException("Hospital name is required.");
                Hospital hosp = new Hospital(
                        hName.getText().trim(), hAddr.getText().trim(),
                        hLicense.getText().trim(), hContact.getText().trim(),
                        currentRetailer // Composition: Hospital HAS-A Retailer
                );
                hospitals.add(hosp);
                hospitalTableModel.addRow(hosp.toTableRow());
                updateStatLabels();
                clearFields(hName, hAddr, hLicense, hContact);
                JOptionPane.showMessageDialog(p, "Hospital registered!\n" + hosp.getDisplayInfo(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(p, ex.getMessage(), "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel tableSection = new JPanel(new BorderLayout(5, 5));
        tableSection.setOpaque(false);
        tableSection.add(styledLabel("Registered Hospitals:"), BorderLayout.NORTH);
        tableSection.add(scroll, BorderLayout.CENTER);

        p.add(form, BorderLayout.NORTH);
        p.add(tableSection, BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  BLOOD REQUEST PANEL
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildBloodRequestPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 15));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(sectionTitle("🩸  Blood Request"), BorderLayout.NORTH);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JComboBox<String> hospBox = new JComboBox<>();
        styleCombo(hospBox);
        hospBox.setPreferredSize(new Dimension(200, 32));

        JComboBox<String> bgBox = new JComboBox<>(
                new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        styleCombo(bgBox);

        JTextField unitsField = styledField();
        unitsField.setPreferredSize(new Dimension(80, 32));

        JButton requestBtn = createButton("📨  Submit Request", PRIMARY_RED);
        JButton refreshHospBtn = createButton("🔄", new Color(80, 80, 100));

        form.add(styledLabel("Hospital:"));
        form.add(hospBox);
        form.add(refreshHospBtn);
        form.add(styledLabel("Blood Group:"));
        form.add(bgBox);
        form.add(styledLabel("Units:"));
        form.add(unitsField);
        form.add(requestBtn);

        // Result table
        String[] cols = {"Hospital","Blood Group","Units Requested","Donors Found","Status","Time"};
        requestTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable reqTable = buildStyledTable(requestTableModel);
        JScrollPane scroll = new JScrollPane(reqTable);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // Matching donors table
        String[] dCols = {"ID","Name","Blood Group","Age","Contact","Can Donate To"};
        DefaultTableModel matchModel = new DefaultTableModel(dCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable matchTable = buildStyledTable(matchModel);
        JScrollPane matchScroll = new JScrollPane(matchTable);
        matchScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR), "Matching Donors",
                TitledBorder.LEFT, TitledBorder.TOP, LABEL_FONT, ACCENT_WHITE));

        refreshHospBtn.addActionListener(e -> {
            hospBox.removeAllItems();
            for (Hospital h : hospitals) hospBox.addItem(h.getHospitalName());
        });

        requestBtn.addActionListener(e -> {
            try {
                if (hospBox.getItemCount() == 0)
                    throw new IllegalArgumentException("Register a hospital first.");
                int units = Integer.parseInt(unitsField.getText().trim());
                String bg = (String) bgBox.getSelectedItem();

                Hospital selected = null;
                String hospName = (String) hospBox.getSelectedItem();
                for (Hospital h : hospitals) {
                    if (h.getHospitalName().equals(hospName)) { selected = h; break; }
                }
                if (selected == null)
                    throw new IllegalArgumentException("Hospital not found.");

                // If no retailer linked, link current
                if (selected.getAssociatedRetailer() == null)
                    selected.setAssociatedRetailer(currentRetailer);

                BloodRequest req = selected.requestBlood(bg, units);
                requestTableModel.addRow(req.toTableRow());

                // Show compatible donors
                matchModel.setRowCount(0);
                List<Donor> compatible = selected.searchCompatibleDonors(bg);
                for (Donor d : compatible) {
                    matchModel.addRow(new Object[]{
                            d.getDonorId(), d.getName(), d.getBloodGroup(),
                            d.getAge(), d.getContactNumber(),
                            String.join(", ", d.canDonateTo())
                    });
                }

                String msg = String.format("Request submitted!\nStatus: %s\nMatching donors found: %d",
                        req.getStatus(), compatible.size());
                JOptionPane.showMessageDialog(p, msg, "Blood Request Result",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(p, "Enter valid number of units.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(p, ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Populate hospitals on load
        for (Hospital h : hospitals) hospBox.addItem(h.getHospitalName());

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll, matchScroll);
        split.setDividerLocation(200);
        split.setOpaque(false);
        split.setBorder(null);

        p.add(form, BorderLayout.NORTH);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  STATISTICS PANEL (Admin only)
    // ══════════════════════════════════════════════════════════════════════════

    private JPanel buildStatsPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 15));
        p.setBackground(DARK_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        p.add(sectionTitle("📊  Statistics Panel"), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(2, 2, 15, 15));
        content.setOpaque(false);

        // Blood group breakdown
        JPanel bgPanel = new JPanel(new BorderLayout(5, 5));
        bgPanel.setBackground(CARD_BG);
        bgPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel bgTitle = new JLabel("Blood Group Breakdown");
        bgTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bgTitle.setForeground(ACCENT_WHITE);
        JTextArea bgArea = new JTextArea();
        bgArea.setFont(TABLE_FONT);
        bgArea.setForeground(ACCENT_WHITE);
        bgArea.setBackground(CARD_BG);
        bgArea.setEditable(false);
        bgPanel.add(bgTitle, BorderLayout.NORTH);
        bgPanel.add(bgArea, BorderLayout.CENTER);

        // Total counts
        JPanel countPanel = new JPanel(new GridLayout(4, 2, 5, 10));
        countPanel.setBackground(CARD_BG);
        countPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton refreshStats = createButton("🔄 Refresh Stats", new Color(60, 100, 200));
        refreshStats.addActionListener(e -> {
            bgArea.setText("");
            if (currentRetailer != null) {
                Map<String, Integer> stats = currentRetailer.getBloodGroupStats();
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, Integer> entry : stats.entrySet()) {
                    sb.append(String.format("  %-6s : %d donor(s)\n", entry.getKey(), entry.getValue()));
                }
                bgArea.setText(sb.toString());
            } else {
                bgArea.setText("  No retailer registered yet.");
            }
        });

        content.add(bgPanel);

        JPanel miscPanel = new JPanel(new GridLayout(5, 1, 0, 10));
        miscPanel.setBackground(CARD_BG);
        miscPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel mTitle = new JLabel("System Statistics");
        mTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        mTitle.setForeground(ACCENT_WHITE);
        JLabel statTotal  = new JLabel();
        JLabel statAvail  = new JLabel();
        JLabel statRetail = new JLabel();
        JLabel statHosp   = new JLabel();
        for (JLabel l : new JLabel[]{statTotal, statAvail, statRetail, statHosp, mTitle}) {
            l.setForeground(ACCENT_WHITE);
            l.setFont(LABEL_FONT);
        }
        miscPanel.add(mTitle);
        miscPanel.add(statTotal); miscPanel.add(statAvail);
        miscPanel.add(statRetail); miscPanel.add(statHosp);

        refreshStats.addActionListener(e -> {
            int tot = currentRetailer != null ? currentRetailer.getRegisteredDonors().size() : 0;
            long av = currentRetailer != null ? currentRetailer.getAvailableDonorsCount() : 0;
            statTotal.setText("Total Donors: " + tot);
            statAvail.setText("Available Donors: " + av);
            statRetail.setText("Retailers: " + retailers.size());
            statHosp.setText("Hospitals: " + hospitals.size());
        });

        content.add(miscPanel);
        content.add(refreshStats);

        p.add(content, BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER & STYLING METHODS
    // ══════════════════════════════════════════════════════════════════════════

    private JLabel sectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(TITLE_FONT);
        lbl.setForeground(ACCENT_WHITE);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return lbl;
    }

    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(new Color(200, 200, 215));
        return lbl;
    }

    private JTextField styledField() {
        JTextField field = new JTextField(15);
        styleTextField(field);
        return field;
    }

    private void styleTextField(JTextField field) {
        field.setFont(LABEL_FONT);
        field.setBackground(new Color(55, 55, 68));
        field.setForeground(ACCENT_WHITE);
        field.setCaretColor(ACCENT_WHITE);
        field.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private void styleCombo(JComboBox<?> box) {
        box.setFont(LABEL_FONT);
        box.setBackground(new Color(55, 55, 68));
        box.setForeground(ACCENT_WHITE);
        box.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON_FONT);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private JTable buildStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(TABLE_FONT);
        table.setBackground(CARD_BG);
        table.setForeground(ACCENT_WHITE);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(28);
        table.setSelectionBackground(PRIMARY_RED);
        table.setSelectionForeground(Color.WHITE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(60, 60, 75));
        header.setForeground(ACCENT_WHITE);
        return table;
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc,
                             int col, int row, String label, JComponent field) {
        gbc.gridx = col; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        form.add(styledLabel(label), gbc);
        gbc.gridx = col + 1; gbc.weightx = 1;
        form.add(field, gbc);
    }

    private void clearFields(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }
}
