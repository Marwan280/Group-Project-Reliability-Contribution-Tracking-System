package models;

/**
 * Enum for activity types tracked in the system.
 */
public enum ActivityType {
    LOGIN("LOGIN"),
    LOGOUT("LOGOUT"),
    TASK_CREATED("TASK_CREATED"),
    TASK_ASSIGNED("TASK_ASSIGNED"),
    TASK_COMPLETED("TASK_COMPLETED"),
    ROOM_JOINED("ROOM_JOINED"),
    ROOM_LEFT("ROOM_LEFT");
    
    private final String displayName;
    
    ActivityType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public static ActivityType fromString(String activity) {
        try {
            return ActivityType.valueOf(activity.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ActivityType.LOGIN; // default
        }
    }
}
