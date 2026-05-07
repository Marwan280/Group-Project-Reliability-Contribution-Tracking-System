package models;

import interfaces.Trackable;

/**
 * Abstract base class for all users in the system.
 * Provides common attributes and methods for User types.
 * Subclasses: Member, Leader
 */
public abstract class User implements Trackable {
    
    private String userId;
    private String username;
    private String password;
    private String email;
    private long joinDate;
    private long lastLoginTime;
    private boolean isActive;
    private String userType; // "MEMBER" or "LEADER"
    
    /**
     * Constructor for User.
     */
    public User(String userId, String username, String password, String email, String userType) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.userType = userType;
        this.joinDate = System.currentTimeMillis();
        this.lastLoginTime = System.currentTimeMillis();
        this.isActive = true;
    }
    
    // ===== Getters and Setters =====
    
    public String getUserId() {
        return userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public long getJoinDate() {
        return joinDate;
    }
    
    public long getLastLoginTime() {
        return lastLoginTime;
    }
    
    public void setLastLoginTime(long lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public String getUserType() {
        return userType;
    }
    
    // ===== Trackable Interface Implementation =====
    
    @Override
    public String getId() {
        return userId;
    }
    
    @Override
    public String getActivityType() {
        return userType;
    }
    
    @Override
    public boolean recordActivity(String description) {
        // Update last login time whenever activity is recorded
        this.lastLoginTime = System.currentTimeMillis();
        return true;
    }
    
    @Override
    public long getLastActivityTime() {
        return lastLoginTime;
    }
    
    // ===== Abstract Methods =====
    
    /**
     * Get the role of this user for authorization purposes.
     * @return role as a String
     */
    public abstract String getRole();
    
    /**
     * Check if this user has permission to perform a specific action.
     * @param action the action to check
     * @return true if user has permission, false otherwise
     */
    public abstract boolean hasPermission(String action);
    
    // ===== Utility Methods =====
    
    @Override
    public String toString() {
        return String.format("User{" +
                "userId='%s', username='%s', email='%s', type='%s', active=%b}",
                userId, username, email, userType, isActive);
    }
}
