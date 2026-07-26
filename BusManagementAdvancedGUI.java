import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class BusManagementAdvancedGUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Connection conn;

    private JLabel statusLabel;
    private JLabel dbStatusLabel;

    private String currentTable = "bus";

    private final String[] tables = {"bus", "conductor", "driver", "passanger", "ticket"};

    private final Map<String, JButton> navButtons = new HashMap<>();
    private final Map<String, DefaultTableModel> tableModels = new HashMap<>();
    private final Map<String, JLabel> rowCountLabels = new HashMap<>();
    private final Map<String, JLabel> columnCountLabels = new HashMap<>();

    private final Color NAVY = new Color(8, 14, 36);
    private final Color NAVY_LIGHT = new Color(20, 35, 75);
    private final Color PURPLE = new Color(88, 28, 135);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color SKY = new Color(56, 189, 248);
    private final Color GREEN = new Color(34, 197, 94);
    private final Color RED = new Color(239, 68, 68);
    private final Color ORANGE = new Color(245, 158, 11);

    public BusManagementAdvancedGUI() {
        configureFrame();
        connectDatabase();
        buildMainUI();

        cardLayout.show(contentPanel, "bus");
        setNavActive("bus");
        setStatus("Ready - Viewing Bus table");
    }

    // =========================================================
    // FRAME AND DATABASE
    // =========================================================

    private void configureFrame() {
        setTitle("Bus Management System");
        setSize(1250, 760);
        setMinimumSize(new Dimension(1050, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    if (conn != null && !conn.isClosed()) {
                        conn.close();
                    }
                } catch (Exception ignored) {
                }
            }
        });
    }

    private void connectDatabase() {
        try {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException ignored) {
            }

            String url = "jdbc:mysql://127.0.0.1:3306/bus_management";
            String user = "root";
            String password = "2303107";

            conn = DriverManager.getConnection(url, user, password);

            JOptionPane.showMessageDialog(
                    this,
                    "Database connected successfully.",
                    "Database",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database connection failed: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    private boolean isConnectedQuiet() {
        try {
            return conn != null && !conn.isClosed();
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean ensureConnection() {
        if (!isConnectedQuiet()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database is not connected.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
        return true;
    }

    private String q(String name) {
        return "`" + name.replace("`", "``") + "`";
    }

    // =========================================================
    // MAIN UI
    // =========================================================

    private void buildMainUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        root.add(createTopBar(), BorderLayout.NORTH);
        root.add(createSidebar(), BorderLayout.WEST);

        GradientPanel centerBackground = new GradientPanel(
                new Color(245, 248, 255),
                new Color(229, 235, 255),
                true
        );
        centerBackground.setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        centerBackground.add(contentPanel, BorderLayout.CENTER);
        root.add(centerBackground, BorderLayout.CENTER);

        root.add(createStatusBar(), BorderLayout.SOUTH);

        for (String table : tables) {
            contentPanel.add(createTablePanel(table), table);
        }
    }

    private JPanel createTopBar() {
        GradientPanel topPanel = new GradientPanel(NAVY, PURPLE, false);
        topPanel.setPreferredSize(new Dimension(0, 95));
        topPanel.setLayout(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("BUS MANAGEMENT SYSTEM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Modern transport dashboard for buses, drivers, conductors, passengers and tickets");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(215, 225, 255));

        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        rightBox.setOpaque(false);

        JLabel modeLabel = new PillLabel("PREMIUM DASHBOARD", new Color(255, 255, 255, 45), Color.WHITE);

        dbStatusLabel = new PillLabel(
                isConnectedQuiet() ? "DATABASE ONLINE" : "DATABASE OFFLINE",
                isConnectedQuiet() ? new Color(35, 170, 100) : new Color(210, 70, 70),
                Color.WHITE
        );

        rightBox.add(modeLabel);
        rightBox.add(dbStatusLabel);

        topPanel.add(titleBox, BorderLayout.WEST);
        topPanel.add(rightBox, BorderLayout.EAST);

        return topPanel;
    }

    private JPanel createSidebar() {
        GradientPanel side = new GradientPanel(NAVY, new Color(22, 35, 77), true);
        side.setPreferredSize(new Dimension(250, 0));
        side.setLayout(new BorderLayout());
        side.setBorder(new EmptyBorder(18, 14, 18, 14));

        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel logo = new JLabel("CONTROL CENTER", JLabel.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logo.setForeground(new Color(180, 210, 255));

        JLabel mini = new JLabel("Manage transport data", JLabel.CENTER);
        mini.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mini.setForeground(new Color(160, 170, 200));

        logoPanel.add(logo, BorderLayout.CENTER);
        logoPanel.add(mini, BorderLayout.SOUTH);

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        for (String table : tables) {
            SideNavButton btn = new SideNavButton(codeFor(table) + "   " + prettyName(table));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);

            btn.addActionListener(e -> switchTable(table));

            navButtons.put(table, btn);

            navPanel.add(btn);
            navPanel.add(Box.createVerticalStrut(10));
        }

        JPanel quickPanel = new JPanel();
        quickPanel.setOpaque(false);
        quickPanel.setLayout(new BoxLayout(quickPanel, BoxLayout.Y_AXIS));
        quickPanel.setBorder(new EmptyBorder(18, 0, 0, 0));

        JLabel quickTitle = new JLabel("QUICK ACTIONS");
        quickTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quickTitle.setForeground(new Color(180, 210, 255));
        quickTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        GlowButton refreshBtn = new GlowButton("Refresh Table", SKY, BLUE);
        GlowButton loginBtn = new GlowButton("Login", new Color(56, 189, 248), new Color(37, 99, 235));
        GlowButton signupBtn = new GlowButton("Sign Up", new Color(236, 72, 153), new Color(124, 58, 237));

        for (JButton b : new JButton[]{refreshBtn, loginBtn, signupBtn}) {
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        refreshBtn.addActionListener(e -> {
            DefaultTableModel model = tableModels.get(currentTable);
            if (model != null) {
                loadColumns(model, currentTable);
                loadData(model, currentTable);
            }
        });

        loginBtn.addActionListener(e -> showLoginScreen());
        signupBtn.addActionListener(e -> showSignupScreen());

        quickPanel.add(quickTitle);
        quickPanel.add(Box.createVerticalStrut(12));
        quickPanel.add(refreshBtn);
        quickPanel.add(Box.createVerticalStrut(10));
        quickPanel.add(loginBtn);
        quickPanel.add(Box.createVerticalStrut(10));
        quickPanel.add(signupBtn);

        side.add(logoPanel, BorderLayout.NORTH);
        side.add(navPanel, BorderLayout.CENTER);
        side.add(quickPanel, BorderLayout.SOUTH);

        return side;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(0, 34));
        bar.setBackground(NAVY);
        bar.setBorder(new EmptyBorder(0, 18, 0, 18));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLabel.setForeground(new Color(210, 225, 255));

        JLabel right = new JLabel("Bus Management System");
        right.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        right.setForeground(new Color(150, 165, 200));

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    private void switchTable(String table) {
        currentTable = table;
        cardLayout.show(contentPanel, table);
        setNavActive(table);
        setStatus("Viewing " + prettyName(table) + " table");
    }

    private void setNavActive(String activeTable) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (btn instanceof SideNavButton) {
                ((SideNavButton) btn).setActive(entry.getKey().equals(activeTable));
            }
        }
    }

    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText("  " + message);
        }
    }

    // =========================================================
    // TABLE PANEL
    // =========================================================

    private JPanel createTablePanel(String tableName) {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));

        GradientRoundedPanel hero = new GradientRoundedPanel(
                new Color(67, 56, 202),
                new Color(168, 85, 247),
                28
        );
        hero.setLayout(new BorderLayout(16, 10));
        hero.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1));
        titleBlock.setOpaque(false);

        JLabel heading = new JLabel(codeFor(tableName) + "  " + prettyName(tableName) + " Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setForeground(Color.WHITE);

        JLabel subHeading = new JLabel("Add, update, delete, search and view all records");
        subHeading.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subHeading.setForeground(new Color(235, 235, 255));

        titleBlock.add(heading);
        titleBlock.add(subHeading);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        statsPanel.setOpaque(false);

        JLabel rowValue = new JLabel("0");
        JLabel colValue = new JLabel("0");

        rowCountLabels.put(tableName, rowValue);
        columnCountLabels.put(tableName, colValue);

        statsPanel.add(createStatCard("Records", rowValue, "REC"));
        statsPanel.add(createStatCard("Columns", colValue, "COL"));

        hero.add(titleBlock, BorderLayout.WEST);
        hero.add(statsPanel, BorderLayout.EAST);

        panel.add(hero, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable dataTable = new JTable(model);
        styleTable(dataTable);

        tableModels.put(tableName, model);

        loadColumns(model, tableName);
        loadData(model, tableName);

        RoundedPanel tableCard = new RoundedPanel(Color.WHITE, 26, true);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel tableTitle = new JLabel(prettyName(tableName) + " Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        tableTitle.setForeground(new Color(25, 35, 70));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);

        JPanel buttonPanel = new RoundedPanel(new Color(255, 255, 255, 235), 24, true);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 16, 14));
        buttonPanel.setBorder(new EmptyBorder(4, 4, 4, 4));

        JButton addBtn = new GlowButton("Add", GREEN, new Color(22, 163, 74));
        JButton updateBtn = new GlowButton("Update", new Color(59, 130, 246), BLUE);
        JButton deleteBtn = new GlowButton("Delete", RED, new Color(185, 28, 28));
        JButton searchBtn = new GlowButton("Search", ORANGE, new Color(217, 119, 6));
        JButton viewBtn = new GlowButton("View All", new Color(139, 92, 246), new Color(109, 40, 217));

        for (JButton btn : new JButton[]{addBtn, updateBtn, deleteBtn, searchBtn, viewBtn}) {
            btn.setPreferredSize(new Dimension(135, 42));
            buttonPanel.add(btn);
        }

        addBtn.addActionListener(e -> addRecord(model, tableName));
        updateBtn.addActionListener(e -> updateRecord(model, dataTable, tableName));
        deleteBtn.addActionListener(e -> deleteRecord(model, dataTable, tableName));
        searchBtn.addActionListener(e -> searchRecord(model, dataTable));
        viewBtn.addActionListener(e -> loadData(model, tableName));

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatCard(String caption, JLabel value, String code) {
        RoundedPanel card = new RoundedPanel(new Color(255, 255, 255, 55), 20, false);
        card.setPreferredSize(new Dimension(135, 70));
        card.setLayout(new BorderLayout(8, 0));
        card.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel codeLabel = new JLabel(code, JLabel.CENTER);
        codeLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        codeLabel.setForeground(Color.WHITE);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);

        value.setFont(new Font("Segoe UI", Font.BOLD, 22));
        value.setForeground(Color.WHITE);

        JLabel cap = new JLabel(caption);
        cap.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cap.setForeground(new Color(235, 235, 255));

        text.add(value);
        text.add(cap);

        card.add(codeLabel, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);

        return card;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setSelectionBackground(new Color(79, 70, 229));
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 42));
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );

                label.setBackground(NAVY_LIGHT);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                label.setHorizontalAlignment(JLabel.LEFT);
                label.setOpaque(true);

                return label;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );

                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                if (isSelected) {
                    label.setBackground(new Color(79, 70, 229));
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(row % 2 == 0 ? new Color(248, 250, 255) : Color.WHITE);
                    label.setForeground(new Color(35, 45, 75));
                }

                label.setOpaque(true);
                return label;
            }
        });
    }

    // =========================================================
    // DATABASE OPERATIONS
    // =========================================================

    private void loadColumns(DefaultTableModel model, String tableName) {
        if (!isConnectedQuiet()) {
            model.setColumnIdentifiers(new String[]{"Database not connected"});
            return;
        }

        try (
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM " + q(tableName) + " LIMIT 1")
        ) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            String[] cols = new String[columnCount];

            for (int i = 1; i <= columnCount; i++) {
                cols[i - 1] = meta.getColumnName(i);
            }

            model.setColumnIdentifiers(cols);

            JLabel colLabel = columnCountLabels.get(tableName);
            if (colLabel != null) {
                colLabel.setText(String.valueOf(columnCount));
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Column Load Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    private void loadData(DefaultTableModel model, String tableName) {
        if (!isConnectedQuiet()) {
            setStatus("Database not connected");
            return;
        }

        model.setRowCount(0);

        try (
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM " + q(tableName))
        ) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            while (rs.next()) {
                String[] row = new String[columnCount];

                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getString(i);
                }

                model.addRow(row);
            }

            JLabel rowLabel = rowCountLabels.get(tableName);
            if (rowLabel != null) {
                rowLabel.setText(String.valueOf(model.getRowCount()));
            }

            JLabel colLabel = columnCountLabels.get(tableName);
            if (colLabel != null) {
                colLabel.setText(String.valueOf(model.getColumnCount()));
            }

            setStatus("Loaded " + model.getRowCount() + " records from " + prettyName(tableName));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data Load Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    private void addRecord(DefaultTableModel model, String tableName) {
        if (!ensureConnection()) return;

        JTextField[] fields = new JTextField[model.getColumnCount()];

        JPanel inputPanel = new JPanel(new GridLayout(model.getColumnCount(), 2, 10, 10));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        for (int i = 0; i < model.getColumnCount(); i++) {
            JLabel label = new JLabel(model.getColumnName(i));
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(new Color(30, 45, 80));

            fields[i] = new JTextField();
            styleInputField(fields[i]);

            inputPanel.add(label);
            inputPanel.add(fields[i]);
        }

        JScrollPane formScroll = new JScrollPane(inputPanel);
        formScroll.setBorder(null);
        formScroll.setPreferredSize(new Dimension(520, Math.min(460, Math.max(180, model.getColumnCount() * 54))));

        int result = JOptionPane.showConfirmDialog(
                this,
                formScroll,
                "Add New " + prettyName(tableName),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                StringBuilder sql = new StringBuilder("INSERT INTO " + q(tableName) + " VALUES(");

                for (int i = 0; i < fields.length; i++) {
                    sql.append("?");
                    if (i < fields.length - 1) {
                        sql.append(",");
                    }
                }

                sql.append(")");

                try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                    for (int i = 0; i < fields.length; i++) {
                        pstmt.setString(i + 1, fields[i].getText());
                    }

                    pstmt.executeUpdate();
                }

                loadData(model, tableName);

                JOptionPane.showMessageDialog(
                        this,
                        "Record added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                setStatus("Added new record to " + prettyName(tableName));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Error: " + ex.getMessage(),
                        "Insert Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        }
    }

    private void updateRecord(DefaultTableModel model, JTable dataTable, String tableName) {
        if (!ensureConnection()) return;

        int viewRow = dataTable.getSelectedRow();

        if (viewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a row to update.",
                    "No Row Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int row = dataTable.convertRowIndexToModel(viewRow);
        String originalPrimaryKeyValue = String.valueOf(model.getValueAt(row, 0));

        JTextField[] fields = new JTextField[model.getColumnCount()];

        JPanel inputPanel = new JPanel(new GridLayout(model.getColumnCount(), 2, 10, 10));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        for (int i = 0; i < model.getColumnCount(); i++) {
            JLabel label = new JLabel(model.getColumnName(i));
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(new Color(30, 45, 80));

            Object value = model.getValueAt(row, i);
            fields[i] = new JTextField(value == null ? "" : value.toString());
            styleInputField(fields[i]);

            if (i == 0) {
                fields[i].setEditable(false);
                fields[i].setBackground(new Color(240, 244, 250));
                fields[i].setToolTipText("Primary key cannot be changed here.");
            }

            inputPanel.add(label);
            inputPanel.add(fields[i]);
        }

        JScrollPane formScroll = new JScrollPane(inputPanel);
        formScroll.setBorder(null);
        formScroll.setPreferredSize(new Dimension(520, Math.min(460, Math.max(180, model.getColumnCount() * 54))));

        int result = JOptionPane.showConfirmDialog(
                this,
                formScroll,
                "Update " + prettyName(tableName),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String pk = model.getColumnName(0);

                StringBuilder sql = new StringBuilder("UPDATE " + q(tableName) + " SET ");

                for (int i = 1; i < fields.length; i++) {
                    sql.append(q(model.getColumnName(i))).append("=?");

                    if (i < fields.length - 1) {
                        sql.append(",");
                    }
                }

                sql.append(" WHERE ").append(q(pk)).append("=?");

                try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                    for (int i = 1; i < fields.length; i++) {
                        pstmt.setString(i, fields[i].getText());
                    }

                    pstmt.setString(fields.length, originalPrimaryKeyValue);
                    pstmt.executeUpdate();
                }

                loadData(model, tableName);

                JOptionPane.showMessageDialog(
                        this,
                        "Record updated successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                setStatus("Updated record in " + prettyName(tableName));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Error: " + ex.getMessage(),
                        "Update Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        }
    }

    private void deleteRecord(DefaultTableModel model, JTable dataTable, String tableName) {
        if (!ensureConnection()) return;

        int viewRow = dataTable.getSelectedRow();

        if (viewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a row to delete.",
                    "No Row Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int row = dataTable.convertRowIndexToModel(viewRow);

        try {
            String pk = model.getColumnName(0);
            String sql = "DELETE FROM " + q(tableName) + " WHERE " + q(pk) + "=?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, model.getValueAt(row, 0).toString());
                pstmt.executeUpdate();
            }

            loadData(model, tableName);

            JOptionPane.showMessageDialog(
                    this,
                    "Record deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            setStatus("Deleted record from " + prettyName(tableName));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    private void searchRecord(DefaultTableModel model, JTable dataTable) {
        if (model.getColumnCount() == 0) {
            JOptionPane.showMessageDialog(this, "No columns available for search.");
            return;
        }

        String column = (String) JOptionPane.showInputDialog(
                this,
                "Select column to search:",
                "Search Record",
                JOptionPane.QUESTION_MESSAGE,
                null,
                getColumnNames(model),
                model.getColumnName(0)
        );

        if (column == null) return;

        String searchTerm = JOptionPane.showInputDialog(
                this,
                "Enter value to search in '" + column + "':"
        );

        if (searchTerm == null) return;

        int columnIndex = getColumnIndex(model, column);

        if (columnIndex == -1) {
            JOptionPane.showMessageDialog(this, "Invalid column selected.");
            return;
        }

        boolean found = false;

        for (int i = 0; i < model.getRowCount(); i++) {
            Object value = model.getValueAt(i, columnIndex);

            if (value != null && value.toString().equalsIgnoreCase(searchTerm)) {
                int viewRow = dataTable.convertRowIndexToView(i);
                int viewColumn = dataTable.convertColumnIndexToView(columnIndex);

                if (viewRow != -1 && viewColumn != -1) {
                    dataTable.setRowSelectionInterval(viewRow, viewRow);
                    dataTable.scrollRectToVisible(dataTable.getCellRect(viewRow, viewColumn, true));
                }

                found = true;
                setStatus("Search found record where " + column + " = " + searchTerm);
                break;
            }
        }

        if (!found) {
            JOptionPane.showMessageDialog(
                    this,
                    "No record found with " + column + " = " + searchTerm,
                    "Not Found",
                    JOptionPane.INFORMATION_MESSAGE
            );
            setStatus("Search completed - No matching record found");
        }
    }

    private String[] getColumnNames(DefaultTableModel model) {
        String[] cols = new String[model.getColumnCount()];

        for (int i = 0; i < model.getColumnCount(); i++) {
            cols[i] = model.getColumnName(i);
        }

        return cols;
    }

    private int getColumnIndex(DefaultTableModel model, String columnName) {
        for (int i = 0; i < model.getColumnCount(); i++) {
            if (model.getColumnName(i).equalsIgnoreCase(columnName)) {
                return i;
            }
        }

        return -1;
    }

    // =========================================================
    // LOGIN AND SIGNUP
    // =========================================================

    private boolean loginUser(String username, String password) {
        if (!ensureConnection()) return false;

        try {
            String sql = "SELECT `role` FROM `users` WHERE `username`=? AND `password`=?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        String role = rs.getString("role");

                        JOptionPane.showMessageDialog(
                                this,
                                "Login successful.\nRole: " + role,
                                "Login",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        setStatus("Logged in as " + username + " - Role: " + role);
                        return true;

                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "Invalid username or password.",
                                "Login Failed",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return false;
                    }
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Login Error: " + ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
            return false;
        }
    }

    private boolean signupUser(String username, String password) {
        if (!ensureConnection()) return false;

        try {
            String sql = "INSERT INTO `users` (`username`, `password`, `role`) VALUES (?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                pstmt.setString(3, "STAFF");

                pstmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Signup successful.",
                    "Signup",
                    JOptionPane.INFORMATION_MESSAGE
            );

            setStatus("New staff account created: " + username);
            return true;

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Signup Error: " + ex.getMessage(),
                    "Signup Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
            return false;
        }
    }

    private void showLoginScreen() {
        showAuthDialog(true);
    }

    private void showSignupScreen() {
        showAuthDialog(false);
    }

    private void showAuthDialog(boolean loginMode) {
        JDialog dialog = new JDialog(this, loginMode ? "Login" : "Sign Up", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(450, 370);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        GradientPanel bg = new GradientPanel(NAVY, PURPLE, true);
        bg.setLayout(new GridBagLayout());
        bg.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 225, 240), 1, true),
                new EmptyBorder(22, 28, 22, 28)
        ));

        JLabel title = new JLabel(loginMode ? "LOGIN" : "SIGN UP", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(67, 56, 202));

        JLabel subtitle = new JLabel(
                loginMode ? "Welcome back to the dashboard" : "Create a new staff account",
                JLabel.CENTER
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(90, 100, 130));

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(new Color(30, 45, 80));

        JTextField userField = new JTextField(20);
        styleAuthField(userField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passLabel.setForeground(new Color(30, 45, 80));

        JPasswordField passField = new JPasswordField(20);
        styleAuthField(passField);

        JButton actionBtn = new JButton(loginMode ? "LOGIN" : "SIGN UP");
        actionBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        actionBtn.setForeground(Color.WHITE);
        actionBtn.setBackground(loginMode ? BLUE : new Color(124, 58, 237));
        actionBtn.setFocusPainted(false);
        actionBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        actionBtn.setPreferredSize(new Dimension(260, 42));

        actionBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Username and password are required.",
                        "Validation",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            boolean success;

            if (loginMode) {
                success = loginUser(username, password);
            } else {
                success = signupUser(username, password);
            }

            if (success) {
                dialog.dispose();
            }
        });

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 2;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 6, 0);
        card.add(title, gc);

        gc.gridy++;
        gc.insets = new Insets(0, 0, 22, 0);
        card.add(subtitle, gc);

        gc.gridy++;
        gc.gridwidth = 2;
        gc.insets = new Insets(0, 0, 6, 0);
        card.add(userLabel, gc);

        gc.gridy++;
        gc.insets = new Insets(0, 0, 14, 0);
        card.add(userField, gc);

        gc.gridy++;
        gc.insets = new Insets(0, 0, 6, 0);
        card.add(passLabel, gc);

        gc.gridy++;
        gc.insets = new Insets(0, 0, 22, 0);
        card.add(passField, gc);

        gc.gridy++;
        gc.insets = new Insets(0, 0, 0, 0);
        card.add(actionBtn, gc);

        bg.add(card);
        dialog.setContentPane(bg);
        dialog.getRootPane().setDefaultButton(actionBtn);

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                userField.requestFocusInWindow();
            }
        });

        dialog.setVisible(true);
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private void styleInputField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(new Color(30, 45, 80));
        field.setCaretColor(new Color(30, 45, 80));
        field.setEditable(true);
        field.setFocusable(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 210, 235), 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
    }

    private void styleAuthField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(new Color(30, 45, 80));
        field.setCaretColor(new Color(30, 45, 80));
        field.setBackground(Color.WHITE);
        field.setEditable(true);
        field.setFocusable(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(190, 200, 225), 1, true),
                new EmptyBorder(9, 11, 9, 11)
        ));
    }

    private String prettyName(String tableName) {
        if ("passanger".equalsIgnoreCase(tableName)) {
            return "Passenger";
        }

        return tableName.substring(0, 1).toUpperCase() + tableName.substring(1);
    }

    private String codeFor(String tableName) {
        switch (tableName.toLowerCase()) {
            case "bus":
                return "[BUS]";
            case "conductor":
                return "[CON]";
            case "driver":
                return "[DRV]";
            case "passanger":
                return "[PAS]";
            case "ticket":
                return "[TKT]";
            default:
                return "[TAB]";
        }
    }

    // =========================================================
    // CUSTOM UI COMPONENTS
    // =========================================================

    static class GradientPanel extends JPanel {
        private final Color start;
        private final Color end;
        private final boolean vertical;

        public GradientPanel(Color start, Color end, boolean vertical) {
            this.start = start;
            this.end = end;
            this.vertical = vertical;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            GradientPaint gp;

            if (vertical) {
                gp = new GradientPaint(0, 0, start, 0, getHeight(), end);
            } else {
                gp = new GradientPaint(0, 0, start, getWidth(), 0, end);
            }

            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    static class GradientRoundedPanel extends JPanel {
        private final Color start;
        private final Color end;
        private final int radius;

        public GradientRoundedPanel(Color start, Color end, int radius) {
            this.start = start;
            this.end = end;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(0, 0, 0, 35));
            g2.fillRoundRect(6, 8, getWidth() - 12, getHeight() - 12, radius, radius);

            GradientPaint gp = new GradientPaint(0, 0, start, getWidth(), getHeight(), end);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, radius, radius);

            g2.setColor(new Color(255, 255, 255, 70));
            g2.drawRoundRect(1, 1, getWidth() - 10, getHeight() - 10, radius, radius);

            g2.dispose();
        }
    }

    static class RoundedPanel extends JPanel {
        private final Color bgColor;
        private final int radius;
        private final boolean shadow;

        public RoundedPanel(Color bgColor, int radius, boolean shadow) {
            this.bgColor = bgColor;
            this.radius = radius;
            this.shadow = shadow;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int offset = shadow ? 8 : 0;

            if (shadow) {
                g2.setColor(new Color(0, 0, 0, 25));
                g2.fillRoundRect(6, 7, getWidth() - 12, getHeight() - 12, radius, radius);
            }

            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - offset, getHeight() - offset, radius, radius);

            g2.dispose();
        }
    }

    static class GlowButton extends JButton {
        private final Color start;
        private final Color end;
        private boolean hover = false;

        public GlowButton(String text, Color start, Color end) {
            super(text);
            this.start = start;
            this.end = end;

            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 15, 8, 15));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(0, 0, start, getWidth(), getHeight(), end);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);

            if (hover) {
                g2.setColor(new Color(255, 255, 255, 55));
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 22, 22);
            } else {
                g2.setColor(new Color(255, 255, 255, 75));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 22, 22);
            }

            g2.dispose();

            super.paintComponent(g);
        }
    }

    static class SideNavButton extends JButton {
        private boolean active = false;
        private boolean hover = false;

        public SideNavButton(String text) {
            super(text);

            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(new Color(220, 230, 255));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(220, 230, 255));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                GradientPaint gp = new GradientPaint(
                        0,
                        0,
                        new Color(59, 130, 246),
                        getWidth(),
                        getHeight(),
                        new Color(168, 85, 247)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);

            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            }

            g2.dispose();

            super.paintComponent(g);
        }
    }

    static class PillLabel extends JLabel {
        private final Color fill;

        public PillLabel(String text, Color fill, Color fg) {
            super(text);
            this.fill = fill;

            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(fg);
            setBorder(new EmptyBorder(7, 14, 7, 14));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // =========================================================
    // MAIN
    // =========================================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BusManagementAdvancedGUI().setVisible(true));
    }
}