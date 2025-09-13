

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;


import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import model.OrderDTO;
import model.OrderItemDTO;
import service.OrderService;
import java.math.BigDecimal;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.rmi.NotBoundException;
import java.awt.print.PrinterJob;
import java.awt.print.Printable;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;

/**
 * Session Management Class
 */
class SessionManager {
    private static boolean isLoggedIn = false;
    private static String currentUser = null;
    private static String userRole = null;
    
    public static void login(String username, String role) {
        isLoggedIn = true;
        currentUser = username;
        userRole = role;
        System.out.println("Session created for user: " + username + " with role: " + role);
    }
    
    public static void logout() {
        System.out.println("Logging out user: " + currentUser);
        isLoggedIn = false;
        currentUser = null;
        userRole = null;
    }
    
    public static boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    public static String getCurrentUser() {
        return currentUser;
    }
    
    public static String getUserRole() {
        return userRole;
    }
    
    // Method to check if user has admin privileges
    public static boolean isAdmin() {
        return "ADMIN".equals(userRole);
    }
    
    // Method to get session info for debugging
    public static String getSessionInfo() {
        return String.format("User: %s, Role: %s, LoggedIn: %s", 
                           currentUser, userRole, isLoggedIn);
    }
}

/**
 *
 * @author JONATHAN
 */
public class OrderDashboard extends javax.swing.JFrame {

    // Modern color palette (matching the client dashboard)
    private final Color PRIMARY_GOLD = new Color(212, 175, 55);
    private final Color DEEP_BROWN = new Color(62, 39, 35);
    private final Color WARM_CREAM = new Color(245, 235, 220);
    private final Color SOFT_WHITE = new Color(252, 249, 246);
    private final Color ACCENT_ORANGE = new Color(227, 114, 34);
    private final Color LIGHT_GRAY = new Color(240, 240, 240);
    private final Color SUCCESS_GREEN = new Color(76, 175, 80);
    private final Color WARNING_YELLOW = new Color(255, 193, 7);
    private final Color ERROR_RED = new Color(244, 67, 54);
    private final Color INFO_BLUE = new Color(33, 150, 243);
    private final Color CARD_SHADOW = new Color(0, 0, 0, 15);
    private final Color PURPLE_ACCENT = new Color(156, 39, 176);
    
    // Typography
    private Font titleFont;
    private Font headerFont;
    private Font bodyFont;
    private Font priceFont;
    private Font buttonFont;
    private Font smallFont;
    
    // UI Components
    private JPanel mainPanel;
    private JPanel headerPanel;
    private JPanel statsPanel;
    private JPanel contentPanel;
    private JPanel actionPanel;
    
    // Header components
    private JLabel titleLabel;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private JButton refreshButton;
    private JButton newOrderButton;
    
    // Statistics components
    private JLabel totalOrdersLabel;
    private JLabel pendingOrdersLabel;
    private JLabel completedOrdersLabel;
    private JLabel totalRevenueLabel;
    
    // Table components
    private JTable ordersTable;
    private OrderTableModel tableModel;
    private JScrollPane tableScrollPane;
    
    // Action components
    private JButton viewDetailsButton;
    private JButton updateStatusButton;
    private JButton printReceiptButton;
    private JButton deleteOrderButton;
    private JButton productPanelButton;
    private JButton logoutButton;
    
    // Data
    private List<OrderDTO> allOrders;
    private List<OrderDTO> filteredOrders;
    private OrderService orderService;
    
    /**
     * Custom table model for orders
     */
    private class OrderTableModel extends AbstractTableModel {
        private final String[] columns = {
            "Order #", "Customer", "Date/Time", "Items", "Total", "Status", "Payment"
        };
        
        @Override
        public int getRowCount() {
            return filteredOrders != null ? filteredOrders.size() : 0;
        }
        
        @Override
        public int getColumnCount() {
            return columns.length;
        }
        
        @Override
        public String getColumnName(int column) {
            return columns[column];
        }
        
        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            if (filteredOrders == null || rowIndex >= filteredOrders.size()) {
                return "";
            }
            
            OrderDTO order = filteredOrders.get(rowIndex);
            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm");
            
            try {
                switch (columnIndex) {
                    case 0: return order.getOrderNumber() != null ? order.getOrderNumber() : "#" + order.getId();
                    case 1: return order.getCustomerName() != null ? order.getCustomerName() : "N/A";
                    case 2: return order.getOrderDate() != null ? dateFormat.format(order.getOrderDate()) : "N/A";
                    case 3: 
                        try {
                            return order.getOrderItems() != null ? order.getOrderItems().size() + " items" : "0 items";
                        } catch (Exception e) {
                            return "? items"; // Handle lazy loading issues
                        }
                    case 4: return order.getTotalAmount() != null ? 
                        String.format("Rwf %.2f", order.getTotalAmount().doubleValue()) : "Rwf 0.00";
                    case 5: return order.getStatus() != null ? order.getStatus() : "UNKNOWN";
                    case 6: return order.getPaymentStatus() != null ? order.getPaymentStatus() : "UNKNOWN";
                    default: return "";
                }
            } catch (Exception e) {
                System.err.println("Error getting table value for row " + rowIndex + ", col " + columnIndex + ": " + e.getMessage());
                return "Error";
            }
        }
        
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return String.class;
        }
    }
    
    /**
     * Custom table cell renderer for status columns
     */
    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            setFont(bodyFont);
            setHorizontalAlignment(SwingConstants.CENTER);
            
            if (value != null) {
                String status = value.toString().toUpperCase();
                
                // Status column styling
                if (column == 5) { // Order Status
                    switch (status) {
                        case "PENDING":
                            setBackground(isSelected ? WARNING_YELLOW.darker() : WARNING_YELLOW);
                            setForeground(Color.DARK_GRAY);
                            setText("🕒 " + status);
                            break;
                        case "CONFIRMED":
                            setBackground(isSelected ? INFO_BLUE.darker() : INFO_BLUE);
                            setForeground(Color.WHITE);
                            setText("✓ " + status);
                            break;
                        case "PREPARING":
                            setBackground(isSelected ? ACCENT_ORANGE.darker() : ACCENT_ORANGE);
                            setForeground(Color.WHITE);
                            setText("👨‍🍳 " + status);
                            break;
                        case "READY":
                            setBackground(isSelected ? PRIMARY_GOLD.darker() : PRIMARY_GOLD);
                            setForeground(DEEP_BROWN);
                            setText("📋 " + status);
                            break;
                        case "COMPLETED":
                            setBackground(isSelected ? SUCCESS_GREEN.darker() : SUCCESS_GREEN);
                            setForeground(Color.WHITE);
                            setText("✅ " + status);
                            break;
                        case "CANCELLED":
                            setBackground(isSelected ? ERROR_RED.darker() : ERROR_RED);
                            setForeground(Color.WHITE);
                            setText("❌ " + status);
                            break;
                        default:
                            setBackground(isSelected ? LIGHT_GRAY.darker() : LIGHT_GRAY);
                            setForeground(Color.DARK_GRAY);
                            setText("❓ " + status);
                    }
                }
                // Payment status column styling
                else if (column == 6) { // Payment Status
                    switch (status) {
                        case "PENDING":
                            setBackground(isSelected ? WARNING_YELLOW.darker() : WARNING_YELLOW);
                            setForeground(Color.DARK_GRAY);
                            setText("💳 " + status);
                            break;
                        case "PAID":
                            setBackground(isSelected ? SUCCESS_GREEN.darker() : SUCCESS_GREEN);
                            setForeground(Color.WHITE);
                            setText("💰 " + status);
                            break;
                        case "FAILED":
                            setBackground(isSelected ? ERROR_RED.darker() : ERROR_RED);
                            setForeground(Color.WHITE);
                            setText("❌ " + status);
                            break;
                        default:
                            setBackground(isSelected ? LIGHT_GRAY.darker() : LIGHT_GRAY);
                            setForeground(Color.DARK_GRAY);
                            setText("❓ " + status);
                    }
                }
                else {
                    setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                    setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                }
            }
            
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            return this;
        }
    }
    
    /**
     * Constructor
     */
    public OrderDashboard() {
        // Initialize components first
        initializeData();
        initializeFonts();
        setupFrame();
        createUI();
        connectToServer();
        loadOrders();
        
        // Check session after initialization (non-blocking)
        checkSession();
        setVisible(true);
    }
    
    /**
     * Check user session - non-blocking approach
     */
    private void checkSession() {
        // If no session exists, create a default one for demo purposes
        // In production, this should integrate with your actual login system
        if (!SessionManager.isLoggedIn()) {
            // For demo purposes, auto-login as admin
            // Remove this in production and integrate with your login system
            SessionManager.login("Admin User", "ADMIN");
            
            // Optional: Show a warning that session was created automatically
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                    "Session Notice\n\n" +
                    " session created automatically.\n" +
                    "Welcome",
                    "Session Information",
                    JOptionPane.INFORMATION_MESSAGE);
            });
        }
    }
    
    /**
     * Initialize data structures
     */
    private void initializeData() {
        allOrders = new ArrayList<>();
        filteredOrders = new ArrayList<>();
        tableModel = new OrderTableModel();
    }
    
    /**
     * Initialize fonts
     */
    private void initializeFonts() {
        try {
            titleFont = new Font("Segoe UI", Font.BOLD, 28);
            headerFont = new Font("Segoe UI", Font.BOLD, 18);
            bodyFont = new Font("Segoe UI", Font.PLAIN, 14);
            priceFont = new Font("Segoe UI", Font.BOLD, 16);
            buttonFont = new Font("Segoe UI", Font.BOLD, 13);
            smallFont = new Font("Segoe UI", Font.PLAIN, 12);
        } catch (Exception e) {
            // Fallback fonts
            titleFont = new Font("SansSerif", Font.BOLD, 28);
            headerFont = new Font("SansSerif", Font.BOLD, 18);
            bodyFont = new Font("SansSerif", Font.PLAIN, 14);
            priceFont = new Font("SansSerif", Font.BOLD, 16);
            buttonFont = new Font("SansSerif", Font.BOLD, 13);
            smallFont = new Font("SansSerif", Font.PLAIN, 12);
        }
    }
    
    /**
     * Setup main frame
     */
    private void setupFrame() {
        setTitle("☕ Coffee Management System - Order Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1600, 1000);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1400, 800));
        
        // Set custom icon
        try {
            setIconImage(createOrderIcon());
        } catch (Exception e) {
            // Ignore if icon creation fails
        }
    }
    
    /**
     * Create order management icon
     */
    private BufferedImage createOrderIcon() {
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Clipboard background
        g2d.setColor(LIGHT_GRAY);
        g2d.fillRoundRect(6, 4, 20, 24, 4, 4);
        
        // Clipboard clip
        g2d.setColor(DEEP_BROWN);
        g2d.fillRoundRect(12, 2, 8, 6, 2, 2);
        
        // Lines
        g2d.setColor(PRIMARY_GOLD);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(10, 12, 22, 12);
        g2d.drawLine(10, 16, 22, 16);
        g2d.drawLine(10, 20, 18, 20);
        
        g2d.dispose();
        return icon;
    }
    
    /**
     * Create the main UI
     */
    private void createUI() {
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(SOFT_WHITE);
        
        // Create header
        headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Create statistics panel
        statsPanel = createStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.NORTH);
        
        // Create main content
        contentPanel = createContentPanel();
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Create action panel
        actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Create header panel
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DEEP_BROWN);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        
        // Left side - Title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(DEEP_BROWN);
        
        JLabel iconLabel = new JLabel("📋");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        leftPanel.add(iconLabel);
        
        titleLabel = new JLabel("Order Management Dashboard");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(PRIMARY_GOLD);
        leftPanel.add(titleLabel);
        
        // Show current user info
        if (SessionManager.getCurrentUser() != null) {
            JLabel userLabel = new JLabel("  |  Welcome, " + SessionManager.getCurrentUser());
            userLabel.setFont(bodyFont);
            userLabel.setForeground(WARM_CREAM);
            leftPanel.add(userLabel);
        }
        
        // Center - Search and filters
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setBackground(DEEP_BROWN);
        
        // Search field
        JLabel searchLabel = new JLabel("Search: ");
        searchLabel.setForeground(WARM_CREAM);
        searchLabel.setFont(bodyFont);
        centerPanel.add(searchLabel);
        
        searchField = new JTextField(20);
        searchField.setFont(bodyFont);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_GOLD, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterOrders();
            }
        });
        centerPanel.add(searchField);
        
        // Status filter
        JLabel filterLabel = new JLabel("  Status: ");
        filterLabel.setForeground(WARM_CREAM);
        filterLabel.setFont(bodyFont);
        centerPanel.add(filterLabel);
        
        statusFilter = new JComboBox<>(new String[]{
            "All Status", "PENDING", "CONFIRMED", "PREPARING", "READY", "COMPLETED", "CANCELLED"
        });
        statusFilter.setFont(bodyFont);
        statusFilter.addActionListener(e -> filterOrders());
        centerPanel.add(statusFilter);
        
        // Right side - Actions
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(DEEP_BROWN);
        
        refreshButton = new JButton("🔄 Refresh");
        styleButton(refreshButton, INFO_BLUE, Color.WHITE);
        refreshButton.addActionListener(e -> loadOrders());
        
        newOrderButton = new JButton("➕ New Order");
        styleButton(newOrderButton, SUCCESS_GREEN, Color.WHITE);
        newOrderButton.addActionListener(e -> openClientDashboard());
        
        rightPanel.add(refreshButton);
        rightPanel.add(Box.createHorizontalStrut(10));
        rightPanel.add(newOrderButton);
        
        header.add(leftPanel, BorderLayout.WEST);
        header.add(centerPanel, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Create statistics panel
     */
    private JPanel createStatsPanel() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 20, 0));
        stats.setBackground(SOFT_WHITE);
        stats.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        
        // Total Orders
        StatsCardResult totalOrdersResult = createStatsCardWithLabel("📊", "Total Orders", "0", INFO_BLUE);
        totalOrdersLabel = totalOrdersResult.valueLabel;
        stats.add(totalOrdersResult.card);
        
        // Pending Orders
        StatsCardResult pendingOrdersResult = createStatsCardWithLabel("🕒", "Pending Orders", "0", WARNING_YELLOW);
        pendingOrdersLabel = pendingOrdersResult.valueLabel;
        stats.add(pendingOrdersResult.card);
        
        // Completed Orders
        StatsCardResult completedOrdersResult = createStatsCardWithLabel("✅", "Completed Orders", "0", SUCCESS_GREEN);
        completedOrdersLabel = completedOrdersResult.valueLabel;
        stats.add(completedOrdersResult.card);
        
        // Total Revenue
        StatsCardResult revenueResult = createStatsCardWithLabel("💰", "Total Revenue", "Rwf 0.00", PRIMARY_GOLD);
        totalRevenueLabel = revenueResult.valueLabel;
        stats.add(revenueResult.card);
        
        return stats;
    }
    
    /**
     * Helper class to return both card panel and value label
     */
    private static class StatsCardResult {
        JPanel card;
        JLabel valueLabel;
        
        StatsCardResult(JPanel card, JLabel valueLabel) {
            this.card = card;
            this.valueLabel = valueLabel;
        }
    }
    
    /**
     * Create a statistics card and return both the panel and the value label
     */
    private StatsCardResult createStatsCardWithLabel(String icon, String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 2, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(250, 100));
        
        // Icon
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(iconLabel, BorderLayout.WEST);
        
        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(smallFont);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(headerFont);
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(valueLabel);
        
        card.add(contentPanel, BorderLayout.CENTER);
        
        return new StatsCardResult(card, valueLabel);
    }
    
    /**
     * Create content panel with orders table
     */
    private JPanel createContentPanel() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(SOFT_WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(0, 25, 20, 25));
        
        // Table
        ordersTable = new JTable(tableModel);
        ordersTable.setFont(bodyFont);
        ordersTable.setRowHeight(40);
        ordersTable.setGridColor(LIGHT_GRAY);
        ordersTable.setSelectionBackground(PRIMARY_GOLD.brighter());
        ordersTable.setSelectionForeground(DEEP_BROWN);
        ordersTable.setBackground(Color.WHITE);
        
        // Set column widths and renderers
        setupTableColumns();
        
        // Add selection listener
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateActionButtons();
            }
        });
        
        // Double-click to view details
        ordersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewOrderDetails();
                }
            }
        });
        
        tableScrollPane = new JScrollPane(ordersTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(LIGHT_GRAY, 1, true));
        tableScrollPane.getViewport().setBackground(Color.WHITE);
        
        content.add(tableScrollPane, BorderLayout.CENTER);
        
        return content;
    }
    
    /**
     * Setup table columns
     */
    private void setupTableColumns() {
        TableColumnModel columnModel = ordersTable.getColumnModel();
        
        // Set column widths
        columnModel.getColumn(0).setPreferredWidth(120); // Order #
        columnModel.getColumn(1).setPreferredWidth(200); // Customer
        columnModel.getColumn(2).setPreferredWidth(150); // Date/Time
        columnModel.getColumn(3).setPreferredWidth(100); // Items
        columnModel.getColumn(4).setPreferredWidth(120); // Total
        columnModel.getColumn(5).setPreferredWidth(130); // Status
        columnModel.getColumn(6).setPreferredWidth(130); // Payment
        
        // Set custom renderers
        StatusCellRenderer statusRenderer = new StatusCellRenderer();
        columnModel.getColumn(5).setCellRenderer(statusRenderer); // Status
        columnModel.getColumn(6).setCellRenderer(statusRenderer); // Payment Status
        
        // Center align some columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        columnModel.getColumn(0).setCellRenderer(centerRenderer); // Order #
        columnModel.getColumn(3).setCellRenderer(centerRenderer); // Items
        columnModel.getColumn(4).setCellRenderer(centerRenderer); // Total
        
        // Header styling
        JTableHeader header = ordersTable.getTableHeader();
        header.setFont(headerFont);
        header.setBackground(DEEP_BROWN);
        header.setForeground(PRIMARY_GOLD);
        header.setPreferredSize(new Dimension(0, 45));
    }
    
    /**
     * Create action panel with all buttons
     */
    private JPanel createActionPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        actions.setBackground(WARM_CREAM);
        actions.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 0, 10, 0)
        ));
        
        // Order management buttons
        viewDetailsButton = new JButton("View Details");
        styleButton(viewDetailsButton, Color.WHITE, INFO_BLUE);
        viewDetailsButton.addActionListener(e -> viewOrderDetails());
        
        updateStatusButton = new JButton("Update Status");
        styleButton(updateStatusButton, Color.WHITE,ACCENT_ORANGE);
        updateStatusButton.addActionListener(e -> updateOrderStatus());
        
        printReceiptButton = new JButton("Print Receipt");
        styleButton(printReceiptButton, PRIMARY_GOLD, DEEP_BROWN);
        printReceiptButton.addActionListener(e -> printReceipt());
        
        deleteOrderButton = new JButton("Cancel Order");
        styleButton(deleteOrderButton, Color.WHITE, ERROR_RED);
        deleteOrderButton.addActionListener(e -> deleteOrder());
        
        // Navigation buttons
        productPanelButton = new JButton("Product Panel");
        styleButton(productPanelButton, Color.WHITE, Color.DARK_GRAY);
        productPanelButton.addActionListener(e -> openProductPanel());
        
        logoutButton = new JButton("Logout");
        styleButton(logoutButton, Color.WHITE, Color.DARK_GRAY);
        logoutButton.addActionListener(e -> logout());
        
        // Add all buttons to the panel
        actions.add(viewDetailsButton);
        actions.add(updateStatusButton);
        actions.add(printReceiptButton);
        actions.add(deleteOrderButton);
        
        // Add separator
        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        separator.setPreferredSize(new Dimension(2, 40));
        separator.setForeground(LIGHT_GRAY);
        actions.add(separator);
        
        actions.add(productPanelButton);
        actions.add(logoutButton);
        
        // Initially disable order-specific buttons
        updateActionButtons();
        
        return actions;
    }
    
    /**
     * Open Product Panel (Admin Dashboard)
     */
    private void openProductPanel() {
        try {
            // Try to open your existing CafeAdminDashboard
            SwingUtilities.invokeLater(() -> {
                try {
                    new CafeAdminDashboard().setVisible(true);
                    dispose(); // Close current window
                } catch (Exception e) {
                    // If there's an error, show a helpful message
                    showError("Product Panel Error:\n" + e.getMessage() + 
                             "\n\nPlease ensure your CafeAdminDashboard class is available and properly configured.");
                    System.err.println("Failed to open CafeAdminDashboard: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            showError("Failed to open Product Panel: " + e.getMessage());
        }
    }
    
    /**
     * Logout and redirect to landing page
     */
    private void logout() {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?\n\n",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                // Clear session
                SessionManager.logout();
                
                // Show logout message
                showSuccess("Successfully logged out!\nRedirecting to Login Page...");
                
                // Open your existing landing page
                SwingUtilities.invokeLater(() -> {
                    try {
                        new LandingPage().setVisible(true);
                        dispose(); // Close current window
                    } catch (Exception e) {
                        System.err.println("Error opening LandingPage: " + e.getMessage());
                        e.printStackTrace();
                        // If LandingPage has issues, just exit gracefully
                        showError("Error opening Login Page: " + e.getMessage());
                        System.exit(0);
                    }
                });
                
            } catch (Exception e) {
                showError("Error during logout: " + e.getMessage());
            }
        }
    }
    
    /**
     * Style button with modern appearance
     */
    private void styleButton(JButton button, Color bgColor, Color textColor) {
        button.setFont(buttonFont);
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 1, true),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor);
                }
            }
        });
    }
    
    /**
     * Connect to server with better error handling
     */
    private void connectToServer() {
        try {
            System.out.println("Attempting to connect to OrderService on localhost:6000...");
            Registry registry = LocateRegistry.getRegistry("127.0.0.1", 6000);
            orderService = (OrderService) registry.lookup("order");
            System.out.println("Successfully connected to OrderService!");
        } catch (java.rmi.ConnectException e) {
            System.err.println("RMI Connection failed: Server not running on localhost:6000");
            orderService = null;
        } catch (java.rmi.NotBoundException e) {
            System.err.println("OrderService not bound: 'order' service not found in registry");
            orderService = null;
        } catch (java.rmi.RemoteException e) {
            System.err.println("RMI Remote exception: " + e.getMessage());
            orderService = null;
        } catch (Exception e) {
            System.err.println("Unexpected error connecting to server: " + e.getMessage());
            orderService = null;
        }
    }
    
    /**
     * Load orders from server
     */
    private void loadOrders() {
        SwingUtilities.invokeLater(() -> {
            try {
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                
                if (orderService != null) {
                    try {
                        allOrders = orderService.getAllOrders();
                        
                        // Safely handle potential lazy initialization issues
                        if (allOrders != null) {
                            for (OrderDTO order : allOrders) {
                                // Safely access order items to trigger lazy loading on server side
                                try {
                                    if (order.getOrderItems() != null) {
                                        // Force initialization of lazy collections
                                        order.getOrderItems().size();
                                    }
                                } catch (Exception lazyEx) {
                                    // If lazy loading fails, create empty list
                                    System.out.println("Warning: Could not load order items for order " + 
                                        order.getId() + ": " + lazyEx.getMessage());
                                    // Set empty list to avoid future errors
                                    order.setOrderItems(new java.util.ArrayList<>());
                                }
                            }
                        }
                    } catch (Exception rmiEx) {
                        throw rmiEx; // Re-throw to be handled by outer catch
                    }
                } else {
                    // Create demo orders if server is not available
                    createDemoOrders();
                }
                
                filteredOrders.clear();
                if (allOrders != null) {
                    filteredOrders.addAll(allOrders);
                }
                
                updateTable();
                updateStatistics();
                
                // Show success message for successful server connection
                if (orderService != null && allOrders != null) {
                    System.out.println("Successfully loaded " + allOrders.size() + " orders from server.");
                }
                
            } catch (Exception e) {
                System.err.println("Server connection error: " + e.getMessage());
                e.printStackTrace();
                
                // Show user-friendly error and switch to demo mode
                showServerConnectionError(e.getMessage());
                createDemoOrders();
                filteredOrders.clear();
                filteredOrders.addAll(allOrders);
                updateTable();
                updateStatistics();
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }
        });
    }
    
    /**
     * Show server connection error dialog
     */
    private void showServerConnectionError(String errorMessage) {
        String message = "⚠️ Server Connection Failed!\n\n" +
                        "Could not connect to the Order Service server.\n" +
                        "This could be due to:\n" +
                        "• Server not running on localhost:6000\n" +
                        "• Network connectivity issues\n" +
                        "• Database/Hibernate configuration problems\n\n" +
                        "The dashboard will now run in Demo Mode with sample data.\n\n" +
                        "Technical details: " + errorMessage;
        
        JOptionPane.showMessageDialog(this, message, "Server Connection Error", JOptionPane.WARNING_MESSAGE);
    }
    
    /**
     * Create demo orders for testing
     */
    private void createDemoOrders() {
        allOrders.clear();
        
        // Demo orders
        for (int i = 1; i <= 10; i++) {
            OrderDTO order = new OrderDTO();
            order.setId((long) i);
            order.setOrderNumber("ORD" + String.format("%06d", i));
            order.setCustomerName("Jean " + i);
            order.setCustomerEmail("Jean" + i + "@example.com");
            order.setCustomerPhone("+250781234" + String.format("%03d", i));
            order.setOrderDate(new java.sql.Timestamp(System.currentTimeMillis() - (i * 3600000L))); // i hours ago
            order.setTotalAmount(new BigDecimal(15.50 + (i * 2.25)));
            
            // Random status
            String[] statuses = {"PENDING", "CONFIRMED", "PREPARING", "READY", "COMPLETED"};
            String[] paymentStatuses = {"PENDING", "PAID"};
            order.setStatus(statuses[i % statuses.length]);
            order.setPaymentStatus(paymentStatuses[i % paymentStatuses.length]);
            
            // Add some order items
            OrderItemDTO item1 = new OrderItemDTO();
            item1.setProductName("Espresso");
            item1.setQuantity(2);
            item1.setUnitPrice(new BigDecimal("3.50"));
            item1.setTotalPrice(new BigDecimal("7.00"));
            
            OrderItemDTO item2 = new OrderItemDTO();
            item2.setProductName("Croissant");
            item2.setQuantity(1);
            item2.setUnitPrice(new BigDecimal("2.75"));
            item2.setTotalPrice(new BigDecimal("2.75"));
            
            order.addOrderItem(item1);
            order.addOrderItem(item2);
            
            allOrders.add(order);
        }
    }
    
    /**
     * Filter orders based on search and status
     */
    private void filterOrders() {
        String searchText = searchField.getText().toLowerCase().trim();
        String selectedStatus = (String) statusFilter.getSelectedItem();
        
        filteredOrders.clear();
        
        for (OrderDTO order : allOrders) {
            boolean matchesSearch = searchText.isEmpty() ||
                (order.getCustomerName() != null && order.getCustomerName().toLowerCase().contains(searchText)) ||
                (order.getOrderNumber() != null && order.getOrderNumber().toLowerCase().contains(searchText)) ||
                (order.getCustomerEmail() != null && order.getCustomerEmail().toLowerCase().contains(searchText));
            
            boolean matchesStatus = "All Status".equals(selectedStatus) ||
                (order.getStatus() != null && order.getStatus().equals(selectedStatus));
            
            if (matchesSearch && matchesStatus) {
                filteredOrders.add(order);
            }
        }
        
        updateTable();
    }
    
    /**
     * Update table display
     */
    private void updateTable() {
        tableModel.fireTableDataChanged();
        updateActionButtons();
    }
    
    /**
     * Update statistics display
     */
    private void updateStatistics() {
        int totalOrders = allOrders.size();
        int pendingOrders = (int) allOrders.stream()
            .filter(o -> "PENDING".equals(o.getStatus()))
            .count();
        int completedOrders = (int) allOrders.stream()
            .filter(o -> "COMPLETED".equals(o.getStatus()))
            .count();
        
        BigDecimal totalRevenue = allOrders.stream()
            .filter(o -> "COMPLETED".equals(o.getStatus()))
            .map(OrderDTO::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        totalOrdersLabel.setText(String.valueOf(totalOrders));
        pendingOrdersLabel.setText(String.valueOf(pendingOrders));
        completedOrdersLabel.setText(String.valueOf(completedOrders));
        totalRevenueLabel.setText(String.format("Rwf %.2f", totalRevenue.doubleValue()));
    }
    
    /**
     * Update action buttons based on selection
     */
    private void updateActionButtons() {
        boolean hasSelection = ordersTable.getSelectedRow() >= 0;
        
        // Order-specific buttons
        viewDetailsButton.setEnabled(hasSelection);
        updateStatusButton.setEnabled(hasSelection);
        printReceiptButton.setEnabled(hasSelection);
        deleteOrderButton.setEnabled(hasSelection);
        
        // Navigation buttons are always enabled
        productPanelButton.setEnabled(true);
        logoutButton.setEnabled(true);
    }
    
    /**
     * Get selected order
     */
    private OrderDTO getSelectedOrder() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < filteredOrders.size()) {
            return filteredOrders.get(selectedRow);
        }
        return null;
    }
    
    /**
     * View order details
     */
    private void viewOrderDetails() {
        OrderDTO selectedOrder = getSelectedOrder();
        if (selectedOrder == null) {
            showError("Please select an order to view details.");
            return;
        }
        
        OrderDetailsDialog dialog = new OrderDetailsDialog(this, selectedOrder);
        dialog.setVisible(true);
    }
    
    /**
     * Update order status
     */
    private void updateOrderStatus() {
        OrderDTO selectedOrder = getSelectedOrder();
        if (selectedOrder == null) {
            showError("Please select an order to update status.");
            return;
        }
        
        StatusUpdateDialog dialog = new StatusUpdateDialog(this, selectedOrder);
        dialog.setVisible(true);
        
        if (dialog.isUpdated()) {
            // Refresh the table
            loadOrders();
        }
    }
    
    /**
     * Print receipt
     */
    private void printReceipt() {
        OrderDTO selectedOrder = getSelectedOrder();
        if (selectedOrder == null) {
            showError("Please select an order to print receipt.");
            return;
        }
        
        ReceiptDialog dialog = new ReceiptDialog(this, selectedOrder);
        dialog.setVisible(true);
    }
    
    /**
     * Cancel order (using available cancelOrder method)
     */
    private void deleteOrder() {
        OrderDTO selectedOrder = getSelectedOrder();
        if (selectedOrder == null) {
            showError("Please select an order to cancel.");
            return;
        }
        
        // Don't allow cancellation of already completed orders
        if ("COMPLETED".equals(selectedOrder.getStatus())) {
            showError("Cannot cancel a completed order.");
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel this order?\n\n" +
            "Order: " + selectedOrder.getOrderNumber() + "\n" +
            "Customer: " + selectedOrder.getCustomerName() + "\n" +
            "Total: Rwf " + String.format("%.2f", selectedOrder.getTotalAmount().doubleValue()) + "\n\n" +
            "This will mark the order as CANCELLED.",
            "Confirm Cancel Order",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                if (orderService != null) {
                    boolean success = orderService.cancelOrder(selectedOrder.getId());
                    if (success) {
                        showSuccess("Order cancelled successfully!");
                        loadOrders();
                    } else {
                        showError("Failed to cancel order. Please try again.");
                    }
                } else {
                    // Demo mode - just update status
                    selectedOrder.setStatus("CANCELLED");
                    showSuccess("Order cancelled successfully! (Demo mode)");
                    updateTable();
                    updateStatistics();
                }
            } catch (Exception e) {
                showError("Failed to cancel order: " + e.getMessage());
            }
        }
    }
    
    /**
     * Open client dashboard for new orders
     */
    private void openClientDashboard() {
        try {
            new CafeClientDashboard();
        } catch (Exception e) {
            showError("Failed to open client dashboard: " + e.getMessage());
        }
    }
    
    /**
     * Order Details Dialog
     */
    private class OrderDetailsDialog extends JDialog {
        private OrderDTO order;
        
        public OrderDetailsDialog(JFrame parent, OrderDTO order) {
            super(parent, "Order Details", true);
            this.order = order;
            initializeDialog();
        }
        
        private void initializeDialog() {
            setLayout(new BorderLayout());
            setSize(600, 500);
            setLocationRelativeTo(getOwner());
            
            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(DEEP_BROWN);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JLabel titleLabel = new JLabel("📋 Order Details");
            titleLabel.setFont(headerFont);
            titleLabel.setForeground(PRIMARY_GOLD);
            headerPanel.add(titleLabel, BorderLayout.WEST);
            
            JLabel orderNumberLabel = new JLabel(order.getOrderNumber());
            orderNumberLabel.setFont(headerFont);
            orderNumberLabel.setForeground(WARM_CREAM);
            headerPanel.add(orderNumberLabel, BorderLayout.EAST);
            
            // Content
            JPanel contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.setBackground(SOFT_WHITE);
            contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Customer information
            JPanel customerPanel = createInfoSection("👤 Customer Information", new String[][]{
                {"Name:", order.getCustomerName()},
                {"Email:", order.getCustomerEmail()},
                {"Phone:", order.getCustomerPhone()}
            });
            contentPanel.add(customerPanel);
            contentPanel.add(Box.createVerticalStrut(15));
            
            // Order information
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy 'at' HH:mm");
            JPanel orderPanel = createInfoSection("📅 Order Information", new String[][]{
                {"Order Date:", order.getOrderDate() != null ? dateFormat.format(order.getOrderDate()) : "N/A"},
                {"Status:", order.getStatus()},
                {"Payment Status:", order.getPaymentStatus()},
                {"Payment Method:", order.getPaymentMethod() != null ? order.getPaymentMethod() : "CASH"}
            });
            contentPanel.add(orderPanel);
            contentPanel.add(Box.createVerticalStrut(15));
            
            // Order items
            JPanel itemsPanel = createOrderItemsSection();
            contentPanel.add(itemsPanel);
            
            // Total
            JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            totalPanel.setBackground(SOFT_WHITE);
            JLabel totalLabel = new JLabel("Total: Rwf " + String.format("%.2f", order.getTotalAmount().doubleValue()));
            totalLabel.setFont(priceFont);
            totalLabel.setForeground(PRIMARY_GOLD);
            totalPanel.add(totalLabel);
            contentPanel.add(totalPanel);
            
            // Buttons
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(SOFT_WHITE);
            
            JButton closeButton = new JButton("Close");
            styleButton(closeButton, LIGHT_GRAY, DEEP_BROWN);
            closeButton.addActionListener(e -> dispose());
            
            buttonPanel.add(closeButton);
            
            add(headerPanel, BorderLayout.NORTH);
            add(new JScrollPane(contentPanel), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private JPanel createInfoSection(String title, String[][] data) {
            JPanel section = new JPanel();
            section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
            section.setBackground(Color.WHITE);
            section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_GRAY, 1, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(headerFont);
            titleLabel.setForeground(DEEP_BROWN);
            section.add(titleLabel);
            section.add(Box.createVerticalStrut(10));
            
            for (String[] row : data) {
                JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                rowPanel.setBackground(Color.WHITE);
                
                JLabel keyLabel = new JLabel(row[0]);
                keyLabel.setFont(bodyFont);
                keyLabel.setForeground(Color.GRAY);
                keyLabel.setPreferredSize(new Dimension(120, 25));
                
                JLabel valueLabel = new JLabel(row[1] != null ? row[1] : "N/A");
                valueLabel.setFont(bodyFont);
                valueLabel.setForeground(DEEP_BROWN);
                
                rowPanel.add(keyLabel);
                rowPanel.add(valueLabel);
                section.add(rowPanel);
            }
            
            return section;
        }
        
        private JPanel createOrderItemsSection() {
            JPanel section = new JPanel();
            section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
            section.setBackground(Color.WHITE);
            section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_GRAY, 1, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
            
            JLabel titleLabel = new JLabel("🛒 Order Items");
            titleLabel.setFont(headerFont);
            titleLabel.setForeground(DEEP_BROWN);
            section.add(titleLabel);
            section.add(Box.createVerticalStrut(10));
            
            if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                for (OrderItemDTO item : order.getOrderItems()) {
                    JPanel itemPanel = new JPanel(new BorderLayout());
                    itemPanel.setBackground(WARM_CREAM);
                    itemPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_GOLD, 1, true),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                    ));
                    
                    JLabel nameLabel = new JLabel(item.getProductName());
                    nameLabel.setFont(bodyFont);
                    nameLabel.setForeground(DEEP_BROWN);
                    
                    JLabel detailsLabel = new JLabel(String.format("Qty: %d × Rwf %.2f", 
                        item.getQuantity(), item.getUnitPrice().doubleValue()));
                    detailsLabel.setFont(smallFont);
                    detailsLabel.setForeground(Color.GRAY);
                    
                    JLabel totalLabel = new JLabel(String.format("Rwf %.2f", item.getTotalPrice().doubleValue()));
                    totalLabel.setFont(priceFont);
                    totalLabel.setForeground(PRIMARY_GOLD);
                    
                    JPanel leftPanel = new JPanel();
                    leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
                    leftPanel.setBackground(WARM_CREAM);
                    leftPanel.add(nameLabel);
                    leftPanel.add(detailsLabel);
                    
                    itemPanel.add(leftPanel, BorderLayout.WEST);
                    itemPanel.add(totalLabel, BorderLayout.EAST);
                    
                    section.add(itemPanel);
                    section.add(Box.createVerticalStrut(5));
                }
            } else {
                JLabel noItemsLabel = new JLabel("No items found");
                noItemsLabel.setFont(bodyFont);
                noItemsLabel.setForeground(Color.GRAY);
                section.add(noItemsLabel);
            }
            
            return section;
        }
    }
    
    /**
     * Status Update Dialog
     */
    private class StatusUpdateDialog extends JDialog {
        private OrderDTO order;
        private boolean updated = false;
        private JComboBox<String> statusCombo;
        private JComboBox<String> paymentStatusCombo;
        
        public StatusUpdateDialog(JFrame parent, OrderDTO order) {
            super(parent, "Update Order Status", true);
            this.order = order;
            initializeDialog();
        }
        
        private void initializeDialog() {
            setLayout(new BorderLayout());
            setSize(450, 300);
            setLocationRelativeTo(getOwner());
            
            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(DEEP_BROWN);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
            
            JLabel titleLabel = new JLabel("📝 Update Status");
            titleLabel.setFont(headerFont);
            titleLabel.setForeground(PRIMARY_GOLD);
            headerPanel.add(titleLabel, BorderLayout.WEST);
            
            JLabel orderLabel = new JLabel(order.getOrderNumber());
            orderLabel.setFont(bodyFont);
            orderLabel.setForeground(WARM_CREAM);
            headerPanel.add(orderLabel, BorderLayout.EAST);
            
            // Content
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setBackground(SOFT_WHITE);
            contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            // Order Status
            gbc.gridx = 0; gbc.gridy = 0;
            contentPanel.add(new JLabel("Order Status:"), gbc);
            
            gbc.gridx = 1;
            statusCombo = new JComboBox<>(new String[]{
                "PENDING", "CONFIRMED", "PREPARING", "READY", "COMPLETED", "CANCELLED"
            });
            statusCombo.setSelectedItem(order.getStatus());
            statusCombo.setFont(bodyFont);
            contentPanel.add(statusCombo, gbc);
            
            // Payment Status
            gbc.gridx = 0; gbc.gridy = 1;
            contentPanel.add(new JLabel("Payment Status:"), gbc);
            
            gbc.gridx = 1;
            paymentStatusCombo = new JComboBox<>(new String[]{
                "PENDING", "PAID", "FAILED"
            });
            paymentStatusCombo.setSelectedItem(order.getPaymentStatus());
            paymentStatusCombo.setFont(bodyFont);
            contentPanel.add(paymentStatusCombo, gbc);
            
            // Buttons
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(SOFT_WHITE);
            
            JButton updateButton = new JButton("Update");
            styleButton(updateButton, SUCCESS_GREEN, Color.WHITE);
            updateButton.addActionListener(e -> updateStatus());
            
            JButton cancelButton = new JButton("Cancel");
            styleButton(cancelButton, LIGHT_GRAY, DEEP_BROWN);
            cancelButton.addActionListener(e -> dispose());
            
            buttonPanel.add(updateButton);
            buttonPanel.add(cancelButton);
            
            add(headerPanel, BorderLayout.NORTH);
            add(contentPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void updateStatus() {
            try {
                String newStatus = (String) statusCombo.getSelectedItem();
                String newPaymentStatus = (String) paymentStatusCombo.getSelectedItem();
                
                if (orderService != null) {
                    // Update via server using available methods
                    boolean statusUpdated = orderService.updateOrderStatus(order.getId(), newStatus);
                    boolean paymentUpdated = orderService.updatePaymentStatus(order.getId(), newPaymentStatus);
                    
                    if (statusUpdated && paymentUpdated) {
                        // Update local object after successful server update
                        order.setStatus(newStatus);
                        order.setPaymentStatus(newPaymentStatus);
                        updated = true;
                        showSuccess("Order status updated successfully!");
                        dispose();
                    } else {
                        showError("Failed to update order status. Please try again.");
                    }
                } else {
                    // Demo mode - just update locally
                    order.setStatus(newStatus);
                    order.setPaymentStatus(newPaymentStatus);
                    updated = true;
                    showSuccess("Order status updated successfully! (Demo mode)");
                    dispose();
                }
                
            } catch (Exception e) {
                showError("Failed to update order status: " + e.getMessage());
            }
        }
        
        public boolean isUpdated() {
            return updated;
        }
    }
    
    /**
     * Receipt Dialog
     */
    private class ReceiptDialog extends JDialog {
    private OrderDTO order;
    
    public ReceiptDialog(JFrame parent, OrderDTO order) {
        super(parent, "Order Receipt", true);
        this.order = order;
        initializeDialog();
    }
    
    private void initializeDialog() {
        setLayout(new BorderLayout());
        setSize(500, 600);
        setLocationRelativeTo(getOwner());
        
        // Receipt content
        JTextArea receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setText(generateReceiptText());
        receiptArea.setBackground(Color.WHITE);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(LIGHT_GRAY, 1));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(SOFT_WHITE);
        
        JButton printButton = new JButton("🖨️ Print");
        styleButton(printButton, PRIMARY_GOLD, DEEP_BROWN);
        printButton.addActionListener(e -> printReceipt(receiptArea));
        
        JButton closeButton = new JButton("Close");
        styleButton(closeButton, LIGHT_GRAY, DEEP_BROWN);
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(printButton);
        buttonPanel.add(closeButton);
        
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private String generateReceiptText() {
        StringBuilder receipt = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        receipt.append("=====================================\n");
        receipt.append("     COFFEE MANAGEMENT SYSTEM\n");
        receipt.append("         ORDER RECEIPT\n");
        receipt.append("=====================================\n\n");
        
        receipt.append("Order Number: ").append(order.getOrderNumber()).append("\n");
        receipt.append("Date: ").append(order.getOrderDate() != null ? 
            dateFormat.format(order.getOrderDate()) : "N/A").append("\n");
        receipt.append("Customer: ").append(order.getCustomerName()).append("\n");
        if (order.getCustomerPhone() != null) {
            receipt.append("Phone: ").append(order.getCustomerPhone()).append("\n");
        }
        receipt.append("\n");
        
        receipt.append("-------------------------------------\n");
        receipt.append("ITEMS ORDERED:\n");
        receipt.append("-------------------------------------\n");
        
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItemDTO item : order.getOrderItems()) {
                receipt.append(String.format("%-20s %2d x %8.2f = %8.2f\n",
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice().doubleValue(),
                    item.getTotalPrice().doubleValue()));
            }
        }
        
        receipt.append("-------------------------------------\n");
        receipt.append(String.format("TOTAL:                    Rwf %8.2f\n", 
            order.getTotalAmount().doubleValue()));
        receipt.append("=====================================\n\n");
        
        receipt.append("Status: ").append(order.getStatus()).append("\n");
        receipt.append("Payment: ").append(order.getPaymentStatus()).append("\n\n");
        
        receipt.append("Thank you for choosing\n");
        receipt.append("Coffee Management System!\n\n");
        receipt.append("Generated: ").append(dateFormat.format(new Date())).append("\n");
        
        return receipt.toString();
    }
    
    private void printReceipt(JTextArea receiptArea) {
        try {
            // Create a printer job
            PrinterJob job = PrinterJob.getPrinterJob();
            
            // Set the printable content
            job.setPrintable(new Printable() {
                @Override
                public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) 
                    throws PrinterException {
                    
                    if (pageIndex > 0) {
                        return Printable.NO_SUCH_PAGE;
                    }
                    
                    Graphics2D g2d = (Graphics2D) graphics;
                    g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                    
                    // Set font and color for printing
                    Font font = new Font("Courier New", Font.PLAIN, 10);
                    g2d.setFont(font);
                    g2d.setColor(Color.BLACK);
                    
                    // Split the receipt text into lines
                    String[] lines = receiptArea.getText().split("\n");
                    
                    // Calculate line height
                    FontMetrics metrics = g2d.getFontMetrics(font);
                    int lineHeight = metrics.getHeight();
                    
                    // Start printing from y position 10
                    int y = 10;
                    
                    // Print each line
                    for (String line : lines) {
                        g2d.drawString(line, 10, y);
                        y += lineHeight;
                    }
                    
                    return Printable.PAGE_EXISTS;
                }
            });
            
            // Show print dialog
            if (job.printDialog()) {
                // Print the receipt
                job.print();
                showSuccess("Receipt printed successfully!");
            }
            
        } catch (PrinterException e) {
            showError("Failed to print receipt: " + e.getMessage());
            System.err.println("Printing error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
    
    /**
     * Show success message
     */
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Show error message
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Public method to open Order Dashboard with proper session
     * Call this from your login system after successful authentication
     */
    public static void openWithSession(String username, String role) {
        // Set the session
        SessionManager.login(username, role);
        
        // Open the dashboard
        SwingUtilities.invokeLater(() -> {
            try {
                new OrderDashboard();
            } catch (Exception e) {
                System.err.println("Error opening OrderDashboard: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Error opening Order Dashboard: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    /**
     * Public method to check if user can access this dashboard
     */
    public static boolean canAccess(String userRole) {
        // Allow ADMIN and STAFF roles to access order dashboard
        return "ADMIN".equals(userRole) || "STAFF".equals(userRole) || "MANAGER".equals(userRole);
    }
    
    /**
     * Main method
     */
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // For testing purposes, simulate a login
        // Remove this in production - login should come from actual login process
        SessionManager.login("admin", "ADMIN");
        
        // Launch the application
        SwingUtilities.invokeLater(() -> {
            new LandingPage();
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>                        

    /**
     * @param args the command line arguments
     */
    

    // Variables declaration - do not modify                     
    // End of variables declaration                   
}


/*@SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
/*
    /**
     * @param args the command line arguments
     */
    
/*
    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
*/