/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;


    
    /*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.math.BigDecimal;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.rmi.NotBoundException;
import model.Product;
import model.ProductDTO;
import service.ProductService;
/**
 *
 * @author JONATHAN
 */
public class CafeAdminDashboard extends javax.swing.JFrame {

    /**
     * Creates new form CafeAdminDashboard
     */
    // Custom colors for coffee theme
    private final Color DARK_BROWN = new Color(59, 29, 17);
    private final Color MEDIUM_BROWN = new Color(97, 63, 45);
    private final Color LIGHT_BROWN = new Color(161, 120, 94);
    private final Color CREAM = new Color(239, 224, 205);
    private final Color ACCENT_GOLD = new Color(214, 174, 101);
    private final Color SOFT_WHITE = new Color(248, 246, 242);
    private final Color DANGER_RED = new Color(244, 67, 54);
    
    // Font settings
    private Font titleFont;
    private Font headerFont;
    private Font bodyFont;
    private Font buttonFont;
    
    // UI Components
    private JPanel mainPanel;
    private JPanel contentPanel;
    private JPanel sidebarPanel;
    private JButton homeButton;
    private JButton addAdminButton;
    private JButton adminPanelButton;
    private JButton productPanelButton;
    private JButton logoutButton;
    
    // Product form fields
    private JTextField productNameField;
    private JTextField priceField;
    private JTextField dateField;
    private JTextField quantityField;
    private JTextField searchField;
    
    // Product table
    private JTable productTable;
    private DefaultTableModel tableModel;
    
    // Action buttons
    private JButton printButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton searchButton;
    private JButton addProductButton;
    
    // Product management variables
    private Product selectedProduct = null;
    private ProductDTO selectedProductDTO = null;
    private boolean isUpdateMode = false;

    /**
     * Constructor - initializes the admin dashboard
     */
    public CafeAdminDashboard() {
        // Set up the frame
        setTitle("Cafe Management - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(1000, 600));
        
        // Load fonts
        initializeFonts();
        
        // Create the UI
        createUI();
        
        // Setup all event listeners including navigation
        setupAllEventListeners();
        
        // Make the frame visible
        setVisible(true);
        
        loadProductsOnStartup();
    }
    
    /**
     * Setup all event listeners including navigation
     */
    private void setupAllEventListeners() {
        setupNavigationListeners();
        setupTableSelectionListener();
        setupButtonListeners();
    }
    
    /**
     * Setup navigation listeners for sidebar buttons
     */
    private void setupNavigationListeners() {
        // Home button - navigate to LandingPage
        homeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleHomeNavigation();
            }
        });
        
        // Add Admin button - navigate to CafeAddAdmin
        addAdminButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddAdminNavigation();
            }
        });
        
        // Admin Panel button - navigate to OrderDashboard
        adminPanelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdminPanelNavigation();
            }
        });
        
        // Product Panel button - already active (no navigation needed)
        productPanelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Already on Product Panel - show info message
                JOptionPane.showMessageDialog(
                    CafeAdminDashboard.this,
                    "You are already on the Product Panel.",
                    "Current Page",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
        
        // Logout button - navigate to CafeLoginPage
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogoutNavigation();
            }
        });
    }
    
    /**
     * Handle Home button navigation
     */
    private void handleHomeNavigation() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to go to the Home page?\n",
            "Navigate to Home",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try {
                // Close current window
                this.dispose();
                
                // Open LandingPage
                SwingUtilities.invokeLater(() -> {
                    try {
                        new LandingPage().setVisible(true);
                    } catch (Exception e) {
                        // If LandingPage is not available, show error
                        JOptionPane.showMessageDialog(null,
                            "LandingPage not found. Please check if the class exists.\n" +
                            "Error: " + e.getMessage(),
                            "Navigation Error",
                            JOptionPane.ERROR_MESSAGE);
                        
                        // Reopen admin dashboard if navigation fails
                        new CafeAdminDashboard().setVisible(true);
                    }
                });
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error navigating to Home page: " + e.getMessage(),
                    "Navigation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Handle Add Admin button navigation
     */
    private void handleAddAdminNavigation() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "Navigate to Add Admin page?",
            "Navigate to Add Admin",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try {
                // Close current window
                this.dispose();
                
                // Open CafeAddAdmin
                SwingUtilities.invokeLater(() -> {
                    try {
                        new CafeAddAdmin().setVisible(true);
                    } catch (Exception e) {
                        // If CafeAddAdmin is not available, show error
                        JOptionPane.showMessageDialog(null,
                            "CafeAddAdmin page not found. Please check if the class exists.\n" +
                            "Error: " + e.getMessage(),
                            "Navigation Error",
                            JOptionPane.ERROR_MESSAGE);
                        
                        // Reopen admin dashboard if navigation fails
                        new CafeAdminDashboard().setVisible(true);
                    }
                });
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error navigating to Add Admin page: " + e.getMessage(),
                    "Navigation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Handle Admin Panel button navigation
     */
    private void handleAdminPanelNavigation() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "Navigate to Order Dashboard (Admin Panel)?",
            "Navigate to Admin Panel",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try {
                // Close current window
                this.dispose();
                
                // Open OrderDashboard
                SwingUtilities.invokeLater(() -> {
                    try {
                        new OrderDashboard().setVisible(true);
                    } catch (Exception e) {
                        // If OrderDashboard is not available, show error
                        JOptionPane.showMessageDialog(null,
                            "OrderDashboard not found. Please check if the class exists.\n" +
                            "Error: " + e.getMessage(),
                            "Navigation Error",
                            JOptionPane.ERROR_MESSAGE);
                        
                        // Reopen admin dashboard if navigation fails
                        new CafeAdminDashboard().setVisible(true);
                    }
                });
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error navigating to Admin Panel: " + e.getMessage(),
                    "Navigation Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Handle Logout button navigation
     */
    
   
    
    private void handleLogoutNavigation() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?\nYou will be redirected to the login page.",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            try {
                // Close current window
                this.dispose();
                
                // Open CafeLoginPage
                SwingUtilities.invokeLater(() -> {
                    try {
                        new CafeLoginPage().setVisible(true);
                    } catch (Exception e) {
                        // If CafeLoginPage is not available, show error
                        JOptionPane.showMessageDialog(null,
                            "CafeLoginPage not found. Please check if the class exists.\n" +
                            "Error: " + e.getMessage(),
                            "Navigation Error",
                            JOptionPane.ERROR_MESSAGE);
                        
                        // Exit application if login page can't be found
                        System.exit(0);
                    }
                });
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error during logout: " + e.getMessage(),
                    "Logout Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void setupTableSelectionListener() {
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                handleRowSelectionForFormFill();
            }
        });
    }

    /**
     * Handle row selection and populate form fields with selected product data
     */
    private void handleRowSelectionForFormFill() {
        int selectedRow = productTable.getSelectedRow();
        
        if (selectedRow >= 0) {
            // Get data from the selected row
            String productName = (String) tableModel.getValueAt(selectedRow, 0);
            String quantity = (String) tableModel.getValueAt(selectedRow, 1);
            String price = (String) tableModel.getValueAt(selectedRow, 2);
            
            // Skip if it's a placeholder row
            if ("No products available".equals(productName) || 
                productName.startsWith("No products found") ||
                productName.startsWith("Error loading")) {
                
                // Clear form if placeholder row is selected
                clearFormFields();
                selectedProductDTO = null;
                updateButtonStates();
                return;
            }
            
            // Populate the form fields
            populateFormFields(productName, quantity, price);
            
            // Also update the selection tracking for other operations
            handleRowSelection();
            
            System.out.println("Form populated with: " + productName + ", " + quantity + ", " + price);
            
        } else {
            // No row selected - clear the form
            clearFormFields();
            selectedProductDTO = null;
            updateButtonStates();
        }
    }

    /**
     * Populate form fields with the selected product data
     */
    private void enhanceSearchField() {
    // Add placeholder text behavior
    addPlaceholderText(searchField, "Enter product name...");
    
    // Add search on Enter key
    searchField.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                handleSearchProduct();
            }
        }
    });
    
    // Add clear button functionality
    searchField.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                searchField.setText("");
                refreshProductTable(); // Show all products
            }
        }
    });
}

    private void populateFormFields(String productName, String quantity, String price) {
        // Set product name
        productNameField.setText(productName);
        
        // Set quantity (remove any formatting)
        quantityField.setText(quantity);
        
        // Set price (remove Rwf  symbol and any formatting)
        String cleanPrice = price.replace("Rwf ", "").replace(",", "").trim();
        priceField.setText(cleanPrice);
        
        // Date field remains current date (as per your design)
        dateField.setText(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
        
        // Optional: Change button mode to update mode
        enterUpdateMode();
    }
        
    /**
     * Initialize custom fonts
     */
    private void initializeFonts() {
        titleFont = new Font("Segoe UI", Font.BOLD, 24);
        headerFont = new Font("Segoe UI", Font.BOLD, 18);
        bodyFont = new Font("Segoe UI", Font.PLAIN, 14);
        buttonFont = new Font("Segoe UI", Font.BOLD, 14);
        
        // Fallback if fonts not available
        if (!isFontAvailable("Segoe UI")) {
            titleFont = new Font("SansSerif", Font.BOLD, 24);
            headerFont = new Font("SansSerif", Font.BOLD, 18);
            bodyFont = new Font("SansSerif", Font.PLAIN, 14);
            buttonFont = new Font("SansSerif", Font.BOLD, 14);
        }
    }
    
    private void enterUpdateMode() {
        isUpdateMode = true;
        
        // Change button appearance to indicate update mode
        addProductButton.setText("UPDATE PRODUCT");
        addProductButton.setBackground(ACCENT_GOLD);
        addProductButton.setForeground(DARK_BROWN);
        
        // Optional: Add a subtle border to indicate edit mode
        productNameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_GOLD, 2, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        priceField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_GOLD, 2, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        quantityField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_GOLD, 2, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    /**
     * Exit update mode and reset to add mode
     */
    private void exitUpdateMode() {
        isUpdateMode = false;
        selectedProduct = null;
        
        // Reset button to add mode
        addProductButton.setText("ADD PRODUCT");
        addProductButton.setBackground(DARK_BROWN);
        addProductButton.setForeground(Color.DARK_GRAY);
        
        // Reset field borders to normal
        styleTextField(productNameField);
        styleTextField(priceField);
        styleTextField(quantityField);
        
        // Clear table selection
        productTable.clearSelection();
        
        // Update button states
        updateButtonStates();
    }
        
    /**
     * Check if a font is available in the system
     */
    private boolean isFontAvailable(String fontName) {
        Font[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts();
        for (Font font : fonts) {
            if (font.getFontName().equals(fontName)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Create the user interface
     */
    private void addPlaceholderText(JTextField textField, String placeholder) {
    textField.setForeground(Color.GRAY);
    textField.setText(placeholder);
    
    textField.addFocusListener(new FocusListener() {
        @Override
        public void focusGained(FocusEvent e) {
            if (textField.getText().equals(placeholder)) {
                textField.setText("");
                textField.setForeground(Color.BLACK);
            }
        }
        
        @Override
        public void focusLost(FocusEvent e) {
            if (textField.getText().isEmpty()) {
                textField.setForeground(Color.GRAY);
                textField.setText(placeholder);
            }
        }
    });
}
    private void createUI() {
    // Create main panel with BorderLayout
    mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBackground(SOFT_WHITE);
    
    // Create and add the sidebar
    sidebarPanel = createSidebarPanel();
    mainPanel.add(sidebarPanel, BorderLayout.WEST);
    
    // Create and add the content panel with ENHANCED HEADER
    contentPanel = createContentPanel();
    mainPanel.add(contentPanel, BorderLayout.CENTER);
    
    // Add the main panel to the frame
    setContentPane(mainPanel);
    
    // ENHANCE the search field after UI creation
    SwingUtilities.invokeLater(() -> {
        enhanceSearchField();
    });
}
    
    /**
     * Creates the sidebar panel with navigation buttons
     */
    private JPanel createSidebarPanel() {
        // Create a panel with wood-like background
        JPanel sidebarPanel = new WoodBackgroundPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setPreferredSize(new Dimension(250, 0));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        
        // App title
        JLabel titleLabel = new JLabel("Cafe Management System");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        
        // Create navigation buttons
        homeButton = createNavButton("Home", "");
        addAdminButton = createNavButton("Add Admin", "");
        adminPanelButton = createNavButton("Admin Panel", "");
        productPanelButton = createNavButton("Product Panel", "");
        logoutButton = createNavButton("Log Out", "");

        
        // Style logout button differently
        logoutButton.setBackground(Color.WHITE);
        logoutButton.setForeground(DARK_BROWN);
        
        // Highlight active button (Product Panel)
        productPanelButton.setBackground(ACCENT_GOLD);
        productPanelButton.setForeground(DARK_BROWN);
        
        // Add components to the sidebar with spacing
        sidebarPanel.add(titleLabel);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        sidebarPanel.add(homeButton);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebarPanel.add(addAdminButton);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebarPanel.add(adminPanelButton);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebarPanel.add(productPanelButton);
        sidebarPanel.add(Box.createVerticalGlue());
        sidebarPanel.add(logoutButton);
        
        return sidebarPanel;
    }
    
    /**
     * Creates a styled navigation button for the sidebar
     */
    private JButton createNavButton(String text, String icon) {
        JButton button = new JButton(icon + " " + text);
        button.setFont(buttonFont);
        button.setForeground(Color.DARK_GRAY);
        button.setBackground(new Color(59, 29, 17, 100));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MEDIUM_BROWN, 1, true),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button != productPanelButton && button != logoutButton) { // Skip if it's the active button or logout
                    button.setBackground(new Color(97, 63, 45, 150));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button != productPanelButton && button != logoutButton) { // Skip if it's the active button or logout
                    button.setBackground(new Color(59, 29, 17, 100));
                }
            }
        });
        
        return button;
    }
    
    /**
     * Creates the main content panel with product form and table
     */
    private JPanel createContentPanel() {
        JPanel mainContentPanel = new JPanel(new BorderLayout(15, 15));
        mainContentPanel.setBackground(SOFT_WHITE);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // Add header panel
        JPanel headerPanel = createHeaderPanel();
        mainContentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Create container for form and table
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(SOFT_WHITE);
        
        // Add product form
        JPanel productFormPanel = createProductFormPanel();
        centerPanel.add(productFormPanel, BorderLayout.NORTH);
        
        // Add product table
        JPanel tablePanel = createProductTablePanel();
        centerPanel.add(tablePanel, BorderLayout.CENTER);
        
        // Add buttons panel
        JPanel buttonsPanel = createButtonsPanel();
        centerPanel.add(buttonsPanel, BorderLayout.SOUTH);
        
        mainContentPanel.add(centerPanel, BorderLayout.CENTER);
        
        return mainContentPanel;
    }
    
    /**
     * Creates the header panel with title and search
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setBackground(SOFT_WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        // Page title
        JLabel titleLabel = new JLabel("PRODUCT PANEL");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(DARK_BROWN);
        
        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(SOFT_WHITE);
        
        JLabel searchLabel = new JLabel("FIND PRODUCT");
        searchLabel.setFont(headerFont);
        searchLabel.setForeground(DARK_BROWN);
        searchPanel.add(searchLabel, BorderLayout.NORTH);
        
        JPanel searchControlsPanel = new JPanel(new BorderLayout(10, 0));
        searchControlsPanel.setBackground(SOFT_WHITE);
        searchControlsPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        
        // Fixed search field with proper padding
        searchField = new JTextField();
        searchField.setFont(bodyFont);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LIGHT_BROWN, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)  // Fixed padding - reduced from 100 to 10px
        ));
        
        searchButton = new JButton("Search");
        styleActionButton(searchButton, DARK_BROWN, DARK_BROWN);
        searchButton.setPreferredSize(new Dimension(120, 40));
        
        searchControlsPanel.add(searchField, BorderLayout.CENTER);
        searchControlsPanel.add(searchButton, BorderLayout.EAST);
        
        searchPanel.add(searchControlsPanel, BorderLayout.CENTER);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    /**
     * Creates the product form panel
     */
    private JPanel createProductFormPanel() {
        JPanel formContainerPanel = new JPanel(new BorderLayout());
        formContainerPanel.setBackground(SOFT_WHITE);
        
        // Create form panel with shadow and rounded corners
        JPanel formPanel = new RoundedPanel(15, SOFT_WHITE);
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 10, 10);
        
        // Product Name
        JLabel nameLabel = new JLabel("Product Name");
        nameLabel.setFont(bodyFont);
        nameLabel.setForeground(DARK_BROWN);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(nameLabel, gbc);
        
        productNameField = new JTextField();
        styleTextField(productNameField);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1;
        formPanel.add(productNameField, gbc);
        
        // Price
        JLabel priceLabel = new JLabel("Price");
        priceLabel.setFont(bodyFont);
        priceLabel.setForeground(DARK_BROWN);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(priceLabel, gbc);
        
        priceField = new JTextField();
        styleTextField(priceField);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1;
        formPanel.add(priceField, gbc);
        
        // Date
        JLabel dateLabel = new JLabel("Date");
        dateLabel.setFont(bodyFont);
        dateLabel.setForeground(DARK_BROWN);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(dateLabel, gbc);
        
        // Date field (disabled, showing current date)
        dateField = new JTextField();
        styleTextField(dateField);
        dateField.setText(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
        dateField.setEditable(false);  // Make it non-editable
        dateField.setBackground(new Color(240, 240, 240));  // Light gray background for disabled state
        dateField.setFocusable(false);  // Cannot receive focus
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1;
        formPanel.add(dateField, gbc);
        
        // Quantity
        JLabel quantityLabel = new JLabel("QUANTITY");
        quantityLabel.setFont(bodyFont);
        quantityLabel.setForeground(DARK_BROWN);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formPanel.add(quantityLabel, gbc);
        
        quantityField = new JTextField();
        styleTextField(quantityField);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1;
        formPanel.add(quantityField, gbc);
        
        // ADD PRODUCT BUTTON - NEW ADDITION
        addProductButton = new JButton("ADD PRODUCT");
        styleActionButton(addProductButton, DARK_BROWN, Color.DARK_GRAY);
        addProductButton.setPreferredSize(new Dimension(150, 45));
        
        // Add action listener for the add product button
        addProductButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddProduct();
            }
        });
        
        // Place the button spanning across both columns
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2; // Span across both columns
        gbc.weightx = 1;
        gbc.insets = new Insets(20, 10, 10, 10); // More top margin for spacing
        gbc.anchor = GridBagConstraints.CENTER; // Center the button
        formPanel.add(addProductButton, gbc);
        
        formContainerPanel.add(formPanel, BorderLayout.CENTER);
        
        return formContainerPanel;
    }
    
    private void handlePrintTable() {
        try {
            boolean printed = productTable.print();
            if (printed) {
                JOptionPane.showMessageDialog(
                    this,
                    "Product table sent to printer successfully!",
                    "Print Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Failed to print table: " + e.getMessage(),
                "Print Error",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }
    
    /**
     * Creates the product table panel
     */
    private JPanel createProductTablePanel() {
        JPanel tableContainerPanel = new JPanel(new BorderLayout());
        tableContainerPanel.setBackground(SOFT_WHITE);
        
        // Create table panel with shadow and rounded corners
        JPanel tablePanel = new RoundedPanel(15, SOFT_WHITE);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Create table model with columns
        String[] columnNames = {"PRODUCT NAME", "QUANTITY", "PRICE"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        // Create and configure the table
        productTable = new JTable(tableModel);
        productTable.setFont(bodyFont);
        productTable.setRowHeight(35);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setShowGrid(true);
        productTable.setGridColor(new Color(230, 230, 230));
        productTable.getTableHeader().setFont(headerFont.deriveFont(Font.BOLD, 14));
        productTable.getTableHeader().setBackground(LIGHT_BROWN);
        productTable.getTableHeader().setForeground(DARK_BROWN);
        productTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        
        // Create scroll pane for the table
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(SOFT_WHITE);
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        tableContainerPanel.add(tablePanel, BorderLayout.CENTER);
        
        return tableContainerPanel;
    }
    
    /**
     * Creates the buttons panel
     */
    private JPanel createButtonsPanel() {
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonsPanel.setBackground(SOFT_WHITE);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        // Create action buttons
        printButton = new JButton("PRINT");
        styleActionButton(printButton, LIGHT_BROWN, DARK_BROWN);
        
        updateButton = new JButton("UPDATE");
        styleActionButton(updateButton, LIGHT_BROWN, DARK_BROWN);
        
        deleteButton = new JButton("DELETE");
        styleActionButton(deleteButton, LIGHT_BROWN, DARK_BROWN);
        
        refreshButton = new JButton("REFRESH");
        styleActionButton(refreshButton, LIGHT_BROWN, DARK_BROWN);
        
        // Add buttons to panel
        buttonsPanel.add(printButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(refreshButton);
        
        return buttonsPanel;
    }
    
    /**
     * Style text fields with consistent look
     */
    private void styleTextField(JTextField textField) {
        textField.setFont(bodyFont);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LIGHT_BROWN, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }
    
    /**
     * Style action buttons with consistent look
     */
    private void styleActionButton(JButton button, Color bgColor, Color textColor) {
        button.setFont(buttonFont);
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(130, 40));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 1, true),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }
    
    /**
     * Custom panel with rounded corners and shadow effect
     */
    private class RoundedPanel extends JPanel {
        private int cornerRadius;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color bgColor) {
            super();
            this.cornerRadius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Draw shadow
            g2d.setColor(new Color(0, 0, 0, 20));
            for (int i = 0; i < 5; i++) {
                g2d.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, cornerRadius + i, cornerRadius + i);
            }

            // Draw background
            g2d.setColor(backgroundColor);
            g2d.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, cornerRadius, cornerRadius);
            
            // Draw subtle border
            g2d.setColor(new Color(0, 0, 0, 30));
            g2d.drawRoundRect(0, 0, getWidth() - 6, getHeight() - 6, cornerRadius, cornerRadius);
            
            g2d.dispose();
        }
    }
         
    private void handleRowSelection() {
        int selectedRow = productTable.getSelectedRow();
        
        if (selectedRow >= 0) {
            String productName = (String) tableModel.getValueAt(selectedRow, 0);
            String quantity = (String) tableModel.getValueAt(selectedRow, 1);
            String price = (String) tableModel.getValueAt(selectedRow, 2);
            
            // Skip if it's a placeholder row
            if ("No products available".equals(productName) || 
                productName.startsWith("No products found") ||
                productName.startsWith("Error loading")) {
                selectedProductDTO = null;
                selectedProduct = null;
                updateButtonStates();
                return;
            }
            
            // Find the full product details from the server using DTOs
            try {
                Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
                ProductService productService = (ProductService) theRegistry.lookup("product");
                
                // Get all DTOs and find the selected one
                java.util.List<ProductDTO> products = productService.getAllProductsDTO();
                
                for (ProductDTO product : products) {
                    if (product.getProductName().equals(productName)) {
                        selectedProductDTO = product;
                        
                        // Also create a Product object for backward compatibility
                        selectedProduct = new Product();
                        selectedProduct.setId(product.getId());
                        selectedProduct.setProductName(product.getProductName());
                        selectedProduct.setPrice(product.getPrice());
                        selectedProduct.setQuantity(product.getQuantity());
                        selectedProduct.setPurchasedDate(product.getPurchasedDate());
                        break;
                    }
                }
                
                // Update button states
                updateButtonStates();
                
                System.out.println("Selected product: " + productName + " (ID: " + 
                                 (selectedProductDTO != null ? selectedProductDTO.getId() : "not found") + ")");
                
            } catch (Exception e) {
                System.err.println("Error getting product details: " + e.getMessage());
                selectedProductDTO = null;
                selectedProduct = null;
                updateButtonStates();
            }
        } else {
            selectedProductDTO = null;
            selectedProduct = null;
            updateButtonStates();
        }
    }

    /**
     * Update button states based on selection
     */
    private void updateButtonStates() {
        boolean hasSelection = selectedProductDTO != null;
        
        deleteButton.setEnabled(hasSelection);
        updateButton.setEnabled(hasSelection);
        
        if (hasSelection) {
            deleteButton.setToolTipText("Delete: " + selectedProductDTO.getProductName());
            updateButton.setToolTipText("Edit: " + selectedProductDTO.getProductName());
        } else {
            deleteButton.setToolTipText("Select a product to delete");
            updateButton.setToolTipText("Select a product to edit");
        }
    }

    /**
     * Handle delete product button - Enhanced version
     */
    private void handleDeleteProduct() {
        if (selectedProductDTO == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a product from the table to delete",
                "No Product Selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        // Show confirmation dialog with product details
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this product?\n\n" +
            "Product: " + selectedProductDTO.getProductName() + "\n" +
            "Price: Rwf " + selectedProductDTO.getPrice() + "\n" +
            "Quantity: " + selectedProductDTO.getQuantity() + "\n\n" +
            "This action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            try {
                Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
                ProductService productService = (ProductService) theRegistry.lookup("product");
                
                // Delete using DTO method
                boolean success = productService.deleteProductDTO(selectedProductDTO.getId());
                
                if (success) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Product '" + selectedProductDTO.getProductName() + "' deleted successfully!",
                        "Delete Success",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    
                    // Clear selection and refresh table
                    selectedProductDTO = null;
                    productTable.clearSelection();
                    refreshProductTable();
                    updateButtonStates();
                    
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Failed to delete product '" + selectedProductDTO.getProductName() + "'.\n" +
                        "The product may have been deleted by another user.",
                        "Delete Failed",
                        JOptionPane.ERROR_MESSAGE
                    );
                    
                    // Refresh table to sync with database
                    refreshProductTable();
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Error deleting product: " + e.getMessage(),
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE
                );
                e.printStackTrace();
            }
        }
    }

    /**
     * Handle Add/Update Product button click - Enhanced version
     */
    private void handleAddProduct() {
        try {
            // Validation code
            if (productNameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a product name",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                productNameField.requestFocus();
                return;
            }
            
            if (priceField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a price",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                priceField.requestFocus();
                return;
            }
            
            if (quantityField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a quantity",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                quantityField.requestFocus();
                return;
            }
            
            // Validate price is a valid number
            BigDecimal price;
            try {
                double priceValue = Double.parseDouble(priceField.getText().trim());
                if (priceValue <= 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Price must be a positive number",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    priceField.requestFocus();
                    return;
                }
                price = new BigDecimal(priceValue);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid price (numbers only)",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                priceField.requestFocus();
                return;
            }
            
            // Validate quantity is a valid integer
            int quantity;
            try {
                quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Quantity must be a positive number",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    quantityField.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid quantity (whole numbers only)",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                quantityField.requestFocus();
                return;
            }
            
            // Get the form data
            String productName = productNameField.getText().trim();
            
            // Create Registry and lookup the product service
            Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
            ProductService productService = (ProductService) theRegistry.lookup("product");
            
            if (isUpdateMode && selectedProduct != null) {
                // UPDATE MODE - Use DTO
                System.out.println("=== Updating Product ===");
                System.out.println("ID: " + selectedProduct.getId());
                System.out.println("Name: " + productName);
                System.out.println("Price: " + price);
                System.out.println("Quantity: " + quantity);
                
                // Create ProductDTO for update
                ProductDTO updateDTO = new ProductDTO();
                updateDTO.setId(selectedProduct.getId());
                updateDTO.setProductName(productName);
                updateDTO.setPrice(price);
                updateDTO.setQuantity(quantity);
                updateDTO.setPurchasedDate(selectedProduct.getPurchasedDate());
                
                // Call DTO update method instead of entity method
                boolean success = productService.updateProductDTO(updateDTO);
                
                if (success) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Product updated successfully!\n" +
                        "Name: " + productName + "\n" +
                        "Price: Rwf " + price + "\n" +
                        "Quantity: " + quantity,
                        "Update Success",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    
                    // Clear form and exit update mode
                    clearFormFields();
                    exitUpdateMode();
                    
                    // Refresh the table
                    refreshProductTable();
                    
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Failed to update product. Please try again.",
                        "Update Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
                
            } else {
                // ADD MODE - Use DTO
                System.out.println("=== Adding Product ===");
                System.out.println("Name: " + productName);
                System.out.println("Price: " + price);
                System.out.println("Quantity: " + quantity);
                
                // Create ProductDTO object (NOT Product entity)
                ProductDTO productDTO = new ProductDTO();
                productDTO.setProductName(productName);
                productDTO.setPrice(price);
                productDTO.setQuantity(quantity);
                productDTO.setPurchasedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                
                // Use DTO method instead of entity method
                ProductDTO createdProductDTO = productService.createProductDTO(productDTO);
                
                if (createdProductDTO != null) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Product added successfully!\n" +
                        "ID: " + createdProductDTO.getId() + "\n" +
                        "Name: " + createdProductDTO.getProductName() + "\n" +
                        "Price: Rwf " + createdProductDTO.getPrice() + "\n" +
                        "Quantity: " + createdProductDTO.getQuantity(),
                        "Add Success",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    
                    // Clear the form
                    clearFormFields();
                    
                    // Refresh the table
                    refreshProductTable();
                    
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Failed to add product. Please try again.",
                        "Add Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
            
        } catch (RemoteException rex) {
            JOptionPane.showMessageDialog(
                this,
                "Server communication error: " + rex.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE
            );
            rex.printStackTrace();
        } catch (NotBoundException nbex) {
            JOptionPane.showMessageDialog(
                this,
                "Product service not available on server",
                "Service Error",
                JOptionPane.ERROR_MESSAGE
            );
            nbex.printStackTrace();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "An unexpected error occurred: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }
    
    private void clearFormFields() {
        productNameField.setText("");
        priceField.setText("");
        quantityField.setText("");
        dateField.setText(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
        
        // Exit update mode
        exitUpdateMode();
    }
    
    private void setupButtonListeners() {
        // Update button action - SIMPLIFIED - just trigger the automatic population
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedProductDTO == null) {
                    JOptionPane.showMessageDialog(
                        CafeAdminDashboard.this,
                        "Please select a product from the table first",
                        "No Product Selected",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
                
                // Show info that the form is ready for editing
                JOptionPane.showMessageDialog(
                    CafeAdminDashboard.this,
                    "Product data is loaded in the form above.\n" +
                    "Modify the fields and click 'UPDATE PRODUCT' to save changes.",
                    "Ready to Edit",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
        
        // Delete button action
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDeleteProduct();
            }
        });
        
        // Refresh button action
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRefreshButton();
            }
        });
        
        // Search button action
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSearchProduct();
            }
        });
        
        // Print button action
        printButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePrintTable();
            }
        });
        
        // Initially disable update and delete buttons
        updateButtonStates();
    }

    private void handleRefreshButton() {
        try {
            System.out.println("=== Refresh Button Clicked ===");
            
            // Show loading message
            refreshButton.setText("Loading...");
            refreshButton.setEnabled(false);
            
            // Refresh the table data
            refreshProductTable();
            
            // Reset button
            refreshButton.setText("REFRESH");
            refreshButton.setEnabled(true);
            
            // Show success message
            JOptionPane.showMessageDialog(
                this,
                "Product table refreshed successfully!\nLoaded all products from database.",
                "Refresh Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
            
            System.out.println("Product table refreshed successfully");
            
        } catch (Exception e) {
            // Reset button on error
            refreshButton.setText("REFRESH");
            refreshButton.setEnabled(true);
            
            System.err.println("Error refreshing products: " + e.getMessage());
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(
                this,
                "Failed to refresh product data.\nError: " + e.getMessage(),
                "Refresh Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Refresh the product table with data from database
     */
    private void refreshProductTable() {
        try {
            // Clear existing table data
            tableModel.setRowCount(0);
            
            // Use DTO method instead of entity method
            Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
            ProductService productService = (ProductService) theRegistry.lookup("product");
            
            // Call DTO method to avoid Hibernate serialization issues
            java.util.List<ProductDTO> products = productService.getAllProductsDTO();
            
            if (products != null && !products.isEmpty()) {
                // Add each product to the table
                for (ProductDTO product : products) {
                    String priceText = String.format("Rwf %.2f", product.getPrice().doubleValue());
                    String quantityText = String.valueOf(product.getQuantity());
                    
                    tableModel.addRow(new Object[]{
                        product.getProductName(),
                        quantityText,
                        priceText
                    });
                }
            } else {
                // Show message when no products exist
                tableModel.addRow(new Object[]{"No products available", "", ""});
            }
            
        } catch (Exception e) {
            System.err.println("Error refreshing product table: " + e.getMessage());
            e.printStackTrace();
            
            // Show error in table
            tableModel.addRow(new Object[]{"Error loading products", "", ""});
        }
    }

    /**
     * Load products when the dashboard starts
     */
    private void loadProductsOnStartup() {
        // Load products when the dashboard starts
        SwingUtilities.invokeLater(() -> {
            refreshProductTable();
        });
    }

    private void handleUpdateProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a product to update",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        String productName = (String) tableModel.getValueAt(selectedRow, 0);
        String quantity = (String) tableModel.getValueAt(selectedRow, 1);
        String price = (String) tableModel.getValueAt(selectedRow, 2);
        
        // Pre-fill the form with selected product data
        productNameField.setText(productName);
        quantityField.setText(quantity);
        priceField.setText(price.replace("Rwf ", "")); // Remove Rwf  sign
        
        JOptionPane.showMessageDialog(
            this,
            "Product data loaded into form. Modify the fields and click 'ADD PRODUCT' to update.",
            "Update Mode",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleSearchProduct() {
        String searchTerm = searchField.getText().trim();
        
        if (searchTerm.isEmpty()) {
            // If search is empty, reload all products
            refreshProductTable();
            return;
        }
        
        try {
            Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
            ProductService productService = (ProductService) theRegistry.lookup("product");
            
            // Use DTO search method
            java.util.List<ProductDTO> products = productService.searchProductsDTOByName(searchTerm);
            
            // Clear existing table data
            tableModel.setRowCount(0);
            
            if (products != null && !products.isEmpty()) {
                // Add each found product to the table
                for (ProductDTO product : products) {
                    String priceText = String.format("Rwf %.2f", product.getPrice().doubleValue());
                    String quantityText = String.valueOf(product.getQuantity());
                    
                    tableModel.addRow(new Object[]{
                        product.getProductName(),
                        quantityText,
                        priceText
                    });
                }
                
                JOptionPane.showMessageDialog(
                    this,
                    "Found " + products.size() + " product(s) matching '" + searchTerm + "'",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                tableModel.addRow(new Object[]{"No products found matching '" + searchTerm + "'", "", ""});
                
                JOptionPane.showMessageDialog(
                    this,
                    "No products found matching '" + searchTerm + "'",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Error searching products: " + e.getMessage(),
                "Search Error",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }
        
    /**
     * Custom panel with wood background for sidebar
     */
    private class WoodBackgroundPanel extends JPanel {
        private BufferedImage woodTexture;
        
        public WoodBackgroundPanel() {
            setOpaque(false);
            createWoodTexture();
        }
        
        private void createWoodTexture() {
            woodTexture = new BufferedImage(250, 600, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = woodTexture.createGraphics();
            
            // Create wood background gradient
            GradientPaint woodGradient = new GradientPaint(
                0, 0, new Color(97, 63, 45),
                0, 600, new Color(59, 29, 17)
            );
            g2d.setPaint(woodGradient);
            g2d.fillRect(0, 0, 250, 600);
            
            // Add wood grain texture
            g2d.setColor(new Color(0, 0, 0, 20));
            for (int i = 0; i < 200; i++) {
                int y = (int) (Math.random() * 600);
                int length = 10 + (int) (Math.random() * 240);
                int thickness = 1 + (int) (Math.random() * 3);
                g2d.setStroke(new BasicStroke(thickness));
                g2d.drawLine(0, y, length, y);
            }
            
            // Add highlights
            g2d.setColor(new Color(255, 255, 255, 10));
            for (int i = 0; i < 50; i++) {
                int y = (int) (Math.random() * 600);
                int length = 5 + (int) (Math.random() * 100);
                g2d.drawLine(0, y, length, y);
            }
            
            g2d.dispose();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.drawImage(woodTexture, 0, 0, getWidth(), getHeight(), this);
            g2d.dispose();
        }
    }
    
    /**
     * Main method to run the application
     */
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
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

    // Variables declaration - do not modify                     
    // End of variables declaration                   
}
       

    
       

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
/*
    @SuppressWarnings("unchecked")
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

    /**
     * @param args the command line arguments
     */
/*

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
*/