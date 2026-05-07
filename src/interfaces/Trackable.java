package interfaces;

/**
 * Interface for objects that can track activity and contributions.
 * Implemented by classes that need to monitor and record user activity.
 */
public interface Trackable {
    
    /**
     * Get the unique identifier for this trackable entity.
     * @return the unique ID
     */
    String getId();
    
    /**
     * Get the type of activity being tracked.
     * @return activity type as a String
     */
    String getActivityType();
    
    /**
     * Record an activity event for this entity.
     * @param description brief description of the activity
     * @return true if recording was successful, false otherwise
     */
    boolean recordActivity(String description);
    
    /**
     * Get the timestamp of the last activity.
     * @return timestamp as a long (milliseconds since epoch)
     */
    long getLastActivityTime();
}
