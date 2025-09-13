/*
 * Enhanced CafeAddAdmin with Coffee Theme and Back Button Navigation
 */
package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Date;
import model.AdminDTO;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.rmi.NotBoundException;
import service.AdminService;

/**
 * Enhanced CafeAddAdmin with attractive coffee theme and navigation
 * @author JONATHAN
 */
public class CafeAddAdmin extends javax.swing.JFrame {

    // Enhanced Coffee Color Palette
    private final Color DARK_BROWN = new Color(59, 29, 17);
    private final Color MEDIUM_BROWN = new Color(97, 63, 45);
    private final Color LIGHT_BROWN = new Color(161, 120, 94);
    private final Color CREAM = new Color(239, 224, 205);
    private final Color ACCENT_GOLD = new Color(214, 174, 101);
    private final Color SOFT_WHITE = new Color(248, 246, 242);
    private final Color COFFEE_RED = new Color(139, 69, 19);
    private final Color ESPRESSO_BLACK = new Color(33, 21, 14);
    private final Color LATTE_CREAM = new Color(255, 248, 220);
    private final Color SUCCESS_GREEN = new Color(76, 175, 80);
    
    // Font settings
    private Font titleFont;
    private Font headerFont;
    private Font bodyFont;
    private Font buttonFont;
    
    // UI Components
    private JPanel mainPanel;
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField dateField;
    private JButton addAdminButton;
    private JButton backButton;
    private JLabel coffeeIconLabel;
    
    /**
     * Constructor - initializes the enhanced Add Admin page
     * Should only be called from proper navigation flow
     */
    public CafeAddAdmin() {
        initializeAddAdminPage();
    }
    
    /**
     * Constructor with navigation verification
     * @param fromNavigation - true if called from proper navigation flow
     */
    public CafeAddAdmin(boolean fromNavigation) {
        if (fromNavigation) {
            initializeAddAdminPage();
        } else {
            // Redirect to landing page if accessed directly
            redirectToLandingPage();
        }
    }
    
    /**
     * Initialize the Add Admin page (extracted from original constructor)
     */
    private void initializeAddAdminPage() {
        // Set up the frame
        setTitle("☕ Cafe Management - Add Administrator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 950);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Load fonts
        initializeFonts();
        
        // Create the enhanced UI
        createEnhancedUI();
        
        // Make the frame visible
        setVisible(true);
    }
    
    /**
     * Redirect to landing page when accessed directly
     */
    private void redirectToLandingPage() {
        // Show a message explaining the redirect
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                null,
                " Welcome to Cafe Management System!\n\n" +
                "=====================================\n"+
                        
                "Please start from the main page to access all features.\n" +
                "Redirecting you to the Landing Page...",
                "Navigation Required",
                JOptionPane.INFORMATION_MESSAGE
            );
            
            // Close this window (it won't be visible anyway)
            this.dispose();
            
            // Open the Landing Page
            try {
                new LandingPage().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Error loading Landing Page: " + e.getMessage(),
                    "Navigation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1); // Exit if can't load landing page
            }
        });
    }
    
    /**
     * Initialize custom fonts with coffee theme
     */
    private void initializeFonts() {
        titleFont = new Font("Segoe UI", Font.BOLD, 42);
        headerFont = new Font("Segoe UI", Font.BOLD, 20);
        bodyFont = new Font("Segoe UI", Font.PLAIN, 16);
        buttonFont = new Font("Segoe UI", Font.BOLD, 16);
        
        // Fallback if fonts not available
        if (!isFontAvailable("Segoe UI")) {
            titleFont = new Font("SansSerif", Font.BOLD, 42);
            headerFont = new Font("SansSerif", Font.BOLD, 20);
            bodyFont = new Font("SansSerif", Font.PLAIN, 16);
            buttonFont = new Font("SansSerif", Font.BOLD, 16);
        }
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
     * Create the enhanced user interface with coffee theme
     */
    private void createEnhancedUI() {
        // Create the main panel with coffee background
        mainPanel = new EnhancedCoffeeBackgroundPanel();
        mainPanel.setLayout(new BorderLayout());
        
        // Add enhanced header panel
        mainPanel.add(createEnhancedHeaderPanel(), BorderLayout.NORTH);
        
        // Add enhanced form panel
        mainPanel.add(createEnhancedFormPanel(), BorderLayout.CENTER);
        
        // Add footer with coffee beans decoration
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);
        
        // Set the main panel to the frame
        setContentPane(mainPanel);
    }
    
    /**
     * Creates the enhanced header panel with coffee elements
     */
    private JPanel createEnhancedHeaderPanel() {
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, ESPRESSO_BLACK,
                    0, getHeight(), DARK_BROWN
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Add steam effect
                drawSteamEffect(g2d, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(0, 120));
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        // Create back button with coffee cup icon
        backButton = createEnhancedBackButton();
        
        // Create title container with coffee decorations
        JPanel titleContainer = new JPanel(new BorderLayout());
        titleContainer.setOpaque(false);
        
        // Coffee icon and title
        JPanel centerContent = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        centerContent.setOpaque(false);
        
        // Multiple coffee icons for decoration
        JLabel leftCoffee = new JLabel("❧");
        leftCoffee.setFont(new Font("Dialog", Font.PLAIN, 52));
        leftCoffee.setForeground(ACCENT_GOLD);
        
        JLabel titleLabel = new JLabel("CAFE MANAGEMENT SYSTEM");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(LATTE_CREAM);
        
        JLabel rightCoffee = new JLabel("❧");
        rightCoffee.setFont(new Font("Dialog", Font.PLAIN, 52));
        rightCoffee.setForeground(ACCENT_GOLD);
        
        centerContent.add(leftCoffee);
        centerContent.add(titleLabel);
        centerContent.add(rightCoffee);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Brewing Excellence, One Admin at a Time");
        subtitleLabel.setFont(bodyFont.deriveFont(Font.ITALIC, 18f));
        subtitleLabel.setForeground(CREAM);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        titleContainer.add(centerContent, BorderLayout.CENTER);
        titleContainer.add(subtitleLabel, BorderLayout.SOUTH);
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleContainer, BorderLayout.CENTER);
        
        return headerPanel;
    }
    
    /**
     * Create enhanced back button with coffee theme
     */
    private JButton createEnhancedBackButton() {
        JButton button = new JButton(" Back to Dashboard");
        button.setFont(buttonFont.deriveFont(18f));
        button.setForeground(MEDIUM_BROWN);
        button.setBackground(LATTE_CREAM);
        button.setPreferredSize(new Dimension(200, 50));
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MEDIUM_BROWN, 2, true),
            new EmptyBorder(10, 15, 10, 15)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Enhanced hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_GOLD);
                button.setForeground(DARK_BROWN);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(DARK_BROWN, 2, true),
                    new EmptyBorder(10, 15, 10, 15)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(MEDIUM_BROWN);
                button.setForeground(DARK_BROWN);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(DARK_BROWN, 2, true),
                    new EmptyBorder(10, 15, 10, 15)
                ));
            }
        });
        
        // Back button navigation to CafeAdminDashboard
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                    CafeAddAdmin.this,
                    "Are you sure you want to go back? ",
                    "Return to Dashboard",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );

                if (choice == JOptionPane.YES_OPTION) {
                    // Close current window and return to Admin Dashboard
                    CafeAddAdmin.this.dispose();
                    
                    SwingUtilities.invokeLater(() -> {
                        try {
                            new CafeAdminDashboard().setVisible(true);
                        } catch (Exception ex) {
                            // If CafeAdminDashboard is not available, show error
                            JOptionPane.showMessageDialog(null,
                                "CafeAdminDashboard not found. Please check if the class exists.\n" +
                                "Error: " + ex.getMessage(),
                                "Navigation Error",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    });
                }
            }
        });
        
        return button;
    }
    
    /**
     * Draw steam effect for coffee theme
     */
    private void drawSteamEffect(Graphics2D g2d, int width, int height) {
        g2d.setColor(new Color(255, 255, 255, 30));
        g2d.setStroke(new BasicStroke(2f));
        
        // Draw wavy steam lines
        for (int i = 0; i < 5; i++) {
            int x = width/2 - 100 + i * 50;
            Path2D steam = new Path2D.Float();
            steam.moveTo(x, height);
            steam.curveTo(x + 10, height - 20, x - 10, height - 40, x + 5, height - 60);
            steam.curveTo(x + 15, height - 80, x - 15, height - 100, x, 0);
            g2d.draw(steam);
        }
    }
    
    /**
     * Creates the enhanced form panel with coffee-themed styling
     */
    private JPanel createEnhancedFormPanel() {
        JPanel containerPanel = new JPanel(new GridBagLayout());
        containerPanel.setOpaque(false);
        
        // Create the enhanced form panel with coffee cup shape influence
        JPanel formPanel = new CoffeeStainedPanel(25, new Color(255, 255, 255, 250));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(45, 60, 45, 60));
        formPanel.setPreferredSize(new Dimension(750, 680));
        
        // Enhanced form title with coffee decoration
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);
        
        JLabel beanLeft = new JLabel("❧");
        beanLeft.setFont(new Font("Dialog", Font.PLAIN, 24));
        beanLeft.setForeground(COFFEE_RED);
        
        JLabel formTitle = new JLabel("Add New Administrator");
        formTitle.setFont(headerFont.deriveFont(24f));
        formTitle.setForeground(ESPRESSO_BLACK);
        
        JLabel beanRight = new JLabel("❧");
        beanRight.setFont(new Font("Dialog", Font.PLAIN, 24));
        beanRight.setForeground(COFFEE_RED);
        
        titlePanel.add(beanLeft);
        titlePanel.add(formTitle);
        titlePanel.add(beanRight);
        
        JLabel subtitle = new JLabel("Brew a new admin account for system access");
        subtitle.setFont(bodyFont.deriveFont(Font.ITALIC, 16f));
        subtitle.setForeground(MEDIUM_BROWN);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Create enhanced form fields
        JLabel nameLabel = createEnhancedFieldLabel("FULL NAME");
        nameField = createEnhancedTextField("Enter administrator's full name");
        
        JLabel emailLabel = createEnhancedFieldLabel(" EMAIL ADDRESS");
        emailField = createEnhancedTextField("admin@cafesystem.com");
        
        JLabel passwordLabel = createEnhancedFieldLabel(" PASSWORD");
        passwordField = createEnhancedPasswordField("Create a secure password");
        
        JLabel dateLabel = createEnhancedFieldLabel(" REGISTRATION DATE");
        dateField = createEnhancedTextField("Auto-generated");
        dateField.setText(new SimpleDateFormat("MMMM dd, yyyy").format(new Date()));
        dateField.setEditable(false);
        dateField.setBackground(new Color(245, 245, 245));
        dateField.setFocusable(false);
        
        // Create enhanced buttons
        addAdminButton = createEnhancedButton("ADD ADMIN", SUCCESS_GREEN, DARK_BROWN);
        JButton clearButton = createEnhancedButton("CLEAR FORM", LIGHT_BROWN, DARK_BROWN);
        
        // Add button actions
        addAdminButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddAdmin();
            }
        });
        
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
        
        // Add components to form with enhanced spacing
        formPanel.add(titlePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(subtitle);
        formPanel.add(Box.createRigidArea(new Dimension(0, 35)));
        
        formPanel.add(nameLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(nameField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        formPanel.add(emailLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(emailField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        formPanel.add(passwordLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(passwordField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        formPanel.add(dateLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(dateField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 35)));
        
        // Enhanced button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addAdminButton);
        buttonPanel.add(clearButton);
        
        formPanel.add(buttonPanel);
        
        containerPanel.add(formPanel);
        
        return containerPanel;
    }
    
    /**
     * Handle add admin functionality
     */
    private void handleAddAdmin() {
        try {
            // Validate form fields first
            if (nameField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() ||
                new String(passwordField.getPassword()).trim().isEmpty()) {
                
                showEnhancedMessage("Validation Error", 
                    "Please fill all required fields to brew a new admin account!", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Validate email format
            String email = emailField.getText().trim();
            if (!isValidEmail(email)) {
                showEnhancedMessage("Email Error", 
                    "Please enter a valid email address (like admin@cafesystem.com)", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validate password length
            String password = new String(passwordField.getPassword());
            if (password.length() < 6) {
                showEnhancedMessage("Password Error", 
                    "  Password must be at least 6 characters long for security!", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create Registry and lookup the service
            Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
            AdminService service = (AdminService) theRegistry.lookup("admin");
            
            // Check if email is already in use
            if (service.isEmailTaken(email)) {
                showEnhancedMessage("Email Conflict", 
                    " This email address is already brewing in our system!", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Create AdminDTO object with all form data
            AdminDTO theAdmin = new AdminDTO();
            theAdmin.setName(nameField.getText().trim());
            theAdmin.setEmail(email);
            theAdmin.setPassword(password);
            theAdmin.setDate(new java.sql.Timestamp(System.currentTimeMillis()));
            
            // Save admin to database using DTO method
            AdminDTO adminObj = service.createAdminDTO(theAdmin);
            
            if (adminObj != null) {
                showEnhancedMessage("Success!", 
                    "Administrator brewed successfully!\n\n" +
                    "Name: " + adminObj.getName() + "\n" +
                    "Email: " + adminObj.getEmail() + "\n" +
                    "Date: " + new SimpleDateFormat("MMMM dd, yyyy").format(adminObj.getDate()) + "\n\n" +
                    "Welcome to the Cafe Management family!", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear the form
                clearForm();
            } else {
                showEnhancedMessage("Brewing Error", 
                    "❌ Failed to brew administrator account. Please try again!", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (RemoteException rex) {
            showEnhancedMessage("Connection Error", 
                "☁️ Server communication error: " + rex.getMessage(), 
                JOptionPane.ERROR_MESSAGE);
            rex.printStackTrace();
        } catch (NotBoundException nbex) {
            showEnhancedMessage("Service Error", 
                "🔧 Admin service not available on server", 
                JOptionPane.ERROR_MESSAGE);
            nbex.printStackTrace();
        } catch (Exception ex) {
            showEnhancedMessage("Unexpected Error", 
                "⚠️ An unexpected error occurred: " + ex.getMessage(), 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    /**
     * Clear form fields
     */
    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        dateField.setText(new SimpleDateFormat("MMMM dd, yyyy").format(new Date()));
        nameField.requestFocus();
        
        showEnhancedMessage("Form Cleared", 
            "🧹 All fields have been cleared. Ready for new admin brewing!", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Enhanced message dialog
     */
    private void showEnhancedMessage(String title, String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
    
    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
    
    /**
     * Create enhanced field label with coffee theme
     */
    private JLabel createEnhancedFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(bodyFont.deriveFont(Font.BOLD, 16f));
        label.setForeground(ESPRESSO_BLACK);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }
    
    /**
     * Create enhanced text field with coffee styling
     */
    private JTextField createEnhancedTextField(String placeholder) {
        JTextField textField = new JTextField();
        textField.setFont(bodyFont.deriveFont(16f));
        textField.setBackground(LATTE_CREAM);
        textField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MEDIUM_BROWN, 2, true),
            new EmptyBorder(15, 20, 15, 20)
        ));
        textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        textField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add placeholder functionality
        addPlaceholderText(textField, placeholder);
        
        // Enhanced focus effect
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ACCENT_GOLD, 3, true),
                    new EmptyBorder(14, 19, 14, 19)
                ));
                textField.setBackground(Color.WHITE);
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(MEDIUM_BROWN, 2, true),
                    new EmptyBorder(15, 20, 15, 20)
                ));
                textField.setBackground(LATTE_CREAM);
            }
        });
        
        return textField;
    }
    
    /**
     * Create enhanced password field
     */
    private JPasswordField createEnhancedPasswordField(String placeholder) {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(bodyFont.deriveFont(16f));
        passwordField.setBackground(LATTE_CREAM);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(MEDIUM_BROWN, 2, true),
            new EmptyBorder(15, 20, 15, 20)
        ));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Enhanced focus effect
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ACCENT_GOLD, 3, true),
                    new EmptyBorder(14, 19, 14, 19)
                ));
                passwordField.setBackground(Color.WHITE);
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(MEDIUM_BROWN, 2, true),
                    new EmptyBorder(15, 20, 15, 20)
                ));
                passwordField.setBackground(LATTE_CREAM);
            }
        });
        
        return passwordField;
    }
    
    /**
     * Add placeholder text to field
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
    
    /**
     * Create enhanced button with coffee styling
     */
    private JButton createEnhancedButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(buttonFont.deriveFont(16f));
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(200, 50));
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(bgColor.darker(), 2, true),
            new EmptyBorder(12, 25, 12, 25)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Enhanced hover effect with animation
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
                button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ACCENT_GOLD, 3, true),
                    new EmptyBorder(11, 24, 11, 24)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(bgColor.darker(), 2, true),
                    new EmptyBorder(12, 25, 12, 25)
                ));
            }
        });
        
        return button;
    }
    
    /**
     * Create footer panel with coffee bean decoration
     */
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw coffee beans border
                g2d.setColor(MEDIUM_BROWN);
                for (int i = 0; i < getWidth(); i += 40) {
                    drawCoffeeBean(g2d, i, 10, 8);
                }
                
                g2d.dispose();
            }
        };
        
        footerPanel.setOpaque(false);
        footerPanel.setPreferredSize(new Dimension(0, 30));
        
        return footerPanel;
    }
    
    /**
     * Draw a coffee bean shape
     */
    private void drawCoffeeBean(Graphics2D g2d, int x, int y, int size) {
        // Bean body
        g2d.fillOval(x, y, size, size * 2);
        
        // Bean crack
        g2d.setColor(DARK_BROWN);
        g2d.drawLine(x + size/2, y + size/2, x + size/2, y + size + size/2);
        g2d.setColor(MEDIUM_BROWN);
    }
    
    /**
     * Enhanced coffee background panel with more details
     */
    private class EnhancedCoffeeBackgroundPanel extends JPanel {
        private Image backgroundImage;
        
        public EnhancedCoffeeBackgroundPanel() {
            setOpaque(false);
            loadEnhancedBackgroundImage();
        }
        
        private void loadEnhancedBackgroundImage() {
            backgroundImage = createEnhancedCoffeeBackgroundImage(1400, 950);
        }
        
        private Image createEnhancedCoffeeBackgroundImage(int width, int height) {
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Create rich gradient background
            GradientPaint gradient = new GradientPaint(
                0, 0, LATTE_CREAM,
                width, height, CREAM
            );
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, width, height);
            
            // Add coffee stains
            drawCoffeeStains(g2d, width, height, 15);
            
            // Add subtle texture
            addCoffeeTexture(g2d, width, height);
            
            // Add decorative coffee beans
            drawEnhancedCoffeeBeans(g2d, width, height, 50);
            
            // Add corner decorations
            drawCornerDecorations(g2d, width, height);
            
            g2d.dispose();
            return image;
        }
        
        private void drawCoffeeStains(Graphics2D g2d, int width, int height, int count) {
            for (int i = 0; i < count; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 20 + (int) (Math.random() * 60);
                
                // Create coffee stain with transparency
                g2d.setColor(new Color(139, 69, 19, 30));
                g2d.fillOval(x, y, size, size);
                
                // Add inner ring
                g2d.setColor(new Color(160, 82, 45, 20));
                g2d.fillOval(x + size/4, y + size/4, size/2, size/2);
            }
        }
        
        private void addCoffeeTexture(Graphics2D g2d, int width, int height) {
            g2d.setColor(new Color(139, 69, 19, 8));
            for (int i = 0; i < 1000; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 1 + (int) (Math.random() * 2);
                g2d.fillOval(x, y, size, size);
            }
        }
        
        private void drawEnhancedCoffeeBeans(Graphics2D g2d, int width, int height, int count) {
            g2d.setColor(new Color(101, 67, 33, 80));
            
            for (int i = 0; i < count; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 12 + (int) (Math.random() * 20);
                double angle = Math.random() * Math.PI * 2;
                
                // Rotate and draw bean
                AffineTransform oldTransform = g2d.getTransform();
                g2d.rotate(angle, x + size/2, y + size/2);
                
                // Bean body
                g2d.fillOval(x, y, size, size * 2);
                
                // Bean crack
                g2d.setColor(new Color(59, 29, 17, 100));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawLine(x + size/2, y + size/3, x + size/2, y + size + size/3);
                
                g2d.setTransform(oldTransform);
                g2d.setColor(new Color(101, 67, 33, 80));
            }
        }
        
        private void drawCornerDecorations(Graphics2D g2d, int width, int height) {
            // Top left decoration
            drawCoffeeSwirl(g2d, 50, 50, 80, ACCENT_GOLD);
            
            // Top right decoration
            drawCoffeeSwirl(g2d, width - 130, 50, 80, MEDIUM_BROWN);
            
            // Bottom left decoration
            drawCoffeeSwirl(g2d, 50, height - 130, 80, COFFEE_RED);
            
            // Bottom right decoration
            drawCoffeeSwirl(g2d, width - 130, height - 130, 80, DARK_BROWN);
        }
        
        private void drawCoffeeSwirl(Graphics2D g2d, int x, int y, int size, Color color) {
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
            g2d.setStroke(new BasicStroke(4f));
            
            // Draw spiral
            for (int i = 0; i < 3; i++) {
                int radius = size - i * 20;
                g2d.drawArc(x + i * 10, y + i * 10, radius, radius, 0, 270);
            }
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
    
    /**
     * Custom panel with coffee stain effect
     */
    private class CoffeeStainedPanel extends JPanel {
        private int cornerRadius;
        private Color backgroundColor;

        public CoffeeStainedPanel(int radius, Color bgColor) {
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

            // Draw coffee ring stains as shadow
            g2d.setColor(new Color(139, 69, 19, 30));
            for (int i = 0; i < 12; i++) {
                g2d.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 
                                 cornerRadius + i, cornerRadius + i);
            }

            // Draw main background
            g2d.setColor(backgroundColor);
            g2d.fillRoundRect(0, 0, getWidth() - 12, getHeight() - 12, cornerRadius, cornerRadius);
            
            // Draw coffee ring border
            g2d.setColor(new Color(139, 69, 19, 100));
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawRoundRect(1, 1, getWidth() - 14, getHeight() - 14, cornerRadius, cornerRadius);
            
            // Add inner highlight
            g2d.setColor(new Color(255, 255, 255, 150));
            g2d.setStroke(new BasicStroke(1f));
            g2d.drawRoundRect(3, 3, getWidth() - 18, getHeight() - 18, cornerRadius - 2, cornerRadius - 2);
            
            g2d.dispose();
        }
    }
    
    /**
     * Main method - redirects to landing page for proper navigation flow
     */
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch with navigation verification (false = not from proper navigation)
        SwingUtilities.invokeLater(() -> {
            new CafeAddAdmin(false); // This will redirect to LandingPage
        });
    }
    
    /**
     * Static method for proper navigation from other pages
     * Call this method from other pages instead of using the constructor directly
     */
    public static void navigateFromAdminDashboard() {
        SwingUtilities.invokeLater(() -> {
            new CafeAddAdmin(true); // This will show the Add Admin page
        });
    }
    
    /**
     * Static method for navigation from any authorized source
     */
    public static void createFromNavigation() {
        SwingUtilities.invokeLater(() -> {
            new CafeAddAdmin(true);
        });
    }
    
    /**
     * Generated components (NetBeans compatibility)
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

    /**
     * @param args the command line arguments
     */
  
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
                          

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
