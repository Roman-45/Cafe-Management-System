package model;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "orders")
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_number", unique = true, nullable = false)
    private String orderNumber;
    
    @Column(name = "customer_name", nullable = false)
    private String customerName;
    
    @Column(name = "customer_email")
    private String customerEmail;
    
    @Column(name = "customer_phone")
    private String customerPhone;
    
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;
    
    // PaymentMethod as String to avoid enum issues
    @Column(name = "payment_method")
    private String paymentMethod;
    
    @Column(name = "order_date", nullable = false)
    private Timestamp orderDate;
    
    @Column(name = "completed_date")
    private Timestamp completedDate;
    
    @Column(name = "notes")
    private String notes;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;
    
    // Constructors
    public Order() {}
    
    public Order(String customerName, BigDecimal totalAmount) {
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.orderDate = new Timestamp(System.currentTimeMillis());
        this.status = OrderStatus.PENDING;
        this.paymentStatus = PaymentStatus.PENDING;
        this.paymentMethod = "CASH"; // Default to CASH
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    
    // PaymentMethod as String
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { 
        this.paymentMethod = paymentMethod; 
    }
    
    // Helper method to validate and set payment method
    public void setPaymentMethodSafe(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            this.paymentMethod = "CASH";
        } else {
            // Validate against common payment methods
            String upperMethod = paymentMethod.toUpperCase().trim();
            if (isValidPaymentMethod(upperMethod)) {
                this.paymentMethod = upperMethod;
            } else {
                this.paymentMethod = "CASH"; // Default fallback
            }
        }
    }
    
    // Helper method to validate payment methods
    private boolean isValidPaymentMethod(String method) {
        // Compatible with older Java versions
        Set<String> validMethods = new HashSet<>();
        validMethods.add("CASH");
        validMethods.add("CREDIT_CARD");
        validMethods.add("DEBIT_CARD");
        validMethods.add("MOBILE_MONEY");
        validMethods.add("BANK_TRANSFER");
        validMethods.add("DIGITAL_WALLET");
        
        return validMethods.contains(method);
    }
    
    // Get display name for payment method
    public String getPaymentMethodDisplay() {
        if (paymentMethod == null) return "Cash";
        
        switch (paymentMethod.toUpperCase()) {
            case "CASH": return "Cash";
            case "CREDIT_CARD": return "Credit Card";
            case "DEBIT_CARD": return "Debit Card";
            case "MOBILE_MONEY": return "Mobile Money";
            case "BANK_TRANSFER": return "Bank Transfer";
            case "DIGITAL_WALLET": return "Digital Wallet";
            default: return paymentMethod;
        }
    }
    
    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }
    
    public Timestamp getCompletedDate() { return completedDate; }
    public void setCompletedDate(Timestamp completedDate) { this.completedDate = completedDate; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }
    
    // Utility methods
    public boolean isCompleted() {
        return OrderStatus.COMPLETED.equals(this.status);
    }
    
    public boolean isPaid() {
        return PaymentStatus.PAID.equals(this.paymentStatus);
    }
    
    public boolean canBeModified() {
        return this.status != null && 
               (OrderStatus.PENDING.equals(this.status) || 
                OrderStatus.CONFIRMED.equals(this.status) ||
                OrderStatus.PREPARING.equals(this.status));
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", customerName='" + customerName + '\'' +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", paymentStatus=" + paymentStatus +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", orderDate=" + orderDate +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Order order = (Order) o;
        
        return id != null ? id.equals(order.id) : order.id == null;
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}