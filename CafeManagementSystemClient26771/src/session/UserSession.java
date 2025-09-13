package session;

import model.User;
import model.UserRole;
import java.sql.Timestamp;

/**
 * Manages user session information and authentication state
 * Compatible with existing User entity structure
 */
public class UserSession {
    private static UserSession instance;
    private User currentUser;
    private String sessionId;
    private Timestamp loginTime;
    private boolean isLoggedIn;
    
    // Private constructor for singleton pattern
    private UserSession() {
        this.isLoggedIn = false;
    }
    
    /**
     * Get the singleton instance of UserSession
     */
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }
    
    /**
     * Start a new user session
     */
    public void startSession(User user) {
        this.currentUser = user;
        this.sessionId = generateSessionId();
        this.loginTime = new Timestamp(System.currentTimeMillis());
        this.isLoggedIn = true;
        
        String roleString = user.getRole() != null ? user.getRole().toString() : "UNKNOWN";
        System.out.println("Session started for user: " + user.getEmail() + " with role: " + roleString);
    }
    
    /**
     * End the current user session
     */
    public void endSession() {
        this.currentUser = null;
        this.sessionId = null;
        this.loginTime = null;
        this.isLoggedIn = false;
        
        System.out.println("Session ended");
    }
    
    /**
     * Check if user is currently logged in
     */
    public boolean isLoggedIn() {
        return isLoggedIn && currentUser != null;
    }
    
    /**
     * Get current logged-in user
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Get current user's ID
     */
    public int getCurrentUserId() {
        return isLoggedIn() ? currentUser.getId() : -1;
    }
    
    /**
     * Get current user's role as enum
     */
    public UserRole getCurrentUserRole() {
        return isLoggedIn() ? currentUser.getRole() : null;
    }
    
    /**
     * Get current user's role as string
     */
    public String getCurrentUserRoleString() {
        UserRole role = getCurrentUserRole();
        return role != null ? role.toString() : null;
    }
    
    /**
     * Get current user's email
     */
    public String getCurrentUserEmail() {
        return isLoggedIn() ? currentUser.getEmail() : null;
    }
    
    /**
     * Get current user's name
     */
    public String getCurrentUserName() {
        return isLoggedIn() ? currentUser.getName() : null;
    }
    
    /**
     * Check if current user has specific role (accepts enum)
     */
    public boolean hasRole(UserRole role) {
        if (!isLoggedIn() || role == null) {
            return false;
        }
        return currentUser.getRole() == role;
    }
    
    /**
     * Check if current user has specific role by string
     */
    public boolean hasRole(String roleString) {
        if (!isLoggedIn() || roleString == null) {
            return false;
        }
        
        UserRole currentRole = currentUser.getRole();
        if (currentRole == null) {
            return false;
        }
        
        // Use the existing hasRole method from User class
        return currentUser.hasRole(roleString);
    }
    
    /**
     * Check if current user is admin
     */
    public boolean isAdmin() {
        return isLoggedIn() && currentUser.isAdmin();
    }
    
    /**
     * Check if current user is manager
     */
    public boolean isManager() {
        return isLoggedIn() && currentUser.isManager();
    }
    
    /**
     * Check if current user is moderator
     */
    public boolean isModerator() {
        return isLoggedIn() && currentUser.isModerator();
    }
    
    /**
     * Check if current user is regular user
     */
    public boolean isUser() {
        return isLoggedIn() && currentUser.isUser();
    }
    
    /**
     * Check if current user has admin or manager privileges
     */
    public boolean hasAdminOrManagerRole() {
        return isAdmin() || isManager();
    }
    
    /**
     * Check if current user has moderator or higher privileges
     */
    public boolean hasModeratorOrHigherRole() {
        return isAdmin() || isManager() || isModerator();
    }
    
    /**
     * Get session ID
     */
    public String getSessionId() {
        return sessionId;
    }
    
    /**
     * Get login time
     */
    public Timestamp getLoginTime() {
        return loginTime;
    }
    
    /**
     * Get session duration in minutes
     */
    public long getSessionDurationMinutes() {
        if (loginTime == null) return 0;
        return (System.currentTimeMillis() - loginTime.getTime()) / (1000 * 60);
    }
    
    /**
     * Check if session is valid (not expired)
     */
    public boolean isSessionValid() {
        if (!isLoggedIn()) return false;
        
        // Session expires after 8 hours (480 minutes)
        long maxSessionMinutes = 480;
        return getSessionDurationMinutes() < maxSessionMinutes;
    }
    
    /**
     * Refresh session (extend expiry)
     */
    public void refreshSession() {
        if (isLoggedIn()) {
            this.loginTime = new Timestamp(System.currentTimeMillis());
        }
    }
    
    /**
     * Generate a unique session ID
     */
    private String generateSessionId() {
        return "SESSION_" + System.currentTimeMillis() + "_" + 
               (int)(Math.random() * 10000);
    }
    
    /**
     * Validate session and auto-logout if expired
     */
    public boolean validateSession() {
        if (!isSessionValid()) {
            endSession();
            return false;
        }
        return true;
    }
    
    /**
     * Get user role display name
     */
    public String getRoleDisplayName() {
        UserRole role = getCurrentUserRole();
        return role != null ? role.getDisplayName() : "Guest";
    }
    
    /**
     * Check if current user can access admin features
     */
    public boolean canAccessAdminFeatures() {
        return isLoggedIn() && isAdmin();
    }
    
    /**
     * Check if current user can access manager features
     */
    public boolean canAccessManagerFeatures() {
        return isLoggedIn() && (isAdmin() || isManager());
    }
    
    /**
     * Check if current user can access moderator features
     */
    public boolean canAccessModeratorFeatures() {
        return isLoggedIn() && (isAdmin() || isManager() || isModerator());
    }
    
    /**
     * Check if current user can access user features
     */
    public boolean canAccessUserFeatures() {
        return isLoggedIn(); // All logged-in users can access basic features
    }
    
    /**
     * Get navigation destination based on user role
     */
    public String getNavigationDestination() {
        if (!isLoggedIn()) {
            return "LOGIN";
        }
        
        UserRole role = getCurrentUserRole();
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
                return "MODERATOR_DASHBOARD"; // You can add this if needed
            default:
                return "CLIENT_DASHBOARD";
        }
    }
    
    /**
     * Check if user can perform specific action
     */
    public boolean canPerformAction(String action) {
        if (!isLoggedIn()) {
            return false;
        }
        
        UserRole role = getCurrentUserRole();
        if (role == null) {
            return false;
        }
        
        switch (action.toUpperCase()) {
            case "VIEW_ORDERS":
                return role == UserRole.ADMIN || role == UserRole.MANAGER;
            case "MANAGE_USERS":
                return role == UserRole.ADMIN;
            case "VIEW_REPORTS":
                return role == UserRole.ADMIN || role == UserRole.MANAGER;
            case "PLACE_ORDER":
                return true; // All logged-in users can place orders
            case "VIEW_MENU":
                return true; // All users can view menu
            case "MANAGE_PRODUCTS":
                return role == UserRole.ADMIN || role == UserRole.MANAGER;
            case "SYSTEM_SETTINGS":
                return role == UserRole.ADMIN;
            case "MODERATE_CONTENT":
                return role == UserRole.ADMIN || role == UserRole.MANAGER || role == UserRole.MODERATOR;
            default:
                return false;
        }
    }
    
    /**
     * Get available menu items based on user role
     */
    public String[] getAvailableMenuItems() {
        if (!isLoggedIn()) {
            return new String[]{"Login", "View Menu"};
        }
        
        UserRole role = getCurrentUserRole();
        if (role == null) {
            return new String[]{"Profile", "Logout"};
        }
        
        switch (role) {
            case ADMIN:
                return new String[]{
                    "Dashboard", "Order Management", "User Management", 
                    "Reports", "System Settings", "Profile", "Logout"
                };
            case MANAGER:
                return new String[]{
                    "Dashboard", "Order Management", "Reports", 
                    "Menu Management", "Profile", "Logout"
                };
            case MODERATOR:
                return new String[]{
                    "Dashboard", "Content Moderation", "Reports", 
                    "Profile", "Logout"
                };
            case USER:
            case CLIENT:
                return new String[]{
                    "Menu", "Place Order", "Order History", 
                    "Profile", "Logout"
                };
            default:
                return new String[]{"Profile", "Logout"};
        }
    }
    
    /**
     * Update current user information
     */
    public void updateCurrentUser(User updatedUser) {
        if (isLoggedIn() && updatedUser != null && 
            updatedUser.getId() == currentUser.getId()) {
            this.currentUser = updatedUser;
            System.out.println("Current user information updated");
        }
    }
    
    /**
     * Check if session belongs to specific user
     */
    public boolean belongsToUser(int userId) {
        return isLoggedIn() && currentUser.getId() == userId;
    }
    
    /**
     * Get session info for logging/debugging
     */
    public String getSessionInfo() {
        if (!isLoggedIn()) {
            return "No active session";
        }
        
        return String.format("Session{userId=%d, email=%s, role=%s, duration=%d min}", 
                           currentUser.getId(), 
                           currentUser.getEmail(), 
                           getCurrentUserRoleString(),
                           getSessionDurationMinutes());
    }
    
    @Override
    public String toString() {
        if (!isLoggedIn()) {
            return "UserSession{Not logged in}";
        }
        
        String roleString = currentUser.getRole() != null ? 
                           currentUser.getRole().toString() : "UNKNOWN";
        
        return "UserSession{" +
                "user=" + currentUser.getEmail() +
                ", role=" + roleString +
                ", sessionId='" + sessionId + '\'' +
                ", loginTime=" + loginTime +
                ", duration=" + getSessionDurationMinutes() + " minutes" +
                '}';
    }
}