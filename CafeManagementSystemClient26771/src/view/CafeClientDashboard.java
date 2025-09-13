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
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import model.ProductDTO;
import service.ProductService;
import java.math.BigDecimal;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.rmi.NotBoundException;
import model.OrderDTO;
import model.OrderItemDTO;
import service.OrderService;
/**
 *
 * @author JONATHAN
 */
public class CafeClientDashboard extends javax.swing.JFrame {

    /**
     * Creates new form CafeClientDashboard
     */
    // Modern color palette for attractive UI
    private final Color PRIMARY_GOLD = new Color(212, 175, 55);      // Luxury gold
    private final Color DEEP_BROWN = new Color(62, 39, 35);          // Rich coffee brown
    private final Color WARM_CREAM = new Color(245, 235, 220);       // Warm cream
    private final Color SOFT_WHITE = new Color(252, 249, 246);       // Soft white
    private final Color ACCENT_ORANGE = new Color(227, 114, 34);     // Coffee accent
    private final Color LIGHT_GRAY = new Color(240, 240, 240);       // Light gray
    private final Color SUCCESS_GREEN = new Color(76, 175, 80);      // Success green
    private final Color CARD_SHADOW = new Color(0, 0, 0, 15);        // Card shadows
    private final Color DANGER_RED = new Color(244, 67, 54);         // Logout button color
    
    // Typography
    private Font titleFont;
    private Font headerFont;
    private Font bodyFont;
    private Font priceFont;
    private Font buttonFont;
    
    // UI Components
    private JPanel mainPanel;
    private JPanel headerPanel;
    private JPanel contentPanel;
    private JPanel cartPanel;
    private JPanel productsGridPanel;
    private JScrollPane productsScrollPane;
    
    // Header components
    private JLabel welcomeLabel;
    private JLabel cartCountLabel;
    private JButton cartButton;
    private JButton backButton;
    private JButton logoutButton;
    private JTextField searchField;
    private JButton searchButton;
    
    // Cart components
    private DefaultListModel<CartItem> cartModel;
    private JList<CartItem> cartList;
    private JLabel totalLabel;
    private JButton checkoutButton;
    private JButton clearCartButton;
    
    // Data
    private List<ProductDTO> allProducts;
    private List<CartItem> cart;
    private BigDecimal totalAmount;
    
    // User information
    private String currentUserName;
    private String currentUserEmail;
    
    // Cart visibility state
    private boolean isCartExpanded = false;

    /**
     * Cart item class to represent products in cart
     */
    public static class CartItem {
        private ProductDTO product;
        private int quantity;
        private BigDecimal subtotal;
        
        public CartItem(ProductDTO product, int quantity) {
            this.product = product;
            this.quantity = quantity;
            this.subtotal = product.getPrice().multiply(new BigDecimal(quantity));
        }
        
        // Getters and setters
        public ProductDTO getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { 
            this.quantity = quantity; 
            this.subtotal = product.getPrice().multiply(new BigDecimal(quantity));
        }
        public BigDecimal getSubtotal() { return subtotal; }
        
        @Override
        public String toString() {
            return String.format("%s x%d - Rwf %.2f", 
                product.getProductName(), quantity, subtotal.doubleValue());
        }
    }
    
    /**
     * Constructor with user information
     */
    public CafeClientDashboard(String userName, String userEmail) {
        this.currentUserName = userName != null ? userName : "Guest";
        this.currentUserEmail = userEmail != null ? userEmail : "";
        
        initializeData();
        initializeFonts();
        setupFrame();
        createUI();
        loadProducts();
        setVisible(true);
    }
    
    /**
     * Default constructor for backward compatibility
     */
    public CafeClientDashboard() {
        this("Guest User", "");
    }
    
    /**
     * Initialize data structures
     */
    private void initializeData() {
        allProducts = new ArrayList<>();
        cart = new ArrayList<>();
        totalAmount = BigDecimal.ZERO;
        cartModel = new DefaultListModel<>();
    }
    
    /**
     * Initialize fonts
     */
    private void initializeFonts() {
        try {
            titleFont = new Font("Segoe UI", Font.BOLD, 28);
            headerFont = new Font("Segoe UI", Font.BOLD, 20);
            bodyFont = new Font("Segoe UI", Font.PLAIN, 14);
            priceFont = new Font("Segoe UI", Font.BOLD, 16);
            buttonFont = new Font("Segoe UI", Font.BOLD, 14);
        } catch (Exception e) {
            // Fallback fonts
            titleFont = new Font("SansSerif", Font.BOLD, 28);
            headerFont = new Font("SansSerif", Font.BOLD, 20);
            bodyFont = new Font("SansSerif", Font.PLAIN, 14);
            priceFont = new Font("SansSerif", Font.BOLD, 16);
            buttonFont = new Font("SansSerif", Font.BOLD, 14);
        }
    }
    
    /**
     * Setup main frame
     */
    private void setupFrame() {
        setTitle("☕ Coffee Management System - Order Now");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1200, 700));
        
        // Set custom icon (you can add an actual icon file)
        try {
            setIconImage(createCoffeeIcon());
        } catch (Exception e) {
            // Ignore if icon creation fails
        }
    }
    
    /**
     * Create a simple coffee cup icon
     */
    private BufferedImage createCoffeeIcon() {
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Coffee cup shape
        g2d.setColor(DEEP_BROWN);
        g2d.fillRoundRect(6, 10, 20, 18, 4, 4);
        g2d.setColor(PRIMARY_GOLD);
        g2d.fillRoundRect(8, 12, 16, 12, 2, 2);
        
        // Handle
        g2d.setColor(DEEP_BROWN);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawArc(24, 15, 6, 8, -90, 180);
        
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
        
        // Create main content area
        contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(SOFT_WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create products area
        JPanel productsPanel = createProductsPanel();
        contentPanel.add(productsPanel, BorderLayout.CENTER);
        
        // Create cart panel
        cartPanel = createCartPanel();
        cartPanel.setVisible(false); // Initially hidden
        contentPanel.add(cartPanel, BorderLayout.EAST);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Create beautiful header panel
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setLayout(new BorderLayout());
        header.setBackground(DEEP_BROWN);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        // Left side - Welcome message with user name
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(DEEP_BROWN);
        
        JLabel logoLabel = new JLabel("☕");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        leftPanel.add(logoLabel);
        
        welcomeLabel = new JLabel("Coffee Management System");
        welcomeLabel.setFont(titleFont);
        welcomeLabel.setForeground(PRIMARY_GOLD);
        leftPanel.add(welcomeLabel);
        
        JLabel subtitleLabel = new JLabel("  Premium Coffee & More");
        subtitleLabel.setFont(bodyFont);
        subtitleLabel.setForeground(WARM_CREAM);
        leftPanel.add(subtitleLabel);
        
        // User greeting
        JLabel userLabel = new JLabel("");
        userLabel.setFont(bodyFont);
        userLabel.setForeground(PRIMARY_GOLD);
        leftPanel.add(userLabel);
        
        // Center - Search bar
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setBackground(DEEP_BROWN);
        
        searchField = new JTextField(20);
        searchField.setFont(bodyFont);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_GOLD, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        searchField.addActionListener(e -> searchProducts());
        
        searchButton = new JButton(" Search");
        styleButton(searchButton, PRIMARY_GOLD, DEEP_BROWN);
        searchButton.addActionListener(e -> searchProducts());
        
        centerPanel.add(new JLabel("Search: "));
        ((JLabel) centerPanel.getComponent(0)).setForeground(WARM_CREAM);
        centerPanel.add(searchField);
        centerPanel.add(searchButton);
        
        // Right side - Cart info and action buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(DEEP_BROWN);
        
        // Back button (initially hidden)
        backButton = new JButton("← Back");
        styleButton(backButton, LIGHT_GRAY, DEEP_BROWN);
        backButton.addActionListener(e -> toggleCartVisibility());
        backButton.setVisible(false);
        
        cartButton = new JButton("Cart");
        styleButton(cartButton, ACCENT_ORANGE, Color.DARK_GRAY);
        cartButton.addActionListener(e -> toggleCartVisibility());
        
        cartCountLabel = new JLabel("(0)");
        cartCountLabel.setFont(priceFont);
        cartCountLabel.setForeground(PRIMARY_GOLD);
        
        // Logout button
        logoutButton = new JButton("Logout");
        styleButton(logoutButton,DEEP_BROWN, DANGER_RED);
        logoutButton.addActionListener(e -> handleLogout());
        
        rightPanel.add(backButton);
        rightPanel.add(cartButton);
        rightPanel.add(cartCountLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(15, 0))); // Spacer
        rightPanel.add(logoutButton);
        
        header.add(leftPanel, BorderLayout.WEST);
        header.add(centerPanel, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Handle logout action
     */
    private void handleLogout() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            // Close current window
            this.dispose();
            
            // Open login page
            SwingUtilities.invokeLater(() -> {
                try {
                    new CafeLoginPage().setVisible(true);
                } catch (Exception e) {
                    // If CafeLoginPage is not available, show a message
                    JOptionPane.showMessageDialog(null,
                        "Login page not found. Please restart the application.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }
            });
        }
    }
    
    /**
     * Create products display panel
     */
    private JPanel createProductsPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(SOFT_WHITE);
        
        // Title
        JLabel titleLabel = new JLabel(" Our Premium Selection");
        titleLabel.setFont(headerFont);
        titleLabel.setForeground(DEEP_BROWN);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        container.add(titleLabel, BorderLayout.NORTH);
        
        // Products grid
        productsGridPanel = new JPanel();
        productsGridPanel.setLayout(new GridLayout(0, 3, 20, 20)); // 3 columns
        productsGridPanel.setBackground(SOFT_WHITE);
        
        productsScrollPane = new JScrollPane(productsGridPanel);
        productsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        productsScrollPane.setBackground(SOFT_WHITE);
        productsScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        container.add(productsScrollPane, BorderLayout.CENTER);
        
        return container;
    }
    
    /**
     * Create cart panel
     */
    private JPanel createCartPanel() {
        JPanel cart = new JPanel(new BorderLayout());
        cart.setPreferredSize(new Dimension(350, 0));
        cart.setBackground(WARM_CREAM);
        cart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_GOLD, 2, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Cart title
        JLabel cartTitle = new JLabel("Your Order");
        cartTitle.setFont(headerFont);
        cartTitle.setForeground(DEEP_BROWN);
        cart.add(cartTitle, BorderLayout.NORTH);
        
        // Cart items list
        cartList = new JList<>(cartModel);
        cartList.setFont(bodyFont);
        cartList.setBackground(SOFT_WHITE);
        cartList.setCellRenderer(new CartItemRenderer());
        cartList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane cartScrollPane = new JScrollPane(cartList);
        cartScrollPane.setPreferredSize(new Dimension(0, 300));
        cartScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        cart.add(cartScrollPane, BorderLayout.CENTER);
        
        // Cart footer with total and buttons
        JPanel cartFooter = createCartFooter();
        cart.add(cartFooter, BorderLayout.SOUTH);
        
        return cart;
    }
    
    /**
     * Create cart footer with total and action buttons
     */
    private JPanel createCartFooter() {
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(WARM_CREAM);
        
        // Total amount
        totalLabel = new JLabel("Total: Rwf 0.00");
        totalLabel.setFont(priceFont);
        totalLabel.setForeground(DEEP_BROWN);
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        
        // Buttons
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        buttonsPanel.setBackground(WARM_CREAM);
        
        checkoutButton = new JButton("Checkout");
        styleButton(checkoutButton, SUCCESS_GREEN, Color.DARK_GRAY);
        checkoutButton.addActionListener(e -> handleCheckout());
        
        clearCartButton = new JButton(" Clear Cart");
        styleButton(clearCartButton, LIGHT_GRAY, DEEP_BROWN);
        clearCartButton.addActionListener(e -> clearCart());
        
        buttonsPanel.add(checkoutButton);
        buttonsPanel.add(clearCartButton);
        
        footer.add(totalLabel);
        footer.add(buttonsPanel);
        
        return footer;
    }
    
    /**
     * Create beautiful product card
     */
    private JPanel createProductCard(ProductDTO product) {
        JPanel card = new ProductCard();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        card.setPreferredSize(new Dimension(280, 320));
        
        // Product image placeholder (you can add actual images)
        JPanel imagePanel = new JPanel();
        imagePanel.setPreferredSize(new Dimension(250, 150));
        imagePanel.setBackground(LIGHT_GRAY);
        imagePanel.setBorder(BorderFactory.createLineBorder(PRIMARY_GOLD, 1, true));
        
        // Create a simple product illustration
        JLabel imageLabel = new JLabel(getProductEmoji(product.getProductName()));
        imageLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imagePanel.add(imageLabel);
        
        // Product info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JLabel nameLabel = new JLabel(product.getProductName());
        nameLabel.setFont(headerFont);
        nameLabel.setForeground(DEEP_BROWN);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel(String.format("Rwf %.2f", product.getPrice().doubleValue()));
        priceLabel.setFont(priceFont);
        priceLabel.setForeground(PRIMARY_GOLD);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel stockLabel = new JLabel(String.format("Stock: %d", product.getQuantity()));
        stockLabel.setFont(bodyFont);
        stockLabel.setForeground(Color.GRAY);
        stockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add to cart button
        JButton addButton = new JButton("+ Add to Cart");
        styleButton(addButton, PRIMARY_GOLD, DEEP_BROWN);
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.addActionListener(e -> addToCart(product));
        
        // Enable/disable based on stock
        if (product.getQuantity() <= 0) {
            addButton.setEnabled(false);
            addButton.setText("Out of Stock");
            stockLabel.setForeground(Color.RED);
        }
        
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        infoPanel.add(priceLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        infoPanel.add(stockLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        infoPanel.add(addButton);
        
        card.add(imagePanel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    /**
     * Get appropriate emoji for product
     */
    private String getProductEmoji(String productName) {
        String name = productName.toLowerCase();
        if (name.contains("coffee") || name.contains("espresso") || name.contains("cappuccino") || name.contains("latte")) {
            return "☕";
        } else if (name.contains("tea")) {
            return "🍵";
        } else if (name.contains("cake") || name.contains("pastry")) {
            return "🍰";
        } else if (name.contains("sandwich")) {
            return "🥪";
        } else if (name.contains("croissant")) {
            return "🥐";
        } else if (name.contains("muffin")) {
            return "🧁";
        } else if (name.contains("juice")) {
            return "🧃";
        } else if (name.contains("water")) {
            return "💧";
        } else {
            return "🍽️";
        }
    }
    
    /**
     * Custom product card with shadow effect
     */
    private class ProductCard extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw shadow
            g2d.setColor(CARD_SHADOW);
            for (int i = 0; i < 5; i++) {
                g2d.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 15 + i, 15 + i);
            }
            
            // Draw card background
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 15, 15);
            
            // Draw border
            g2d.setColor(new Color(0, 0, 0, 30));
            g2d.drawRoundRect(0, 0, getWidth() - 6, getHeight() - 6, 15, 15);
            
            g2d.dispose();
        }
    }
    
    /**
     * Custom cart item renderer
     */
    private class CartItemRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof CartItem) {
                CartItem item = (CartItem) value;
                setText(String.format("<html><b>%s</b><br/>Qty: %d × Rwf %.2f = Rwf %.2f</html>",
                    item.getProduct().getProductName(),
                    item.getQuantity(),
                    item.getProduct().getPrice().doubleValue(),
                    item.getSubtotal().doubleValue()));
            }
            
            setFont(bodyFont);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            
            if (isSelected) {
                setBackground(PRIMARY_GOLD);
                setForeground(DEEP_BROWN);
            } else {
                setBackground(SOFT_WHITE);
                setForeground(DEEP_BROWN);
            }
            
            return this;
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
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
    }
    
    /**
     * Load products from server
     */
    private void loadProducts() {
        SwingUtilities.invokeLater(() -> {
            try {
                Registry registry = LocateRegistry.getRegistry("127.0.0.1", 6000);
                ProductService productService = (ProductService) registry.lookup("product");
                
                allProducts = productService.getAllProductsDTO();
                displayProducts(allProducts);
                
            } catch (Exception e) {
                showError("Failed to load products: " + e.getMessage());
                e.printStackTrace();
                
                // Show sample products for demo
                createSampleProducts();
                displayProducts(allProducts);
            }
        });
    }
    
    /**
     * Create sample products for demo purposes
     */
     private void createSampleProducts() {
        allProducts.clear();
        
        // Fallback demo products - only used when server is unavailable
        ProductDTO coffee1 = new ProductDTO();
        coffee1.setId(1);
        coffee1.setProductName("Demo Espresso (Server Offline)");
        coffee1.setPrice(new BigDecimal("3.50"));
        coffee1.setQuantity(10);
        
        ProductDTO coffee2 = new ProductDTO();
        coffee2.setId(2);
        coffee2.setProductName("Demo Cappuccino (Server Offline)");
        coffee2.setPrice(new BigDecimal("4.25"));
        coffee2.setQuantity(5);
        
        allProducts.add(coffee1);
        allProducts.add(coffee2);
        
        // Show warning that these are demo products
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "⚠️ Server Connection Failed!\n\n" +
                "Showing demo products only.\n" +
                "Please ensure the ProductService server is running on localhost:6000\n" +
                "to see real products added by admin.",
                "Demo Mode",
                JOptionPane.WARNING_MESSAGE);
        });
    }
    
    /**
     * Display products in grid
     */
    private void displayProducts(List<ProductDTO> products) {
        productsGridPanel.removeAll();
        
        for (ProductDTO product : products) {
            JPanel productCard = createProductCard(product);
            productsGridPanel.add(productCard);
        }
        
        // Adjust grid columns based on number of products
        int columns = Math.max(1, Math.min(4, products.size()));
        ((GridLayout) productsGridPanel.getLayout()).setColumns(columns);
        
        productsGridPanel.revalidate();
        productsGridPanel.repaint();
    }
    
    /**
     * Search products
     */
    private void searchProducts() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        if (searchTerm.isEmpty()) {
            displayProducts(allProducts);
            return;
        }
        
        List<ProductDTO> filteredProducts = allProducts.stream()
            .filter(p -> p.getProductName().toLowerCase().contains(searchTerm))
            .collect(java.util.stream.Collectors.toList());
        
        displayProducts(filteredProducts);
        
        if (filteredProducts.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No products found matching: " + searchTerm,
                "Search Results",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Add product to cart
     */
    private void addToCart(ProductDTO product) {
        // Check if product already in cart
        for (CartItem item : cart) {
            if (Objects.equals(item.getProduct().getId(), product.getId())) {
                // Increase quantity
                item.setQuantity(item.getQuantity() + 1);
                updateCartDisplay();
                showSuccess("Added to cart: " + product.getProductName());
                return;
            }
        }
        
        // Add new item to cart
        CartItem newItem = new CartItem(product, 1);
        cart.add(newItem);
        cartModel.addElement(newItem);
        
        updateCartDisplay();
        showSuccess("Added to cart: " + product.getProductName());
    }
    
    /**
     * Update cart display
     */
    private void updateCartDisplay() {
        // Update total
        totalAmount = cart.stream()
            .map(CartItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        totalLabel.setText(String.format("Total: Rwf %.2f", totalAmount.doubleValue()));
        cartCountLabel.setText(String.format("(%d)", cart.size()));
        
        // Update cart list
        cartModel.clear();
        for (CartItem item : cart) {
            cartModel.addElement(item);
        }
        
        checkoutButton.setEnabled(!cart.isEmpty());
        clearCartButton.setEnabled(!cart.isEmpty());
    }
    
    /**
     * Handle checkout
     */
    private void handleCheckout() {
        if (cart.isEmpty()) {
            showError("Your cart is empty!");
            return;
        }
        
        // Show customer details dialog with pre-filled user information
        CustomerDetailsDialog dialog = new CustomerDetailsDialog(this);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            CustomerDetails customerDetails = dialog.getCustomerDetails();
            processOrder(customerDetails);
        }
    }

    /**
     * Process the order with customer details
     */
    private void processOrder(CustomerDetails customerDetails) {
        try {
            // Show progress
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            
            // Create OrderDTO
            OrderDTO orderDTO = new OrderDTO();
            orderDTO.setCustomerName(customerDetails.getName());
            orderDTO.setCustomerEmail(customerDetails.getEmail());
            orderDTO.setCustomerPhone(customerDetails.getPhone());
            orderDTO.setTotalAmount(totalAmount);
            orderDTO.setOrderDate(new java.sql.Timestamp(System.currentTimeMillis()));
            orderDTO.setStatus("PENDING");
            orderDTO.setPaymentStatus("PENDING");
            
            // Set additional details
            orderDTO.setPaymentMethod("CASH"); // Default, you can make this configurable
            orderDTO.setNotes(customerDetails.getNotes());
            
            // Add order items
            for (CartItem cartItem : cart) {
                OrderItemDTO orderItemDTO = new OrderItemDTO();
                
                // Convert int ID to Long (ProductDTO.getId() returns int)
                orderItemDTO.setProductId((long) cartItem.getProduct().getId());
                orderItemDTO.setProductName(cartItem.getProduct().getProductName());
                orderItemDTO.setQuantity(cartItem.getQuantity());
                orderItemDTO.setUnitPrice(cartItem.getProduct().getPrice());
                
                // Calculate total price
                orderItemDTO.setTotalPrice(
                    cartItem.getProduct().getPrice().multiply(new BigDecimal(cartItem.getQuantity()))
                );
                
                orderDTO.addOrderItem(orderItemDTO);
            }
            
            // Connect to OrderService and create order
            Registry registry = LocateRegistry.getRegistry("127.0.0.1", 6000);
            OrderService orderService = (OrderService) registry.lookup("order");
            
            OrderDTO createdOrder = orderService.createOrder(orderDTO);
            
            if (createdOrder != null && createdOrder.getId() != null) {
                // Success
                showSuccess("Order placed successfully!\n" +
                           "Order Number: " + createdOrder.getOrderNumber() + "\n" +
                           "Customer: " + createdOrder.getCustomerName() + "\n" +
                           "Total: Rwf " + String.format("%.2f", createdOrder.getTotalAmount().doubleValue()) + "\n\n" +
                           "Thank you for choosing Coffee Management System!");
                
                clearCart();
            } else {
                showError("Failed to create order. Please try again.");
            }
            
        } catch (RemoteException e) {
            showError("Server connection failed: " + e.getMessage());
            e.printStackTrace();
        } catch (NotBoundException e) {
            showError("OrderService not found on server. Please ensure the server is running.");
            e.printStackTrace();
        } catch (Exception e) {
            showError("Failed to process order: " + e.getMessage());
            e.printStackTrace();
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    /**
     * Customer details class
     */
    private static class CustomerDetails {
        private String name;
        private String email;
        private String phone;
        private String notes;
        
        public CustomerDetails(String name, String email, String phone, String notes) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.notes = notes;
        }
        
        // Getters
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getNotes() { return notes; }
    }

    /**
     * Customer details input dialog
     */
    /**
 * Customer details input dialog - Updated with larger size and text fields
 */
private class CustomerDetailsDialog extends JDialog {
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea notesArea;
    private boolean confirmed = false;
    
    public CustomerDetailsDialog(JFrame parent) {
        super(parent, "Customer Details", true);
        initializeDialog();
    }
    
    private void initializeDialog() {
        setLayout(new BorderLayout());
        // Increased dialog size from 500x400 to 650x550
        setSize(800, 650);
        setLocationRelativeTo(getOwner());
        setResizable(true); // Allow resizing
        
        // Create form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(WARM_CREAM);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30)); // Increased padding
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Increased spacing between components
        gbc.anchor = GridBagConstraints.WEST;
        
        // Title
        JLabel titleLabel = new JLabel("Enter Customer Details");
        titleLabel.setFont(headerFont);
        titleLabel.setForeground(DEEP_BROWN);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0); // Extra space after title
        formPanel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 10, 10, 10); // Reset insets
        
        // Create label font
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        
        // Name field - pre-filled with current user name
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel nameLabel = new JLabel("Name *:");
        nameLabel.setFont(labelFont);
        nameLabel.setForeground(DEEP_BROWN);
        formPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        nameField = new JTextField(currentUserName, 30);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Larger font
        nameField.setPreferredSize(new Dimension(400, 40)); // Increased size
        nameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_GOLD, 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        formPanel.add(nameField, gbc);
        
        // Email field - pre-filled with current user email
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(labelFont);
        emailLabel.setForeground(DEEP_BROWN);
        formPanel.add(emailLabel, gbc);
        gbc.gridx = 1;
        emailField = new JTextField(currentUserEmail, 30);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Larger font
        emailField.setPreferredSize(new Dimension(400, 40)); // Increased size
        emailField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_GOLD, 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        formPanel.add(emailField, gbc);
        
        // Phone field
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setFont(labelFont);
        phoneLabel.setForeground(DEEP_BROWN);
        formPanel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        phoneField = new JTextField(30);
        phoneField.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Larger font
        phoneField.setPreferredSize(new Dimension(400, 40)); // Increased size
        phoneField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_GOLD, 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        formPanel.add(phoneField, gbc);
        
        // Notes field
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel notesLabel = new JLabel("Notes:");
        notesLabel.setFont(labelFont);
        notesLabel.setForeground(DEEP_BROWN);
        formPanel.add(notesLabel, gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 0.3; // Give some weight to expand
        notesArea = new JTextArea(4, 30); // Increased rows from 3 to 4
        notesArea.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Larger font
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setPreferredSize(new Dimension(400, 100)); // Increased height
        notesScroll.setBorder(BorderFactory.createLineBorder(PRIMARY_GOLD, 2));
        formPanel.add(notesScroll, gbc);
        
        // Reset constraints for order summary
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Order summary
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10); // Extra space above summary
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        summaryPanel.setBackground(WARM_CREAM);
        JLabel summaryLabel = new JLabel(String.format("Total: Rwf %.2f (%d items)", 
            totalAmount.doubleValue(), cart.size()));
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Larger font for total
        summaryLabel.setForeground(PRIMARY_GOLD);
        summaryPanel.add(summaryLabel);
        formPanel.add(summaryPanel, gbc);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20)); // Increased spacing
        buttonsPanel.setBackground(WARM_CREAM);
        
        JButton confirmButton = new JButton("Place Order");
        confirmButton.setFont(new Font("Segoe UI", Font.BOLD, 16)); // Larger button font
        confirmButton.setPreferredSize(new Dimension(160, 45)); // Larger buttons
        styleButton(confirmButton,Color.WHITE ,SUCCESS_GREEN);
        confirmButton.addActionListener(e -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 16)); // Larger button font
        cancelButton.setPreferredSize(new Dimension(160, 45)); // Larger buttons
        styleButton(cancelButton, LIGHT_GRAY, DEEP_BROWN);
        cancelButton.addActionListener(e -> dispose());
        
        buttonsPanel.add(confirmButton);
        buttonsPanel.add(cancelButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
        
        // Set default focus
        SwingUtilities.invokeLater(() -> nameField.requestFocusInWindow());
        
        // Add escape key listener to close dialog
        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        // Add enter key listener to confirm dialog (when focus is not on buttons)
        getRootPane().setDefaultButton(confirmButton);
    }
    
    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter customer name.", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return false;
        }
        
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid email address.", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            emailField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public CustomerDetails getCustomerDetails() {
        return new CustomerDetails(
            nameField.getText().trim(),
            emailField.getText().trim(),
            phoneField.getText().trim(),
            notesArea.getText().trim()
        );
    }
}
        
    /**
     * Clear cart
     */
    private void clearCart() {
        cart.clear();
        cartModel.clear();
        updateCartDisplay();
    }
    
    /**
     * Toggle cart visibility
     */
    private void toggleCartVisibility() {
        isCartExpanded = !isCartExpanded;
        cartPanel.setVisible(isCartExpanded);
        
        // Update button visibility
        cartButton.setVisible(!isCartExpanded);
        backButton.setVisible(isCartExpanded);
        
        // Adjust layout
        if (isCartExpanded) {
            // When cart is shown, adjust the products grid to 2 columns for better fit
            ((GridLayout) productsGridPanel.getLayout()).setColumns(2);
        } else {
            // When cart is hidden, use 3 columns for products
            int columns = Math.max(1, Math.min(3, allProducts.size()));
            ((GridLayout) productsGridPanel.getLayout()).setColumns(columns);
        }
        
        contentPanel.revalidate();
        contentPanel.repaint();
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
     * Main method - updated to show usage with user information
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
            // For testing purposes, you can pass user information
            // In real application, this would come from the login process
            if (args.length >= 2) {
                new LandingPage();
            } else {
                new LandingPage();
            }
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
*/

