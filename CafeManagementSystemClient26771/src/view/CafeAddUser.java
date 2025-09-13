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
import java.text.SimpleDateFormat;
import java.util.Date;
import model.UserDTO;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;
import java.rmi.NotBoundException;
import model.User;
import model.UserRole;
import service.UserService;
/**
 *
 * @author JONATHAN
 */
public class CafeAddUser extends javax.swing.JFrame {

    /**
     * Creates new form CafeAddUser
     */
    // Color scheme
    private final Color DARK_BROWN = new Color(59, 29, 17);
    private final Color MEDIUM_BROWN = new Color(97, 63, 45);
    private final Color LIGHT_BROWN = new Color(161, 120, 94);
    private final Color CREAM = new Color(239, 224, 205);
    private final Color ACCENT_GOLD = new Color(214, 174, 101);
    private final Color SOFT_WHITE = new Color(248, 246, 242);
    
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
    private JComboBox<String> roleComboBox;
    private JTextField dateField;
    private JButton addUserButton;
    private JButton backButton;
    
    /**
     * Constructor - initializes the Add User page
     */
    public CafeAddUser() {
        // Set up the frame
        setTitle("Cafe Management - Add User");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1600, 1200);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Load fonts
        initializeFonts();
        
        // Create the UI
        createUI();
        
        // Setup button listeners
        setupButtonListeners();
        
        // Make the frame visible
        setVisible(true);
    }
    
    /**
     * Initialize custom fonts
     */
    private void initializeFonts() {
        titleFont = new Font("Segoe UI", Font.BOLD, 36);
        headerFont = new Font("Segoe UI", Font.BOLD, 18);
        bodyFont = new Font("Segoe UI", Font.PLAIN, 16);
        buttonFont = new Font("Segoe UI", Font.BOLD, 16);
        
        // Fallback if fonts not available
        if (!isFontAvailable("Segoe UI")) {
            titleFont = new Font("SansSerif", Font.BOLD, 36);
            headerFont = new Font("SansSerif", Font.BOLD, 18);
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
        
        // Add form panel
        mainPanel.add(createFormPanel(), BorderLayout.CENTER);
        
        // Add the main panel to the frame
        setContentPane(mainPanel);
    }
    
    /**
     * Creates the header panel with title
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
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 48));
        iconLabel.setForeground(ACCENT_GOLD);
        
        JPanel titleContainer = new JPanel(new BorderLayout());
        titleContainer.setOpaque(false);
        titleContainer.add(iconLabel, BorderLayout.WEST);
        titleContainer.add(titleLabel, BorderLayout.CENTER);
        
        headerPanel.add(titleContainer, BorderLayout.CENTER);
        
        return headerPanel;
    }
    
    /**
     * Creates the form panel with input fields
     */
    private JPanel createFormPanel() {
        JPanel containerPanel = new JPanel(new GridBagLayout());
        containerPanel.setOpaque(false);
        
        // Create the form panel with rounded borders and shadow
        JPanel formPanel = new RoundedPanel(20, new Color(255, 255, 255, 240));
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new EmptyBorder(40, 50, 40, 50));
        formPanel.setPreferredSize(new Dimension(800, 700));
        
        // Add form title
        JLabel formTitle = new JLabel("Add New User");
        formTitle.setFont(headerFont);
        formTitle.setForeground(DARK_BROWN);
        formTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Create user account for system access");
        subtitle.setFont(bodyFont);
        subtitle.setForeground(MEDIUM_BROWN);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Create form fields
        JLabel nameLabel = createFieldLabel("FULL NAME");
        nameField = createStyledTextField();
        
        JLabel emailLabel = createFieldLabel("EMAIL");
        emailField = createStyledTextField();
        
        JLabel passwordLabel = createFieldLabel("PASSWORD");
        passwordField = createStyledPasswordField();
        
        JLabel roleLabel = createFieldLabel("ROLE");
        roleComboBox = createStyledComboBox();
        
        JLabel dateLabel = createFieldLabel("DATE");
        dateField = createStyledTextField();
        dateField.setText(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
        dateField.setEditable(false);
        dateField.setBackground(new Color(245, 245, 245));
        dateField.setFocusable(false);
        
        // Create buttons
        addUserButton = createStyledButton("ADD USER", LIGHT_BROWN, DARK_BROWN );
        backButton = createStyledButton("BACK", LIGHT_BROWN, DARK_BROWN);
        
        // Add components to form with spacing
        formPanel.add(formTitle);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(subtitle);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        formPanel.add(nameLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(nameField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        formPanel.add(emailLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(emailField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        formPanel.add(passwordLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(passwordField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        formPanel.add(roleLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(roleComboBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        formPanel.add(dateLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        formPanel.add(dateField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addUserButton);
        buttonPanel.add(backButton);
        
        formPanel.add(buttonPanel);
        
        containerPanel.add(formPanel);
        
        return containerPanel;
    }
    
    /**
     * Setup button listeners - ONLY ONE PLACE FOR LISTENERS
     */
    private void setupButtonListeners() {
        addUserButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddUser();
            }
        });
        
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleBack();
            }
        });
    }
    
    /**
     * Handle Add User button click
     */
    /**
 * Handle Add User button click - CLEANED UP VERSION
 */
/**
 * Handle Add User button click - CLEANED UP VERSION
 */
    private void handleAddUser() {
        try {
            // Validate form fields first
            if (nameField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() ||
                new String(passwordField.getPassword()).trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Please fill all required fields (Name, Email, Password)",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Validate email format
            String email = emailField.getText().trim();
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Validate password length
            String password = new String(passwordField.getPassword());
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(
                    this,
                    "Password must be at least 6 characters long",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Create Registry and lookup the service
            Registry theRegistry = LocateRegistry.getRegistry("127.0.0.1", 6000);
            UserService service = (UserService) theRegistry.lookup("user");

            // Check if email is already in use
            if (service.isEmailTaken(email)) {
                JOptionPane.showMessageDialog(
                    this, 
                    "Email address is already in use",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Debug logging
            System.out.println("=== Client Creating UserDTO ===");
            System.out.println("Name: '" + nameField.getText().trim() + "'");
            System.out.println("Email: '" + email + "'");

            // Create UserDTO object with required fields
            UserDTO theUser = new UserDTO();
            theUser.setName(nameField.getText().trim());
            theUser.setEmail(email);
            theUser.setPassword(password);

            // Get role from combo box and set it
            String selectedRole = null;
            if (roleComboBox != null && roleComboBox.getSelectedItem() != null) {
                selectedRole = roleComboBox.getSelectedItem().toString();
            }

            // Set the role - map to existing server enum values
            if (selectedRole != null) {
                UserRole roleEnum = null;

                // Map to enum values that exist on your current server
                switch (selectedRole) {
                    case "Manager":
                        // Map Manager to ADMIN (since MANAGER doesn't exist on server)
                        try {
                            roleEnum = UserRole.valueOf("ADMIN");
                            System.out.println("Setting role: Manager -> ADMIN");
                        } catch (IllegalArgumentException e) {
                            roleEnum = UserRole.valueOf("USER");
                            System.out.println("ADMIN not found, using USER");
                        }
                        break;

                    case "Client":
                        // Map Client to USER (since CLIENT doesn't exist on server)
                        roleEnum = UserRole.valueOf("USER");
                        System.out.println("Setting role: Client -> USER");
                        break;

                    default:
                        roleEnum = UserRole.valueOf("USER");
                        System.out.println("Default role: USER");
                        break;
                }

                theUser.setRole(roleEnum);
                System.out.println("Final role set: " + roleEnum);
            } else {
                // No role selected, use default
                theUser.setRole(UserRole.USER);
                System.out.println("No role selected, using default: USER");
            }

            theUser.setDate(new java.sql.Timestamp(System.currentTimeMillis()));

            System.out.println("Complete UserDTO: " + theUser);

            // Save user to database using DTO method
            UserDTO createdUser = service.createUserDTO(theUser);

            if (createdUser != null) {
                JOptionPane.showMessageDialog(
                    this,
                    "User registered successfully!\n" +
                    "Name: " + createdUser.getName() + "\n" +
                    "Email: " + createdUser.getEmail() + "\n" +
                    "Role: " + createdUser.getRole() + "\n" +
                    "Registration Date: " + createdUser.getDate(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );

                // Clear the form
                clearForm();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Failed to register user. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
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
                "User service not available on server",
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
    
    /**
     * Handle back button click
     */
    private void handleBack() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to go back? Any unsaved changes will be lost.",
            "Confirm",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            CafeLoginPage add = new CafeLoginPage();
            add.setVisible(true);
            dispose();
            // You can open your main dashboard here
            // new MainDashboard().setVisible(true);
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
     * Clear all input fields
     */
    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        if (roleComboBox != null) {
            roleComboBox.setSelectedIndex(0);
        }
        nameField.requestFocus();
    }
    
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
            new EmptyBorder(12, 15, 12, 15)
        ));
        textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        textField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add focus effect
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ACCENT_GOLD, 2, true),
                    new EmptyBorder(12, 15, 12, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(LIGHT_BROWN, 2, true),
                    new EmptyBorder(12, 15, 12, 15)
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
            new EmptyBorder(12, 15, 12, 15)
        ));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add focus effect
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ACCENT_GOLD, 2, true),
                    new EmptyBorder(12, 15, 12, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(LIGHT_BROWN, 2, true),
                    new EmptyBorder(12, 15, 12, 15)
                ));
            }
        });
        
        return passwordField;
    }
    
    /**
     * Creates a styled combo box
     */
    private JComboBox<String> createStyledComboBox() {
        // Use the UserRole enum values for the combo box
        String[] roles = {"Manager", "Client"};
        
        JComboBox<String> comboBox = new JComboBox<>(roles);
        comboBox.setFont(bodyFont);
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(LIGHT_BROWN, 2, true),
            new EmptyBorder(8, 15, 8, 15)
        ));
        comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        comboBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        return comboBox;
    }
    
    /**
     * Creates a styled button
     */
    private JButton createStyledButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(buttonFont);
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(150, 45));
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(bgColor.darker(), 1, true),
            new EmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
                button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(bgColor.darker().darker(), 1, true),
                    new EmptyBorder(10, 20, 10, 20)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(bgColor.darker(), 1, true),
                    new EmptyBorder(10, 20, 10, 20)
                ));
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
            g2d.setColor(new Color(0, 0, 0, 50));
            for (int i = 0; i < 8; i++) {
                g2d.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, cornerRadius + i, cornerRadius + i);
            }

            // Draw background
            g2d.setColor(backgroundColor);
            g2d.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, cornerRadius, cornerRadius);
            
            // Draw subtle border
            g2d.setColor(new Color(0, 0, 0, 30));
            g2d.drawRoundRect(0, 0, getWidth() - 9, getHeight() - 9, cornerRadius, cornerRadius);
            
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
            // Create a gradient background with coffee elements
            backgroundImage = createCoffeeBackgroundImage(800, 700);
        }
        
        private Image createCoffeeBackgroundImage(int width, int height) {
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();
            
            // Create gradient background
            GradientPaint gradient = new GradientPaint(
                0, 0, new Color(239, 224, 205),
                0, height, new Color(214, 174, 101)
            );
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, width, height);
            
            // Add subtle texture
            g2d.setColor(new Color(0, 0, 0, 10));
            for (int i = 0; i < 200; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 1 + (int) (Math.random() * 3);
                g2d.fillOval(x, y, size, size);
            }
            
            // Add decorative coffee beans
            drawCoffeeBeans(g2d, width, height, 30);
            
            // Add decorative elements in corners
            drawDecorativeElements(g2d, width, height);
            
            g2d.dispose();
            return image;
        }
        
        private void drawCoffeeBeans(Graphics2D g2d, int width, int height, int count) {
            g2d.setColor(new Color(59, 29, 17, 100));
            
            for (int i = 0; i < count; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 8 + (int) (Math.random() * 12);
                
                // Draw bean shape
                g2d.fillOval(x, y, size, size * 2);
                
                // Add center line
                g2d.setColor(new Color(97, 63, 45, 120));
                g2d.drawLine(x + size/2, y + size/2, x + size/2, y + size);
                g2d.setColor(new Color(59, 29, 17, 100));
            }
        }
        
        private void drawDecorativeElements(Graphics2D g2d, int width, int height) {
            // Draw decorative swirls in corners
            g2d.setColor(new Color(255, 255, 255, 80));
            g2d.setStroke(new BasicStroke(3f));
            
            // Top left swirl
            g2d.drawArc(20, 20, 100, 100, 0, 180);
            g2d.drawArc(40, 40, 60, 60, 180, 180);
            
            // Bottom right swirl
            g2d.drawArc(width - 120, height - 120, 100, 100, 180, 180);
            g2d.drawArc(width - 100, height - 100, 60, 60, 0, 180);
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

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
