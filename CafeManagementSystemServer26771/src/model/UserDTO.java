/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for User entity
 * Clean, serializable object without Hibernate dependencies
 * 
 * @author JONATHAN
 */
public class UserDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String name;
    private String email;
    private String password;
    private UserRole role = UserRole.USER; // Default role
    private Timestamp date;
    
    // For many-to-many relationship with products - using HashSet to avoid Hibernate dependencies
    private Set<Integer> productIds = new HashSet<>();
    
    // Default constructor
    public UserDTO() {
    }
    
    // Constructor with id
    public UserDTO(int id) {
        this.id = id;
    }
    
    // Constructor with main fields
    public UserDTO(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = UserRole.USER; // Default role
        this.date = new Timestamp(System.currentTimeMillis());
    }
    
    // Constructor with main fields including role
    public UserDTO(String name, String email, String password, UserRole role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role != null ? role : UserRole.USER;
        this.date = new Timestamp(System.currentTimeMillis());
    }
    
    // Constructor with all fields
    public UserDTO(int id, String name, String email, String password, UserRole role, Timestamp date) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role != null ? role : UserRole.USER;
        this.date = date;
    }
    
    // Method to convert DTO to User entity
    public User toUser() {
        User user = new User();
        user.setId(this.id);
        user.setName(this.name);
        user.setEmail(this.email);
        user.setPassword(this.password);
        user.setRole(this.role);
        user.setDate(this.date);
        // Note: Products relationship should be handled separately in service layer
        return user;
    }
    
    // Static method to create DTO from User entity
    public static UserDTO fromUser(User user) {
        if (user == null) return null;
        
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPassword(user.getPassword());
        dto.setRole(user.getRole());
        dto.setDate(user.getDate());
        
        // Don't set product relationships to avoid Hibernate issues
        // This should be handled separately if needed
        
        return dto;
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
    
    // String-based setter for backward compatibility
    public void setRole(String roleString) {
        try {
            this.role = UserRole.valueOf(roleString.toUpperCase());
        } catch (IllegalArgumentException e) {
            this.role = UserRole.USER; // Default fallback
        }
    }
    
    public Timestamp getDate() {
        return date;
    }
    
    public void setDate(Timestamp date) {
        this.date = date;
    }
    
    public Set<Integer> getProductIds() {
        return productIds;
    }
    
    public void setProductIds(Set<Integer> productIds) {
        this.productIds = productIds != null ? productIds : new HashSet<>();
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
    
    public boolean isClient() {
        return this.role == UserRole.CLIENT;
    }
    
    public boolean hasRole(UserRole roleToCheck) {
        return this.role == roleToCheck;
    }
    
    // String-based role checking for backward compatibility
    public boolean hasRole(String roleToCheck) {
        if (this.role == null || roleToCheck == null) return false;
        return this.role.name().equalsIgnoreCase(roleToCheck);
    }
    
    // Role validation helper
    public boolean isValidRole() {
        return role != null;
    }
    
    // Get role display name
    public String getRoleDisplayName() {
        return role != null ? role.name() : "Unknown";
    }
    
    // Validation methods
    public boolean isValidEmail() {
        if (email == null || email.trim().isEmpty()) return false;
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
    
    public boolean isValidPassword() {
        return password != null && password.length() >= 6;
    }
    
    public boolean isValidName() {
        return name != null && !name.trim().isEmpty();
    }
    
    public boolean isValid() {
        return isValidName() && isValidEmail() && isValidPassword() && isValidRole();
    }
    
    // Clear sensitive data (useful for logging or returning to client)
    public UserDTO withoutPassword() {
        UserDTO dto = new UserDTO();
        dto.setId(this.id);
        dto.setName(this.name);
        dto.setEmail(this.email);
        dto.setPassword("***"); // Mask password
        dto.setRole(this.role);
        dto.setDate(this.date);
        dto.setProductIds(new HashSet<>(this.productIds));
        return dto;
    }
    
    @Override
    public String toString() {
        return "UserDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", date=" + date +
                ", productIds=" + productIds +
                '}';
    }
    
    // Safe toString that doesn't expose password
    public String toSafeString() {
        return "UserDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", date=" + date +
                ", productCount=" + (productIds != null ? productIds.size() : 0) +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        UserDTO userDTO = (UserDTO) o;
        return id == userDTO.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}