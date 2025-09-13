


package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/**
 * This is my coffee Management system
 * @author JONATHAN
 */
public class LandingPage extends javax.swing.JFrame {

    // Modern Coffee Color Palette
    private final Color DARK_ESPRESSO = new Color(33, 21, 14);
    private final Color RICH_BROWN = new Color(59, 29, 17);
    private final Color MEDIUM_BROWN = new Color(97, 63, 45);
    private final Color WARM_BROWN = new Color(139, 69, 19);
    private final Color COFFEE_CREAM = new Color(239, 224, 205);
    private final Color GOLDEN_YELLOW = new Color(255, 215, 0);
    private final Color ACCENT_GOLD = new Color(214, 174, 101);
    private final Color WARM_WHITE = new Color(255, 253, 250);
    
    // Typography
    private Font titleFont;
    private Font headingFont;
    private Font subheadingFont;
    private Font bodyFont;
    private Font buttonFont;
    
    // UI Components
    private JPanel mainPanel;
    private JButton signInBtn;
    private JButton signUpBtn;
    private JButton orderNowBtn;
    
    /**
     * Creates enhanced LandingPage
     */
    public LandingPage() {
        initializeFonts();
        createEnhancedUI();
        setVisible(true);
    }
    
    /**
     * Initialize modern typography
     */
    private void initializeFonts() {
        try {
            titleFont = new Font("Segoe UI", Font.BOLD, 72);
            headingFont = new Font("Segoe UI", Font.BOLD, 48);
            subheadingFont = new Font("Segoe UI", Font.PLAIN, 24);
            bodyFont = new Font("Segoe UI", Font.PLAIN, 18);
            buttonFont = new Font("Segoe UI", Font.BOLD, 18);
        } catch (Exception e) {
            // Fallback fonts
            titleFont = new Font("SansSerif", Font.BOLD, 72);
            headingFont = new Font("SansSerif", Font.BOLD, 48);
            subheadingFont = new Font("SansSerif", Font.PLAIN, 24);
            bodyFont = new Font("SansSerif", Font.PLAIN, 18);
            buttonFont = new Font("SansSerif", Font.BOLD, 18);
        }
    }
    
    /**
     * Create the enhanced user interface
     */
    private void createEnhancedUI() {
        // Setup frame
        setTitle("☕ Cafe Management System - Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Create main container with background image
        mainPanel = new ImageBackgroundPanel();
        mainPanel.setLayout(new BorderLayout());
        
        // Create sections
        JPanel headerPanel = createModernHeader();
        JPanel heroPanel = createHeroSection();
        JPanel contentPanel = createContentSection();
        JPanel footerPanel = createFooterSection();
        
        // Assemble layout
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setOpaque(false);
        centerContainer.add(heroPanel, BorderLayout.CENTER);
        centerContainer.add(contentPanel, BorderLayout.SOUTH);
        
        mainPanel.add(centerContainer, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Background panel with image overlay
     */
    private class ImageBackgroundPanel extends JPanel {
        private Image backgroundImage;
        private BufferedImage overlayImage;
        
        public ImageBackgroundPanel() {
            setOpaque(true);
            loadBackgroundImage();
            createOverlay();
        }
        
        private void loadBackgroundImage() {
            try {
                // Load the image from the image package
                backgroundImage = new ImageIcon(getClass().getResource("/image/one.jpg")).getImage();
                System.out.println("Background image loaded successfully!");
            } catch (Exception e) {
                System.err.println("Could not load background image: " + e.getMessage());
                // Create fallback gradient background
                createFallbackBackground();
            }
        }
        
        private void createFallbackBackground() {
            overlayImage = new BufferedImage(1400, 900, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = overlayImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Rich gradient background as fallback
            GradientPaint gradient = new GradientPaint(
                0, 0, DARK_ESPRESSO,
                1400, 900, RICH_BROWN
            );
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, 1400, 900);
            
            // Add coffee beans pattern
            drawCoffeeBeansPattern(g2d, 1400, 900, 80);
            
            g2d.dispose();
        }
        
        private void createOverlay() {
            overlayImage = new BufferedImage(1400, 900, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = overlayImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Create dark overlay for better text readability
            GradientPaint darkOverlay = new GradientPaint(
                0, 0, new Color(0, 0, 0, 120),      // Darker at top
                0, 900, new Color(59, 29, 17, 80)   // Coffee brown at bottom
            );
            g2d.setPaint(darkOverlay);
            g2d.fillRect(0, 0, 1400, 900);
            
            // Add subtle coffee beans pattern
            drawCoffeeBeansPattern(g2d, 1400, 900, 30);
            
            // Add texture overlay for premium feel
            addTextureOverlay(g2d, 1400, 900);
            
            g2d.dispose();
        }
        
        private void drawCoffeeBeansPattern(Graphics2D g2d, int width, int height, int count) {
            g2d.setColor(new Color(214, 174, 101, 40)); // Golden coffee beans
            
            for (int i = 0; i < count; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 8 + (int) (Math.random() * 15);
                
                // Rotate bean
                AffineTransform oldTransform = g2d.getTransform();
                double angle = Math.random() * Math.PI * 2;
                g2d.rotate(angle, x + size/2, y + size/2);
                
                // Draw bean
                g2d.fillOval(x, y, size, size * 2);
                
                // Bean crack
                g2d.setColor(new Color(139, 69, 19, 60));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawLine(x + size/2, y + size/3, x + size/2, y + size + size/3);
                
                g2d.setTransform(oldTransform);
                g2d.setColor(new Color(214, 174, 101, 40));
            }
        }
        
        private void addTextureOverlay(Graphics2D g2d, int width, int height) {
            // Add subtle sparkle effect
            g2d.setColor(new Color(255, 215, 0, 20)); // Subtle gold sparkles
            for (int i = 0; i < 100; i++) {
                int x = (int) (Math.random() * width);
                int y = (int) (Math.random() * height);
                int size = 1 + (int) (Math.random() * 3);
                g2d.fillOval(x, y, size, size);
            }
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            
            if (backgroundImage != null) {
                // Draw the background image scaled to fit
                g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
            
            if (overlayImage != null) {
                // Draw the overlay for better text readability
                g2d.drawImage(overlayImage, 0, 0, getWidth(), getHeight(), this);
            }
            
            g2d.dispose();
        }
    }
    
    /**
     * Create modern header with navigation
     */
    private JPanel createModernHeader() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient overlay
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(0, 0, 0, 100),
                    0, getHeight(), new Color(0, 0, 0, 20)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        
        header.setLayout(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 80));
        header.setBorder(new EmptyBorder(15, 30, 15, 30));
        header.setOpaque(false);
        
        // Logo and brand
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brandPanel.setOpaque(false);
        
        JLabel coffeeIcon = new JLabel("☕");
        coffeeIcon.setFont(new Font("Dialog", Font.PLAIN, 42));
        coffeeIcon.setForeground(GOLDEN_YELLOW);
        
        JLabel brandName = new JLabel("Cafe Management");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brandName.setForeground(WARM_WHITE);
        brandName.setBorder(new EmptyBorder(0, 15, 0, 0));
        
        brandPanel.add(coffeeIcon);
        brandPanel.add(brandName);
        
        // Navigation buttons
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        navPanel.setOpaque(false);
        
        signInBtn = createModernButton("Sign In", ACCENT_GOLD, DARK_ESPRESSO, false);
        signUpBtn = createModernButton("Sign Up", new Color(0, 0, 0, 0), WARM_WHITE, true);
        
        // Button actions
        signInBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navigateToLogin();
            }
        });
        
        signUpBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navigateToSignUp();
            }
        });
        
        navPanel.add(signInBtn);
        navPanel.add(signUpBtn);
        
        header.add(brandPanel, BorderLayout.WEST);
        header.add(navPanel, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Create stunning hero section
     */
    private JPanel createHeroSection() {
        JPanel hero = new JPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setOpaque(false);
        hero.setBorder(new EmptyBorder(80, 60, 40, 60));
        
        // Main headline
        JLabel headline1 = new JLabel("We've got your morning covered with");
        headline1.setFont(subheadingFont.deriveFont(32f));
        headline1.setForeground(WARM_WHITE);
        headline1.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Coffee title
        JPanel coffeePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        coffeePanel.setOpaque(false);
        coffeePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel coffeeTitle = new JLabel("Coffee");
        coffeeTitle.setFont(titleFont.deriveFont(120f));
        coffeeTitle.setForeground(GOLDEN_YELLOW);
        
        // Steam effect
        JLabel steamLabel = new JLabel("~ ~ ~");
        steamLabel.setFont(new Font("Dialog", Font.PLAIN, 36));
        steamLabel.setForeground(new Color(255, 255, 255, 180));
        
        coffeePanel.add(coffeeTitle);
        coffeePanel.add(steamLabel);
        
        // Description text
        JPanel descPanel = new JPanel();
        descPanel.setLayout(new BoxLayout(descPanel, BoxLayout.Y_AXIS));
        descPanel.setOpaque(false);
        descPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descPanel.setBorder(new EmptyBorder(30, 0, 0, 0));
        
        String[] descriptionLines = {
            "It is best to start your day with a cup of coffee. Discover the",
            "best flavored coffee you will ever have. We provide the best",
            "quality coffee experience for our valued customers."
        };
        
        for (String line : descriptionLines) {
            JLabel descLabel = new JLabel(line);
            descLabel.setFont(bodyFont.deriveFont(20f));
            descLabel.setForeground(COFFEE_CREAM);
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            descPanel.add(descLabel);
            descPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        // Call-to-action button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setBorder(new EmptyBorder(40, 0, 0, 0));
        
        orderNowBtn = createCtaButton("☕ Order Now", GOLDEN_YELLOW, DARK_ESPRESSO);
        orderNowBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navigateToOrderNow();
            }
        });
        
        buttonPanel.add(orderNowBtn);
        
        hero.add(headline1);
        hero.add(Box.createRigidArea(new Dimension(0, 10)));
        hero.add(coffeePanel);
        hero.add(descPanel);
        hero.add(buttonPanel);
        
        return hero;
    }
    
    /**
     * Create content section with features
     */
    private JPanel createContentSection() {
        JPanel content = new JPanel(new GridLayout(1, 3, 30, 0));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(40, 60, 40, 60));
        
        // Feature cards
        JPanel card1 = createFeatureCard("", "Premium Quality", 
            "Sourced from the finest coffee beans worldwide for an exceptional taste experience.");
        JPanel card2 = createFeatureCard("", "Quick Service", 
            "Fast and efficient service to get your perfect cup of coffee without the wait.");
        JPanel card3 = createFeatureCard("❤", "Made with Love", 
            "Every cup is crafted with passion and attention to detail by our expert baristas.");
        
//        content.add(card1);
        content.add(card2);
        content.add(card3);
        
        return content;
    }
    
    /**
     * Create feature card
     */
    private JPanel createFeatureCard(String icon, String title, String description) {
        JPanel card = new FeatureCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 25, 30, 25));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Dialog", Font.PLAIN, 48));
        iconLabel.setForeground(DARK_ESPRESSO);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(headingFont.deriveFont(24f));
        titleLabel.setForeground(ACCENT_GOLD);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextArea descArea = new JTextArea(description);
        descArea.setFont(bodyFont.deriveFont(16f));
        descArea.setForeground(ACCENT_GOLD);
        descArea.setOpaque(false);
        descArea.setEditable(false);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(iconLabel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(descArea);
        
        return card;
    }
    
    /**
     * Create footer section
     */
    private JPanel createFooterSection() {
        JPanel footer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw coffee beans border
                g2d.setColor(new Color(139, 69, 19, 100));
                for (int i = 0; i < getWidth(); i += 30) {
                    drawCoffeeBean(g2d, i, 5, 6);
                }
                
                g2d.dispose();
            }
        };
        
        footer.setOpaque(false);
        footer.setPreferredSize(new Dimension(0, 60));
        footer.setLayout(new BorderLayout());
        footer.setBorder(new EmptyBorder(15, 30, 15, 30));
        
        JLabel copyright = new JLabel("© 2025 Cafe Management System. Brewing excellence since day one.");
        copyright.setFont(bodyFont.deriveFont(14f));
        copyright.setForeground(COFFEE_CREAM);
        copyright.setHorizontalAlignment(SwingConstants.CENTER);
        
        footer.add(copyright, BorderLayout.CENTER);
        
        return footer;
    }
    
    /**
     * Create modern button
     */
    private JButton createModernButton(String text, Color bgColor, Color textColor, boolean outline) {
        JButton button = new JButton(text);
        button.setFont(buttonFont);
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(120, 45));
        
        if (outline) {
            button.setBorder(new LineBorder(WARM_WHITE, 2, true));
            button.setContentAreaFilled(false);
        } else {
            button.setBorder(new EmptyBorder(12, 25, 12, 25));
        }
        
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (outline) {
                    button.setBackground(WARM_WHITE);
                    button.setForeground(DARK_ESPRESSO);
                    button.setContentAreaFilled(true);
                } else {
                    button.setBackground(bgColor.brighter());
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (outline) {
                    button.setBackground(new Color(0, 0, 0, 0));
                    button.setForeground(WARM_WHITE);
                    button.setContentAreaFilled(false);
                } else {
                    button.setBackground(bgColor);
                }
            }
        });
        
        return button;
    }
    
    /**
     * Create call-to-action button
     */
    private JButton createCtaButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(buttonFont.deriveFont(22f));
        button.setForeground(textColor);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(200, 60));
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(bgColor.darker(), 2, true),
            new EmptyBorder(15, 30, 15, 30)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Enhanced hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    /**
     * Navigation methods
     */
    private void navigateToLogin() {
        try {
            this.dispose();
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new CafeLoginPage().setVisible(true);
                }
            });
        } catch (Exception e) {
            showErrorMessage("Navigation Error", "Could not open login page: " + e.getMessage());
        }
    }
    
    private void navigateToSignUp() {
        try {
            this.dispose();
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new CafeAddUser().setVisible(true);
                }
            });
        } catch (Exception e) {
            showErrorMessage("Navigation Error", "Could not open sign up page: " + e.getMessage());
        }
    }
    
    // ENHANCED: Order Now redirects to CafeLoginPage as requested
    private void navigateToOrderNow() {
        try {
            this.dispose();
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new CafeLoginPage().setVisible(true);
                }
            });
        } catch (Exception e) {
            showErrorMessage("Navigation Error", "Could not open order page: " + e.getMessage());
        }
    }
    
    private void showErrorMessage(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Draw coffee bean
     */
    private void drawCoffeeBean(Graphics2D g2d, int x, int y, int size) {
        // Bean body
        g2d.fillOval(x, y, size, size * 2);
        
        // Bean crack
        g2d.setColor(new Color(59, 29, 17, 120));
        g2d.drawLine(x + size/2, y + size/2, x + size/2, y + size + size/2);
        g2d.setColor(new Color(139, 69, 19, 100));
    }
    
    /**
     * Feature card with hover effects
     */
    private class FeatureCard extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Card background with transparency
            g2d.setColor(new Color(255, 255, 255, 20));
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            
            // Border
            g2d.setColor(new Color(255, 255, 255, 50));
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            
            g2d.dispose();
        }
    }
    
    /**
     * Generated NetBeans code (compatibility)
     */
    @SuppressWarnings("unchecked")
    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        pack();
    }
    
    /**
     * Main method
     */
    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new LandingPage().setVisible(true);
            }
        });
    }
}



/*
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        signInBtn = new javax.swing.JButton();
        signUpBtn = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Lucida Handwriting", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Cafe Management");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 40)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("We’ve got your morning covered with");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 210, -1, -1));

        jLabel2.setFont(new java.awt.Font("Vivaldi", 0, 120)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Coffee");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 260, -1, -1));

        jLabel4.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("It is best to start your day with a cup of coffee. Discover the");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 430, -1, -1));

        jLabel5.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("best flavours coffee you will ever have. We provide the bes");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 450, -1, -1));

        jLabel6.setFont(new java.awt.Font("Comic Sans MS", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("for our customers.");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 470, -1, -1));

        jButton1.setBackground(new java.awt.Color(255, 255, 0));
        jButton1.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jButton1.setForeground(new java.awt.Color(153, 153, 153));
        jButton1.setText("Order Now");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 590, -1, -1));

        signInBtn.setBackground(new java.awt.Color(255, 255, 51));
        signInBtn.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        signInBtn.setText("Sign In");
        signInBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signInBtnActionPerformed(evt);
            }
        });
        getContentPane().add(signInBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(990, 20, -1, -1));

        signUpBtn.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        signUpBtn.setText("Sign Up");
        signUpBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signUpBtnActionPerformed(evt);
            }
        });
        getContentPane().add(signUpBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1090, 20, -1, -1));

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/pexels-ifreestock-585753.jpg"))); // NOI18N
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1200, 770));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void signInBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signInBtnActionPerformed
//            CafeLoginPage add = new CafeAddAdmin();
                CafeLoginPage add = new CafeLoginPage();
                add.setVisible(true);
                this.setVisible(false);
            
        // TODO add your handling code here:
    }//GEN-LAST:event_signInBtnActionPerformed
/*
    private void signUpBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signUpBtnActionPerformed
            CafeAddUser add = new CafeAddUser();
            add.setVisible(true);
            this.setVisible(false);
            /*AdminHomePage admin = new AdminHomePage();
        admin.setVisible(true);
        this.setVisible(false);*/
        // TODO add your handling code here:/*
/*
    }//GEN-LAST:event_signUpBtnActionPerformed

    /**
     * @param args the command line arguments
     */
/*

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JButton signInBtn;
    private javax.swing.JButton signUpBtn;
    // End of variables declaration//GEN-END:variables
}
*/