package model;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    // COMMENTED OUT: Product relationship might cause lazy loading issues
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "product_id")
    // private Product product;
    
    // Alternative: Store product ID as simple field to avoid relationship issues
    @Column(name = "product_id")
    private Long productId;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
    
    // Default constructor
    public OrderItem() {}
    
    // COMMENTED OUT: Constructor with Product entity to avoid relationship issues
    // public OrderItem(Order order, Product product, String productName, Integer quantity, BigDecimal unitPrice) {
    //     this.order = order;
    //     this.product = product;
    //     this.productName = productName;
    //     this.quantity = quantity;
    //     this.unitPrice = unitPrice;
    //     calculateSubtotal();
    // }
    
    // Alternative constructor without Product entity
    public OrderItem(Order order, Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.order = order;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }
    
    @PrePersist
    @PreUpdate
    private void calculateSubtotal() {
        if (unitPrice != null && quantity != null) {
            subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            // COMMENTED OUT: This could cause NullPointerException
            // subtotal = BigDecimal.ZERO;
            // Better approach:
            if (subtotal == null) {
                subtotal = BigDecimal.ZERO;
            }
        }
    }
    
    // Safe method to calculate subtotal manually
    public void recalculateSubtotal() {
        try {
            if (unitPrice != null && quantity != null && quantity > 0) {
                subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            } else {
                subtotal = BigDecimal.ZERO;
            }
        } catch (Exception e) {
            // Fallback to zero if calculation fails
            subtotal = BigDecimal.ZERO;
        }
    }
    
    // Getters and setters
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public Order getOrder() { 
        return order; 
    }
    
    public void setOrder(Order order) { 
        this.order = order; 
    }
    
    // COMMENTED OUT: Product getter/setter to avoid lazy loading issues
    // public Product getProduct() { 
    //     return product; 
    // }
    // 
    // public void setProduct(Product product) { 
    //     this.product = product; 
    // }
    
    // Alternative: Simple product ID getter/setter
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() { 
        return productName; 
    }
    
    public void setProductName(String productName) { 
        this.productName = productName; 
    }
    
    public Integer getQuantity() { 
        return quantity; 
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        // COMMENTED OUT: Automatic calculation might cause issues in some scenarios
        // calculateSubtotal();
        // Instead, call explicit method:
        recalculateSubtotal();
    }
    
    public BigDecimal getUnitPrice() { 
        return unitPrice; 
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        // COMMENTED OUT: Automatic calculation might cause issues
        // calculateSubtotal();
        // Instead, call explicit method:
        recalculateSubtotal();
    }
    
    public BigDecimal getSubtotal() { 
        return subtotal; 
    }
    
    public void setSubtotal(BigDecimal subtotal) { 
        this.subtotal = subtotal; 
    }
    
    // COMMENTED OUT: This method name might conflict with expected naming in OrderServiceImpl
    // Add alternative method name for compatibility
    public BigDecimal getTotalPrice() {
        return getSubtotal();
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        setSubtotal(totalPrice);
    }
    
    // Utility methods for safe operations
    public boolean isValid() {
        return productName != null && !productName.trim().isEmpty()
            && quantity != null && quantity > 0
            && unitPrice != null && unitPrice.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public BigDecimal getSafeSubtotal() {
        return subtotal != null ? subtotal : BigDecimal.ZERO;
    }
    
    public Integer getSafeQuantity() {
        return quantity != null ? quantity : 0;
    }
    
    public BigDecimal getSafeUnitPrice() {
        return unitPrice != null ? unitPrice : BigDecimal.ZERO;
    }
    
    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        OrderItem orderItem = (OrderItem) o;
        
        return id != null ? id.equals(orderItem.id) : orderItem.id == null;
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}