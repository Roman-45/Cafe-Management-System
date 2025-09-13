/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import javax.persistence.*;
import java.io.Serializable;  // ADD THIS IMPORT
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author JONATHAN
 */
@Entity
@Table(name = "admins")
public class Admin implements Serializable {  // ADD implements Serializable
    
    private static final long serialVersionUID = 1L;  // ADD THIS LINE
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(name = "created_at")
    private Timestamp date;
    
    // One-to-Many relationship with ProductAdminDashboard
    @OneToMany(mappedBy = "admin", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProductAdminDashboard> productDashboards = new HashSet<>();
    
    // Many-to-Many relationship with Product (for tracking which admin manages which products)
    @ManyToMany
    @JoinTable(
        name = "admin_product",
        joinColumns = @JoinColumn(name = "admin_id"),
        inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private Set<Product> managedProducts = new HashSet<>();
    
    // Default constructor
    public Admin() {
    }
    
    public Admin(int id) {
        this.id = id;
    }
    
    // Constructor with fields
    public Admin(String name, String email, String password, Timestamp date) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.date = date;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public Timestamp getDate() {
        return date;
    }
    
    public void setDate(Timestamp date) {
        this.date = date;
    }
    
    public Set<ProductAdminDashboard> getProductDashboards() {
        return productDashboards;
    }
    
    public void setProductDashboards(Set<ProductAdminDashboard> productDashboards) {
        this.productDashboards = productDashboards;
    }
    
    public Set<Product> getManagedProducts() {
        return managedProducts;
    }
    
    public void setManagedProducts(Set<Product> managedProducts) {
        this.managedProducts = managedProducts;
    }
    
    @PrePersist
    protected void onCreate() {
        date = new Timestamp(System.currentTimeMillis());
    }
}