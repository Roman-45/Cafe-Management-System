/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;


import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.NotBoundException;
import model.User;
import model.UserDTO;
import model.UserRole;
import service.UserService;
import session.UserSession;
// Import your existing model and service classes
import model.User;
import model.UserRole;
import service.UserService;

// Import session management classes
import session.UserSession;
/**
 *
 * @author JONATHAN
 */
public class CafeLoginPage extends javax.swing.JFrame {
    // Custom colors for coffee theme
    private final Color DARK_BROWN = new Color(59, 29, 17);
    private final Color MEDIUM_BROWN = new Color(97, 63, 45);
    private final Color LIGHT_BROWN = new Color(161, 120, 94);
    private final Color CREAM = new Color(239, 224, 205);
    private final Color ACCENT_GOLD = new Color(222, 174, 101);
    private final Color SOFT_WHITE = new Color(248, 246, 242);
    
    // Font settings
    private Font titleFont;
    private Font headerFont;
    private Font bodyFont;
    private Font buttonFont;
    
    // UI Components
    private JPanel mainPanel;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton signUpButton;
    private JCheckBox rememberMeCheckBox;
    private JLabel statusLabel;
    
    /**
     * Constructor - initializes the login page
     */
    public CafeLoginPage() {
        // Set up the frame
        setTitle("Cafe Management - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 1000);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Load fonts
        initializeFonts();
        
        // Create the UI
        createUI();
        
        // Setup button listeners
        setupButtonListeners();
        setupButtonListener();
        
        // Make the frame visible
        setVisible(true);
    }
    
    /**
     * Initialize custom fonts
     */
    private void initializeFonts() {
        titleFont = new Font("Segoe UI", Font.BOLD, 42);
        headerFont = new Font("Segoe UI", Font.BOLD, 24);
        bodyFont = new Font("Segoe UI", Font.PLAIN, 16);
        buttonFont = new Font("Segoe UI", Font.BOLD, 16);
        
        // Fallback if fonts not available
        if (!isFontAvailable("Segoe UI")) {
            titleFont = new Font("SansSerif", Font.BOLD, 42);
            headerFont = new Font("SansSerif", Font.BOLD, 24);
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
     * Create the user interface
     */
    private void createUI() {
        // Create the main panel with background
        mainPanel = new CoffeeBackgroundPanel();
        mainPanel.setLayout(new BorderLayout());
        
        // Add header panel
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        
        // Add login form panel
        mainPanel.add(createLoginFormPanel(), BorderLayout.CENTER);
        
        // Add the main panel to the frame
        setContentPane(mainPanel);
    }
    
    /**
     * Creates the header panel with title and logo
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(new Color(59, 29, 17, 200)); // Semi-transparent dark brown
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        
        // Create title label
        JLabel titleLabel = new JLabel("CAFE MANAGEMENT SYSTEM");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Add coffee cup icon
        JLabel iconLabel = new JLabel("☕");
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 52));
        iconLabel.setForeground(ACCENT_GOLD);
        
        JPanel titleContainer = new JPanel(new BorderLayout());
        titleContainer.setOpaque(false);
        titleContainer.add(iconLabel, BorderLayout.WEST);
        titleContainer.add(titleLabel, BorderLayout.CENTER);
        
        headerPanel.add(titleContainer, BorderLayout.CENTER);
        
        return headerPanel;
    }
    
    /**
     * Creates the login form panel
     */
    private JPanel createLoginFormPanel() {
        JPanel containerPanel = new JPanel(new GridBagLayout());
        containerPanel.setOpaque(false);
        
        // Create the login form with rounded borders and shadow
        JPanel loginFormPanel = new RoundedPanel(20, new Color(255, 255, 255, 245));
        loginFormPanel.setLayout(new BoxLayout(loginFormPanel, BoxLayout.Y_AXIS));
        loginFormPanel.setBorder(new EmptyBorder(50, 60, 50, 60));
        loginFormPanel.setPreferredSize(new Dimension(500, 600));
        
        // Welcome header
        JLabel welcomeLabel = new JLabel("Welcome Back!");
        welcomeLabel.setFont(headerFont);
        welcomeLabel.setForeground(DARK_BROWN);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Sign in to your account");
        subtitleLabel.setFont(bodyFont);
        subtitleLabel.setForeground(MEDIUM_BROWN);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Email field
        JLabel emailLabel = createFieldLabel("EMAIL ADDRESS");
        emailField = createStyledTextField();
        emailField.setToolTipText("Enter your registered email address");
        
        // Password field
        JLabel passwordLabel = createFieldLabel("PASSWORD");
        passwordField = createStyledPasswordField();
        passwordField.setToolTipText("Enter your password");
        
        // Remember me checkbox
        rememberMeCheckBox = new JCheckBox("Remember me");
        rememberMeCheckBox.setFont(bodyFont);
        rememberMeCheckBox.setForeground(MEDIUM_BROWN);
        rememberMeCheckBox.setOpaque(false);
        rememberMeCheckBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Status label for showing login progress/errors
        statusLabel = new JLabel(" ");
        statusLabel.setFont(bodyFont);
        statusLabel.setForeground(Color.RED);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Login button
        loginButton = createStyledButton("SIGN IN", LIGHT_BROWN, DARK_BROWN);
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        // Sign up button
        signUpButton = createStyledButton("CREATE ACCOUNT", LIGHT_BROWN, DARK_BROWN);
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signUpButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        // Forgot password link
        JButton forgotPasswordButton = new JButton("");
        forgotPasswordButton.setFont(bodyFont);
        forgotPasswordButton.setForeground(ACCENT_GOLD);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setFocusPainted(false);
        forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add components to form with spacing
        loginFormPanel.add(welcomeLabel);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        loginFormPanel.add(subtitleLabel);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        loginFormPanel.add(emailLabel);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        loginFormPanel.add(emailField);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        loginFormPanel.add(passwordLabel);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        loginFormPanel.add(passwordField);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        loginFormPanel.add(rememberMeCheckBox);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        loginFormPanel.add(statusLabel);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        loginFormPanel.add(loginButton);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        loginFormPanel.add(signUpButton);
        loginFormPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        loginFormPanel.add(forgotPasswordButton);
        
        containerPanel.add(loginFormPanel);
        
        return containerPanel;
    }
    
    /**
     * Setup button listeners
     */
    private void setupButtonListener() {
        signUpButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                CafeAddUser add = new CafeAddUser();
                add.setVisible(true);
                dispose();
            }
        });
        
        
        
        // Enter key for login
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
        
        emailField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    passwordField.requestFocus();
                }
            }
        });
    }
    private void setupButtonListeners() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        
        
        
        // Enter key for login
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
        
        emailField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    passwordField.requestFocus();
                }
            }
        });
    }
    
    /**
     * Performs user authentication and role-based navigation
     */
    private void performLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // Validate input
        if (email.isEmpty() || password.isEmpty()) {
            showStatusMessage("Please enter both email and password", Color.RED);
            return;
        }
        
        // Validate email format
        if (!isValidEmail(email)) {
            showStatusMessage("Please enter a valid email address", Color.RED);
            return;
        }
        
        // Show loading status
        showStatusMessage("Authenticating...", Color.BLUE);
        setLoginInProgress(true);
        
        // Perform authentication in background thread
        SwingWorker<UserDTO, Void> loginWorker = new SwingWorker<UserDTO, Void>() {
            @Override
            protected UserDTO doInBackground() throws Exception {
                try {
                    // Connect to RMI registry
                    Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
                    UserService userService = (UserService) theRegistry.lookup("user");
                    
                    // Authenticate user using DTO method
                    UserDTO authenticatedUser = userService.loginDTO(email, password);
                    
                    return authenticatedUser;
                    
                } catch (RemoteException | NotBoundException e) {
                    throw new Exception("Server connection error: " + e.getMessage(), e);
                } catch (Exception e) {
                    throw new Exception("Authentication failed: " + e.getMessage(), e);
                }
            }
            
            @Override
            protected void done() {
                setLoginInProgress(false);
                
                try {
                    UserDTO userDTO = get();
                    
                    if (userDTO != null) {
                        // Convert DTO to User for session
                        User user = convertDTOToUser(userDTO);
                        
                        // Authentication successful - start session
                        UserSession.getInstance().startSession(user);
                        showStatusMessage("Login successful! Redirecting...", new Color(0, 150, 0));
                        
                        // Navigate based on user role
                        navigateBasedOnRole(user);
                        
                    } else {
                        // Authentication failed
                        showStatusMessage("Invalid email or password", Color.RED);
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                    
                } catch (Exception e) {
                    // Handle exceptions
                    String errorMessage = e.getCause() != null ? 
                        e.getCause().getMessage() : e.getMessage();
                    
                    if (errorMessage.contains("Server connection error")) {
                        showStatusMessage("Cannot connect to server. Please try again.", Color.RED);
                    } else {
                        showStatusMessage("Login failed. Please check your credentials.", Color.RED);
                    }
                    
                    passwordField.setText("");
                    passwordField.requestFocus();
                    e.printStackTrace();
                }
            }
        };
        
        loginWorker.execute();
    }
    
    /**
     * Convert UserDTO to User for session management
     */
    private User convertDTOToUser(UserDTO dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setRole(dto.getRole());
        user.setDate(dto.getDate());
        // Note: Don't set products collection to avoid Hibernate issues
        return user;
    }
    
    /**
     * Navigate to appropriate dashboard based on user role
     */
    private void navigateBasedOnRole(User user) {
        try {
            UserRole userRole = user.getRole();
            UserSession session = UserSession.getInstance();
            
            // Add delay for better user experience
            Timer timer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    try {
                        // Use session methods to determine navigation
                        String destination = session.getNavigationDestination();
                        
                        if (session.isAdmin()) {
                            // Navigate to Admin Dashboard
                            showStatusMessage("Welcome Admin! Opening dashboard...", new Color(0, 150, 0));
                            
                            
                            SwingUtilities.invokeLater(() -> {
                                try {
                                    // Uncomment when you have the admin dashboard class
                                    
                                    //☕☕☕☕☕☕☕☕☕☕😊😊😊😂🎈🎈This is where we are navigationg the pages
                                     OrderDashboard adminDashboard = new OrderDashboard();
                                     adminDashboard.setVisible(true);
                                    
                                    // For now, show a message
//                                    JOptionPane.showMessageDialog(
//                                        null,
//                                        "Welcome " + session.getCurrentUserName() + "!\n" +
//                                        "Role: Administrator\n" +
//                                        "Email: " + session.getCurrentUserEmail() + "\n" +
//                                        "Session ID: " + session.getSessionId() + "\n\n" +
//                                        "Admin Dashboard will open here.\n" +
//                                        "Navigation Destination: " + destination,
//                                        "Admin Login Successful",
//                                        JOptionPane.INFORMATION_MESSAGE
//                                    );
                                    
                                    dispose();
//                                    
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                    showStatusMessage("Error opening admin dashboard", Color.RED);
                                }
                            });
                            
                        } else if (session.isManager()) {
                            // Navigate to Manager Dashboard  
                            showStatusMessage("Welcome Manager! Opening dashboard...", new Color(0, 150, 0));
                            
                            SwingUtilities.invokeLater(() -> {
                                try {
                                    OrderDashboard client = new OrderDashboard();
                                    client.setVisible(true);
//                                    JOptionPane.showMessageDialog(
//                                        null,
//                                        "Welcome " + session.getCurrentUserName() + "!\n" +
//                                        "Role: Manager\n" +
//                                        "Email: " + session.getCurrentUserEmail() + "\n" +
//                                        "Session ID: " + session.getSessionId() + "\n\n" +
//                                        "Manager Dashboard will open here.\n" +
//                                        "Navigation Destination: " + destination,
//                                        "Manager Login Successful",
//                                        JOptionPane.INFORMATION_MESSAGE
//                                    );
                                    
                                    dispose();
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                    showStatusMessage("Error opening manager dashboard", Color.RED);
                                }
                            });
                            
                        } else {
                            // Navigate to Client Dashboard (USER role)
                            showStatusMessage("Welcome! Opening your dashboard...", new Color(0, 150, 0));
                            
                            SwingUtilities.invokeLater(() -> {
                                try {
                                    // Uncomment when you have the client dashboard class
                                     CafeClientDashboard clientDashboard = new CafeClientDashboard();
                                     clientDashboard.setVisible(true);
                                    
                                    // For now, show a message
//                                    JOptionPane.showMessageDialog(
//                                        null,
//                                        "Welcome " + session.getCurrentUserName() + "!\n" +
//                                        "Role: " + session.getRoleDisplayName() + "\n" +
//                                        "Email: " + session.getCurrentUserEmail() + "\n" +
//                                        "Session ID: " + session.getSessionId() + "\n\n" +
//                                        "Client Dashboard will open here.\n" +
//                                        "Navigation Destination: " + destination,
//                                        "User Login Successful",
//                                        JOptionPane.INFORMATION_MESSAGE
//                                    );

                                    
                                    dispose();
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                    showStatusMessage("Error opening client dashboard", Color.RED);
                                }
                            });
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showStatusMessage("Error during navigation", Color.RED);
                    }
                }
            });
            
            timer.setRepeats(false);
            timer.start();
            
        } catch (Exception e) {
            e.printStackTrace();
            showStatusMessage("Error determining user role", Color.RED);
        }
    }
    
    /**
     * Show status message to user
     */
    private void showStatusMessage(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }
    
    /**
     * Set UI state during login process
     */
    private void setLoginInProgress(boolean inProgress) {
        emailField.setEnabled(!inProgress);
        passwordField.setEnabled(!inProgress);
        loginButton.setEnabled(!inProgress);
        signUpButton.setEnabled(!inProgress);
        
        if (inProgress) {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            loginButton.setText("SIGNING IN...");
        } else {
            setCursor(Cursor.getDefaultCursor());
            loginButton.setText("SIGN IN");
        }
    }
    
    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
    
    /**
     * Opens the sign up page
     */
   
    
    /**
     * Creates a styled field label
     */
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(bodyFont.deriveFont(Font.BOLD));
        label.setForeground(DARK_BROWN);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }
    
    /**
     * Creates a styled text field
     */
    private JTextField createStyledTextField() {
        JTextField textField = new JTextField();
        textField.setFont(bodyFont);
        textField.setBackground(Color.WHITE);
        textField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(LIGHT_BROWN, 2, true),
            new EmptyBorder(15, 18, 15, 18)
        ));
        textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        textField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add focus effect
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ACCENT_GOLD, 2, true),
                    new EmptyBorder(15, 18, 15, 18)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(LIGHT_BROWN, 2, true),
                    new EmptyBorder(15, 18, 15, 18)
                ));
            }
        });
        
        return textField;
    }
    
    /**
     * Creates a styled password field
     */
    private JPasswordField createStyledPasswordField() {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(bodyFont);
        passwordField.setBackground(Color.WHITE);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(LIGHT_BROWN, 2, true),
            new EmptyBorder(15, 18, 15, 18)
        ));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add focus effect
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ACCENT_GOLD, 2, true),
                    new EmptyBorder(15, 18, 15, 18)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(LIGHT_BROWN, 2, true),
                    new EmptyBorder(15, 18, 15, 18)
                ));
            }
        });
        
        return passwordField;
    }
    
    /**
     * Creates a styled button
     */
    private JButton createStyledButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(buttonFont);
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(200, 50));
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(bgColor.darker(), 1, true),
            new EmptyBorder(12, 25, 12, 25)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor.darker());
                    button.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(bgColor.darker().darker(), 1, true),
                        new EmptyBorder(12, 25, 12, 25)
                    ));
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(bgColor);
                    button.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(bgColor.darker(), 1, true),
                        new EmptyBorder(12, 25, 12, 25)
                    ));
                }
            }
        });
        
        return button;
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
            g2d.setColor(new Color(0, 0, 0, 60));
            for (int i = 0; i < 10; i++) {
                g2d.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, cornerRadius + i, cornerRadius + i);
            }

            // Draw background
            g2d.setColor(backgroundColor);
            g2d.fillRoundRect(0, 0, getWidth() - 10, getHeight() - 10, cornerRadius, cornerRadius);
            
            // Draw subtle border
            g2d.setColor(new Color(0, 0, 0, 40));
            g2d.drawRoundRect(0, 0, getWidth() - 11, getHeight() - 11, cornerRadius, cornerRadius);
            
            g2d.dispose();
        }
    }
    
    /**
     * Custom panel for coffee background
     */
    private class CoffeeBackgroundPanel extends JPanel {
        private Image backgroundImage;
        
        public CoffeeBackgroundPanel() {
            setOpaque(false);
            loadBackgroundImage();
        }
        
        private void loadBackgroundImage() {
            backgroundImage = createCoffeeBackgroundImage(1000, 800);
        }
        
        private Image createCoffeeBackgroundImage(int width, int height) {
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();
            
            // Create gradient background
            GradientPaint gradient = new GradientPaint(
                0, 0, new Color(239, 224, 205),
                0, height, new Color(161, 120, 94)
            );
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, width, height);
            
            // Add subtle texture
            g2d.setColor(new Color(0, 0, 0, 15));
            for (int i = 0; i < 300; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 1 + (int) (Math.random() * 4);
                g2d.fillOval(x, y, size, size);
            }
            
            // Add decorative coffee beans
            drawCoffeeBeans(g2d, width, height, 40);
            
            // Add decorative elements
            drawDecorativeElements(g2d, width, height);
            
            g2d.dispose();
            return image;
        }
        
        private void drawCoffeeBeans(Graphics2D g2d, int width, int height, int count) {
            g2d.setColor(new Color(59, 29, 17, 120));
            
            for (int i = 0; i < count; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 10 + (int) (Math.random() * 15);
                
                // Draw bean shape
                g2d.fillOval(x, y, size, size * 2);
                
                // Add center line
                g2d.setColor(new Color(97, 63, 45, 140));
                g2d.drawLine(x + size/2, y + size/2, x + size/2, y + size + size/2);
                g2d.setColor(new Color(59, 29, 17, 120));
            }
        }
        
        private void drawDecorativeElements(Graphics2D g2d, int width, int height) {
            // Draw decorative swirls
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.setStroke(new BasicStroke(4f));
            
            // Top left swirl
            g2d.drawArc(30, 30, 120, 120, 0, 180);
            g2d.drawArc(50, 50, 80, 80, 180, 180);
            
            // Bottom right swirl
            g2d.drawArc(width - 150, height - 150, 120, 120, 180, 180);
            g2d.drawArc(width - 130, height - 130, 80, 80, 0, 180);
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
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
