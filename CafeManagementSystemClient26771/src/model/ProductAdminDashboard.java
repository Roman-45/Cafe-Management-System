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
import java.math.BigDecimal;
import java.sql.Timestamp;

public class ProductAdminDashboard {
    private int id;
    
    private String productName;
    
    private BigDecimal price;
    
    private Timestamp date;
    
    // Many-to-One relationship with Admin
    private Admin admin;
    
    // Many-to-One relationship with Product
    private Product product;
    
    // Default constructor
    public ProductAdminDashboard() {
    }

    public ProductAdminDashboard(int id) {
        this.id = id;
    }
    
    
    // Constructor with fields
    public ProductAdminDashboard(String productName, BigDecimal price, Timestamp date, Admin admin, Product product) {
        this.productName = productName;
        this.price = price;
        this.date = date;
        this.admin = admin;
        this.product = product;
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
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Timestamp getDate() {
        return date;
    }
    
    public void setDate(Timestamp date) {
        this.date = date;
    }
    
    public Admin getAdmin() {
        return admin;
    }
    
    public void setAdmin(Admin admin) {
        this.admin = admin;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    protected void onCreate() {
        date = new Timestamp(System.currentTimeMillis());
    }
}