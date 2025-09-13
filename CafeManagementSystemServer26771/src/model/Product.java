/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

/**
 *
 * @author JONATHAN
 */
import java.io.Serializable;
import javax.persistence.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
public class Product implements Serializable{
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(nullable = false)
    private int quantity;
    
    @Column(name = "purchased_date")
    private Timestamp purchasedDate;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    // Many-to-Many relationship with Admin
    @ManyToMany(mappedBy = "managedProducts")
    private Set<Admin> admins = new HashSet<>();
    
    // One-to-Many relationship with ProductAdminDashboard
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProductAdminDashboard> productDashboards = new HashSet<>();
    
    // Many-to-Many relationship with User (purchases/cart items)
    @ManyToMany
    @JoinTable(
        name = "user_product",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> users = new HashSet<>();
    
    // Default constructor
    public Product() {
    }

    public Product(int id) {
        this.id = id;
    }
    
    
    
    // Constructor with fields
    public Product(String productName, int quantity, Timestamp purchasedDate, BigDecimal price) {
        this.productName = productName;
        this.quantity = quantity;
        this.purchasedDate = purchasedDate;
        this.price = price;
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
    
    public Set<Admin> getAdmins() {
        return admins;
    }
    
    public void setAdmins(Set<Admin> admins) {
        this.admins = admins;
    }
    
    public Set<ProductAdminDashboard> getProductDashboards() {
        return productDashboards;
    }
    
    public void setProductDashboards(Set<ProductAdminDashboard> productDashboards) {
        this.productDashboards = productDashboards;
    }
    
    public Set<User> getUsers() {
        return users;
    }
    
    public void setUsers(Set<User> users) {
        this.users = users;
    }
}
