/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

/**
 *
 * @author habiy
 */
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

public class Product implements Serializable{
    private static final long serialVersionUID = 1L;
    private int id;
    
    private String productName;
    
    private int quantity;
    
    private Timestamp purchasedDate;
    
    private BigDecimal price;
    
    // Many-to-Many relationship with Admin
    private Set<Admin> admins = new HashSet<>();
    
    // One-to-Many relationship with ProductAdminDashboard
    private Set<ProductAdminDashboard> productDashboards = new HashSet<>();
    
    // Many-to-Many relationship with User (purchases/cart items)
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
