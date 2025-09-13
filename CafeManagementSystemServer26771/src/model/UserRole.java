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
public enum UserRole {
    USER("User"),
    ADMIN("Admin"),
    MANAGER("Manager"),    // MUST HAVE THIS
    CLIENT("Client"),      // MUST HAVE THIS  
    MODERATOR("Moderator");
    
    private String displayName;
    
    UserRole(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getRoleName() {
        return displayName;
    }
    
    public static UserRole fromString(String roleString) {
        if (roleString == null || roleString.trim().isEmpty()) {
            return USER; // Default fallback
        }
        
        for (UserRole role : UserRole.values()) {
            if (role.getDisplayName().equalsIgnoreCase(roleString.trim())) {
                return role;
            }
        }
        
        // Additional fallback mappings if needed
        String lowerRole = roleString.toLowerCase().trim();
        switch (lowerRole) {
            case "manager":
                return MANAGER;
            case "client":
                return CLIENT;
            case "admin":
                return ADMIN;
            case "moderator":
                return MODERATOR;
            case "user":
            default:
                return USER;
        }
    }
}