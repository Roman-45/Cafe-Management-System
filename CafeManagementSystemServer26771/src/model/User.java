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
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User implements Serializable{
     private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole role; // Default role
    
    @Column(name = "created_at")
    private Timestamp date;
    
    // Many-to-Many relationship with Product
    @ManyToMany(mappedBy = "users")
    private Set<Product> products = new HashSet<>();
    
    // Default constructor
    public User() {
    }
    
    public User(int id) {
        this.id = id;
    }
    
    // Constructor with main fields (without role - uses default)
    public User(String name, String email, String password, Timestamp date) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.date = date;
        this.role = UserRole.USER; // Default role
    }
    
    // Constructor with all fields including role
    public User(String name, String email, String password, UserRole role, Timestamp date) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role != null ? role : UserRole.USER;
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
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role != null ? role : UserRole.USER;
    }
    
    public Timestamp getDate() {
        return date;
    }
    
    public void setDate(Timestamp date) {
        this.date = date;
    }
    
    public Set<Product> getProducts() {
        return products;
    }
    
    public void setProducts(Set<Product> products) {
        this.products = products;
    }
    
    // Helper methods for role checking
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }
    
    public boolean isUser() {
        return this.role == UserRole.USER;
    }
    
    public boolean isModerator() {
        return this.role == UserRole.MODERATOR;
    }
    
    public boolean isManager() {
        return this.role == UserRole.MANAGER;
    }
    
    public boolean hasRole(UserRole roleToCheck) {
        return this.role == roleToCheck;
    }
    
    // String-based role checking for backward compatibility
    public boolean hasRole(String roleToCheck) {
        return this.role != null && this.role.getRoleName().equalsIgnoreCase(roleToCheck);
    }
    
    @PrePersist
    protected void onCreate() {
        date = new Timestamp(System.currentTimeMillis());
        if (role == null) {
            role = UserRole.USER;
        }
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", date=" + date +
                '}';
    }
}