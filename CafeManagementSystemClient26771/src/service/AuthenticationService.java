package service;

import model.User;
import model.UserDTO;
import model.UserRole;
import session.UserSession;
import service.UserService;
import java.rmi.RemoteException;
import java.sql.Timestamp;

/**
 * Enhanced Authentication service that integrates with existing UserService
 * Handles login, logout, and session management
 */
public class AuthenticationService {
    private UserService userService;
    private UserSession userSession;
    
    public AuthenticationService(UserService userService) {
        this.userService = userService;
        this.userSession = UserSession.getInstance();
    }
    
    /**
     * Authenticate user with email and password using existing UserService
     */
    public AuthenticationResult authenticate(String email, String password) {
        try {
            // Validate input
            if (email == null || email.trim().isEmpty()) {
                return new AuthenticationResult(false, "Email is required", null);
            }
            
            if (password == null || password.trim().isEmpty()) {
                return new AuthenticationResult(false, "Password is required", null);
            }
            
            // Clean email
            email = email.trim().toLowerCase();
            
            // Use existing UserService login method
            User user = userService.login(email, password);
            
            if (user == null) {
                return new AuthenticationResult(false, "Invalid email or password", null);
            }
            
            // Check if user account is active (if your User entity has this field)
            // Note: Your current User entity doesn't have isActive field, so we skip this check
            
            // Update last login time if your UserService supports it
            // This would require adding a method to UserService to update login time
            
            // Start user session
            userSession.startSession(user);
            
            return new AuthenticationResult(true, "Login successful", user);
            
        } catch (RemoteException e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Authentication failed due to system error", null);
        } catch (Exception e) {
            System.err.println("Unexpected authentication error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Authentication failed", null);
        }
    }
    
    /**
     * Authenticate using DTO method
     */
    public AuthenticationResult authenticateWithDTO(String email, String password) {
        try {
            // Validate input
            if (email == null || email.trim().isEmpty()) {
                return new AuthenticationResult(false, "Email is required", null);
            }
            
            if (password == null || password.trim().isEmpty()) {
                return new AuthenticationResult(false, "Password is required", null);
            }
            
            // Use DTO-based login method
            UserDTO userDTO = userService.loginDTO(email.trim().toLowerCase(), password);
            
            if (userDTO == null) {
                return new AuthenticationResult(false, "Invalid email or password", null);
            }
            
            // Convert DTO to User entity for session
            User user = convertDTOToUser(userDTO);
            
            // Start user session
            userSession.startSession(user);
            
            return new AuthenticationResult(true, "Login successful", user);
            
        } catch (RemoteException e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Authentication failed due to system error", null);
        } catch (Exception e) {
            System.err.println("Unexpected authentication error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Authentication failed", null);
        }
    }
    
    /**
     * Logout current user
     */
    public void logout() {
        userSession.endSession();
    }
    
    /**
     * Check if user is currently authenticated
     */
    public boolean isAuthenticated() {
        return userSession.isLoggedIn() && userSession.validateSession();
    }
    
    /**
     * Get current authenticated user
     */
    public User getCurrentUser() {
        if (isAuthenticated()) {
            return userSession.getCurrentUser();
        }
        return null;
    }
    
    /**
     * Get current authenticated user as DTO
     */
    public UserDTO getCurrentUserDTO() {
        User currentUser = getCurrentUser();
        if (currentUser != null) {
            return convertUserToDTO(currentUser);
        }
        return null;
    }
    
    /**
     * Change user password
     */
    public boolean changePassword(String currentPassword, String newPassword) {
        if (!isAuthenticated()) {
            return false;
        }
        
        try {
            User currentUser = userSession.getCurrentUser();
            return userService.changePassword(currentUser.getId(), currentPassword, newPassword);
        } catch (RemoteException e) {
            System.err.println("Error changing password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if email exists in system
     */
    public boolean emailExists(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        try {
            return userService.isEmailTaken(email.trim().toLowerCase());
        } catch (RemoteException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Register new user using existing UserService
     */
    public AuthenticationResult registerUser(String name, String email, String password, UserRole role) {
        try {
            // Validate input
            if (email == null || email.trim().isEmpty()) {
                return new AuthenticationResult(false, "Email is required", null);
            }
            
            if (password == null || password.length() < 6) {
                return new AuthenticationResult(false, "Password must be at least 6 characters", null);
            }
            
            if (name == null || name.trim().isEmpty()) {
                return new AuthenticationResult(false, "Name is required", null);
            }
            
            email = email.trim().toLowerCase();
            
            // Check if email already exists
            if (emailExists(email)) {
                return new AuthenticationResult(false, "Email already exists", null);
            }
            
            // Create new user
            User newUser = new User();
            newUser.setName(name.trim());
            newUser.setEmail(email);
            newUser.setPassword(password); // Note: In production, hash this password
            newUser.setRole(role != null ? role : UserRole.USER);
            newUser.setDate(new Timestamp(System.currentTimeMillis()));
            
            // Save user using existing UserService
            User savedUser = userService.createUser(newUser);
            if (savedUser != null) {
                return new AuthenticationResult(true, "Registration successful", savedUser);
            } else {
                return new AuthenticationResult(false, "Failed to create user account", null);
            }
            
        } catch (RemoteException e) {
            System.err.println("Registration error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Registration failed due to system error", null);
        } catch (Exception e) {
            System.err.println("Unexpected registration error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Registration failed", null);
        }
    }
    
    /**
     * Register new user with DTO
     */
    public AuthenticationResult registerUserWithDTO(String name, String email, String password, UserRole role) {
        try {
            // Validate input
            if (email == null || email.trim().isEmpty()) {
                return new AuthenticationResult(false, "Email is required", null);
            }
            
            if (password == null || password.length() < 6) {
                return new AuthenticationResult(false, "Password must be at least 6 characters", null);
            }
            
            if (name == null || name.trim().isEmpty()) {
                return new AuthenticationResult(false, "Name is required", null);
            }
            
            email = email.trim().toLowerCase();
            
            // Check if email already exists
            if (emailExists(email)) {
                return new AuthenticationResult(false, "Email already exists", null);
            }
            
            // Create new user DTO
            UserDTO userDTO = new UserDTO();
            userDTO.setName(name.trim());
            userDTO.setEmail(email);
            userDTO.setPassword(password); // Note: In production, hash this password
            userDTO.setRole(role != null ? role : UserRole.USER);
            userDTO.setDate(new Timestamp(System.currentTimeMillis()));
            
            // Save user using DTO method
            UserDTO savedUserDTO = userService.createUserDTO(userDTO);
            if (savedUserDTO != null) {
                User savedUser = convertDTOToUser(savedUserDTO);
                return new AuthenticationResult(true, "Registration successful", savedUser);
            } else {
                return new AuthenticationResult(false, "Failed to create user account", null);
            }
            
        } catch (RemoteException e) {
            System.err.println("Registration error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Registration failed due to system error", null);
        } catch (Exception e) {
            System.err.println("Unexpected registration error: " + e.getMessage());
            e.printStackTrace();
            return new AuthenticationResult(false, "Registration failed", null);
        }
    }
    
    /**
     * Get navigation destination based on user role
     */
    public String getNavigationDestination(User user) {
        if (user == null) {
            return "LOGIN";
        }
        
        UserRole role = user.getRole();
        if (role == null) {
            return "CLIENT_DASHBOARD"; // Default fallback
        }
        
        switch (role) {
            case ADMIN:
            case MANAGER:
                return "ORDER_DASHBOARD";
            case USER:
            case CLIENT:
                return "CLIENT_DASHBOARD";
            case MODERATOR:
                return "MODERATOR_DASHBOARD";
            default:
                return "CLIENT_DASHBOARD";
        }
    }
    
    /**
     * Refresh current session
     */
    public void refreshSession() {
        if (isAuthenticated()) {
            userSession.refreshSession();
        }
    }
    
    /**
     * Update current user information
     */
    public boolean updateCurrentUser(User updatedUser) {
        if (!isAuthenticated() || updatedUser == null) {
            return false;
        }
        
        try {
            boolean success = userService.updateUser(updatedUser);
            if (success) {
                userSession.updateCurrentUser(updatedUser);
            }
            return success;
        } catch (RemoteException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get user by ID (useful for admin functions)
     */
    public User getUserById(int userId) {
        try {
            return userService.getUserById(userId);
        } catch (RemoteException e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Search users by name (admin function)
     */
    public java.util.List<User> searchUsersByName(String searchTerm) {
        try {
            return userService.searchUserByName(searchTerm);
        } catch (RemoteException e) {
            System.err.println("Error searching users: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }
    
    /**
     * Convert UserDTO to User entity
     */
    private User convertDTOToUser(UserDTO dto) {
        if (dto == null) return null;
        
        User user = new User();
        user.setId(dto.getId());
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setRole(dto.getRole());
        user.setDate(dto.getDate());
        
        return user;
    }
    
    /**
     * Convert User entity to UserDTO
     */
    private UserDTO convertUserToDTO(User user) {
        if (user == null) return null;
        
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setPassword(user.getPassword());
        dto.setRole(user.getRole());
        dto.setDate(user.getDate());
        
        return dto;
    }
    
    /**
     * Authentication result class
     */
    public static class AuthenticationResult {
        private final boolean success;
        private final String message;
        private final User user;
        
        public AuthenticationResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public User getUser() {
            return user;
        }
        
        @Override
        public String toString() {
            return "AuthenticationResult{" +
                    "success=" + success +
                    ", message='" + message + '\'' +
                    ", user=" + (user != null ? user.getEmail() : "null") +
                    '}';
        }
    }
}