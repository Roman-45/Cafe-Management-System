/*
 * ProductDTO.java - Create this in your model package
 */
package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for Product - Safe for RMI serialization
 * @author JONATHAN
 */
public class ProductDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String productName;
    private int quantity;
    private Timestamp purchasedDate;
    private BigDecimal price;
    
    // For relationships - using simple IDs instead of full objects
    private Set<Integer> adminIds = new HashSet<>();
    private Set<Integer> userIds = new HashSet<>();
    
    // Default constructor
    public ProductDTO() {
    }
    
    // Constructor with id
    public ProductDTO(int id) {
        this.id = id;
    }
    
    // Constructor with main fields
    public ProductDTO(String productName, int quantity, Timestamp purchasedDate, BigDecimal price) {
        this.productName = productName;
        this.quantity = quantity;
        this.purchasedDate = purchasedDate;
        this.price = price;
    }
    
    // Constructor with all fields
    public ProductDTO(int id, String productName, int quantity, Timestamp purchasedDate, BigDecimal price) {
        this.id = id;
        this.productName = productName;
        this.quantity = quantity;
        this.purchasedDate = purchasedDate;
        this.price = price;
    }
    
    // Constructor from Product entity (manual conversion)
    public ProductDTO(Product product) {
        this.id = product.getId();
        this.productName = product.getProductName();
        this.quantity = product.getQuantity();
        this.purchasedDate = product.getPurchasedDate();
        this.price = product.getPrice();
        
        // Convert relationships to IDs if they exist
        if (product.getAdmins() != null) {
            this.adminIds = new HashSet<>();
            product.getAdmins().forEach(admin -> this.adminIds.add(admin.getId()));
        }
        
        if (product.getUsers() != null) {
            this.userIds = new HashSet<>();
            product.getUsers().forEach(user -> this.userIds.add(user.getId()));
        }
    }
    
    // Method to convert DTO back to Product entity
    public Product toProduct() {
        Product product = new Product();
        product.setId(this.id);
        product.setProductName(this.productName);
        product.setQuantity(this.quantity);
        product.setPurchasedDate(this.purchasedDate);
        product.setPrice(this.price);
        // Note: Relationships should be handled separately in service layer
        return product;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public Timestamp getPurchasedDate() {
        return purchasedDate;
    }
    
    public void setPurchasedDate(Timestamp purchasedDate) {
        this.purchasedDate = purchasedDate;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Set<Integer> getAdminIds() {
        return adminIds;
    }
    
    public void setAdminIds(Set<Integer> adminIds) {
        this.adminIds = adminIds != null ? adminIds : new HashSet<>();
    }
    
    public Set<Integer> getUserIds() {
        return userIds;
    }
    
    public void setUserIds(Set<Integer> userIds) {
        this.userIds = userIds != null ? userIds : new HashSet<>();
    }
    
    @Override
    public String toString() {
        return "ProductDTO{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", purchasedDate=" + purchasedDate +
                ", price=" + price +
                ", adminIds=" + adminIds +
                ", userIds=" + userIds +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductDTO that = (ProductDTO) o;
        return id == that.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
    

