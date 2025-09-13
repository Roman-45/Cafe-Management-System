package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import model.OrderDTO;
import model.OrderItemDTO;

/**
 * Simple dialog to display order details
 * @author JONATHAN
 */
public class OrderDetailsDialog extends JDialog {
    
    // Colors
    private final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private final Color SUCCESS_GREEN = new Color(34, 197, 94);
    private final Color WARNING_ORANGE = new Color(249, 115, 22);
    private final Color ERROR_RED = new Color(239, 68, 68);
    private final Color LIGHT_GRAY = new Color(249, 250, 251);
    private final Color WHITE = Color.WHITE;
    private final Color DARK_TEXT = new Color(17, 24, 39);
    
    // Typography
    private Font titleFont = new Font("Segoe UI", Font.BOLD, 20);
    private Font headerFont = new Font("Segoe UI", Font.BOLD, 16);
    private Font bodyFont = new Font("Segoe UI", Font.PLAIN, 14);
    private Font boldFont = new Font("Segoe UI", Font.BOLD, 14);
    private Font smallFont = new Font("Segoe UI", Font.PLAIN, 12);
    
    private OrderDTO order;
    
    public OrderDetailsDialog(JFrame parent, OrderDTO order) {
        super(parent, "Order Details - " + order.getOrderNumber(), true);
        this.order = order;
        
        initializeDialog();
    }
    
    private void initializeDialog() {
        setSize(500, 600);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        
        createUI();
    }
    
    private void createUI() {
        setLayout(new BorderLayout());
        
        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Content Panel
        JScrollPane contentScrollPane = createContentPanel();
        add(contentScrollPane, BorderLayout.CENTER);
        
        // Footer Panel
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_TEXT);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        
        // Title and order number
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(DARK_TEXT);
        
        JLabel titleLabel = new JLabel("📋 Order Details");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(WHITE);
        titlePanel.add(titleLabel);
        
        JLabel orderNumLabel = new JLabel(" - " + order.getOrderNumber());
        orderNumLabel.setFont(headerFont);
        orderNumLabel.setForeground(new Color(156, 163, 175));
        titlePanel.add(orderNumLabel);
        
        // Status badge
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setBackground(DARK_TEXT);
        
        JLabel statusLabel = createStatusBadge(order.getStatus());
        statusPanel.add(statusLabel);
        
        header.add(titlePanel, BorderLayout.WEST);
        header.add(statusPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JLabel createStatusBadge(String status) {
        JLabel badge = new JLabel(status);
        badge.setFont(boldFont);
        badge.setOpaque(true);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        
        // Set colors based on status
        switch (status.toUpperCase()) {
            case "PENDING":
                badge.setBackground(new Color(254, 243, 199));
                badge.setForeground(new Color(146, 64, 14));
                badge.setText("⏳ " + status);
                break;
            case "CONFIRMED":
                badge.setBackground(new Color(219, 234, 254));
                badge.setForeground(new Color(30, 64, 175));
                badge.setText("✅ " + status);
                break;
            case "PREPARING":
                badge.setBackground(new Color(254, 240, 138));
                badge.setForeground(new Color(133, 77, 14));
                badge.setText("👨‍🍳 " + status);
                break;
            case "READY":
                badge.setBackground(new Color(187, 247, 208));
                badge.setForeground(new Color(22, 101, 52));
                badge.setText("🔔 " + status);
                break;
            case "DELIVERED":
                badge.setBackground(new Color(220, 252, 231));
                badge.setForeground(new Color(20, 83, 45));
                badge.setText("🎉 " + status);
                break;
            case "CANCELLED":
                badge.setBackground(new Color(254, 226, 226));
                badge.setForeground(new Color(153, 27, 27));
                badge.setText("❌ " + status);
                break;
            default:
                badge.setBackground(LIGHT_GRAY);
                badge.setForeground(DARK_TEXT);
        }
        
        return badge;
    }
    
    private JScrollPane createContentPanel() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // Order Information Section
        content.add(createOrderInfoSection());
        content.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Customer Information Section
        content.add(createCustomerInfoSection());
        content.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Order Items Section
        content.add(createOrderItemsSection());
        content.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Payment Information Section
        content.add(createPaymentInfoSection());
        
        // Notes Section (if available)
        if (order.getNotes() != null && !order.getNotes().trim().isEmpty()) {
            content.add(Box.createRigidArea(new Dimension(0, 20)));
            content.add(createNotesSection());
        }
        
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        return scrollPane;
    }
    
    private JPanel createOrderInfoSection() {
        JPanel section = createSectionPanel("📋 Order Information");
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy 'at' HH:mm");
        
        addInfoRow(section, "Order Number:", order.getOrderNumber());
        addInfoRow(section, "Order Date:", dateFormat.format(order.getOrderDate()));
        addInfoRow(section, "Current Status:", order.getStatus());
        
        if (order.getCompletedDate() != null) {
            addInfoRow(section, "Completed Date:", dateFormat.format(order.getCompletedDate()));
        }
        
        return section;
    }
    
    private JPanel createCustomerInfoSection() {
        JPanel section = createSectionPanel("👤 Customer Information");
        
        addInfoRow(section, "Customer Name:", order.getCustomerName());
        
        if (order.getCustomerEmail() != null && !order.getCustomerEmail().trim().isEmpty()) {
            addInfoRow(section, "Email:", order.getCustomerEmail());
        }
        
        if (order.getCustomerPhone() != null && !order.getCustomerPhone().trim().isEmpty()) {
            addInfoRow(section, "Phone:", order.getCustomerPhone());
        }
        
        return section;
    }
    
    private JPanel createOrderItemsSection() {
        JPanel section = createSectionPanel("🛒 Order Items");
        
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItemDTO item : order.getOrderItems()) {
                JPanel itemPanel = createOrderItemPanel(item);
                section.add(itemPanel);
                section.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            
            // Add items summary
            int totalItems = order.getOrderItems().stream()
                .mapToInt(OrderItemDTO::getQuantity)
                .sum();
            
            JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            summaryPanel.setBackground(WHITE);
            
            JLabel summaryLabel = new JLabel("Total Items: " + totalItems);
            summaryLabel.setFont(boldFont);
            summaryLabel.setForeground(PRIMARY_BLUE);
            summaryPanel.add(summaryLabel);
            
            section.add(summaryPanel);
            
        } else {
            JLabel noItemsLabel = new JLabel("No items found for this order");
            noItemsLabel.setFont(bodyFont);
            noItemsLabel.setForeground(Color.GRAY);
            section.add(noItemsLabel);
        }
        
        return section;
    }
    
    private JPanel createOrderItemPanel(OrderItemDTO item) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setBackground(LIGHT_GRAY);
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Item details
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(LIGHT_GRAY);
        
        // Product name with emoji
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.setBackground(LIGHT_GRAY);
        
        JLabel emojiLabel = new JLabel(getProductEmoji(item.getProductName()));
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        namePanel.add(emojiLabel);
        
        JLabel nameLabel = new JLabel(item.getProductName());
        nameLabel.setFont(boldFont);
        nameLabel.setForeground(DARK_TEXT);
        namePanel.add(nameLabel);
        
        JLabel quantityLabel = new JLabel("Quantity: " + item.getQuantity());
        quantityLabel.setFont(bodyFont);
        quantityLabel.setForeground(Color.GRAY);
        
        JLabel priceLabel = new JLabel("Unit Price: Rwf " + String.format("%.2f", item.getUnitPrice().doubleValue()));
        priceLabel.setFont(bodyFont);
        priceLabel.setForeground(Color.GRAY);
        
        detailsPanel.add(namePanel);
        detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        detailsPanel.add(quantityLabel);
        detailsPanel.add(priceLabel);
        
        // Total price
        JLabel totalLabel = new JLabel("Rwf " + String.format("%.2f", item.getTotalPrice().doubleValue()));
        totalLabel.setFont(headerFont);
        totalLabel.setForeground(PRIMARY_BLUE);
        
        itemPanel.add(detailsPanel, BorderLayout.CENTER);
        itemPanel.add(totalLabel, BorderLayout.EAST);
        
        return itemPanel;
    }
    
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
    
    private JPanel createPaymentInfoSection() {
        JPanel section = createSectionPanel("💳 Payment Information");
        
        addInfoRow(section, "Payment Method:", 
            order.getPaymentMethod() != null ? order.getPaymentMethod() : "Not specified");
        addInfoRow(section, "Payment Status:", 
            order.getPaymentStatus() != null ? order.getPaymentStatus() : "Pending");
        
        // Total amount with emphasis
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.setBackground(WHITE);
        
        JLabel totalLabel = new JLabel("Total Amount:");
        totalLabel.setFont(boldFont);
        totalLabel.setForeground(DARK_TEXT);
        
        JLabel amountLabel = new JLabel("Rwf " + String.format("%.2f", order.getTotalAmount().doubleValue()));
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        amountLabel.setForeground(SUCCESS_GREEN);
        
        totalPanel.add(totalLabel);
        totalPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        totalPanel.add(amountLabel);
        
        section.add(totalPanel);
        
        return section;
    }
    
    private JPanel createNotesSection() {
        JPanel section = createSectionPanel("📝 Order Notes");
        
        JTextArea notesArea = new JTextArea(order.getNotes());
        notesArea.setFont(bodyFont);
        notesArea.setForeground(DARK_TEXT);
        notesArea.setBackground(LIGHT_GRAY);
        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        section.add(notesArea);
        
        return section;
    }
    
    private JPanel createSectionPanel(String title) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(headerFont);
        titleLabel.setForeground(DARK_TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        section.add(titleLabel);
        section.add(Box.createRigidArea(new Dimension(0, 15)));
        
        return section;
    }
    
    private void addInfoRow(JPanel parent, String label, String value) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.setBackground(WHITE);
        
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(boldFont);
        labelComponent.setForeground(DARK_TEXT);
        labelComponent.setPreferredSize(new Dimension(120, 20));
        
        JLabel valueComponent = new JLabel(value != null ? value : "Not specified");
        valueComponent.setFont(bodyFont);
        valueComponent.setForeground(Color.GRAY);
        
        row.add(labelComponent);
        row.add(valueComponent);
        
        parent.add(row);
    }
    
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(LIGHT_GRAY);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));
        
        JButton closeButton = new JButton("✖️ Close");
        styleButton(closeButton, new Color(107, 114, 128));
        closeButton.addActionListener(e -> dispose());
        
        footer.add(closeButton);
        
        return footer;
    }
    
    private void styleButton(JButton button, Color color) {
        button.setFont(bodyFont);
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
    }
}