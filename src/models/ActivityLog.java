package models;

/**
 * ActivityLog class for recording user activities in the system.
 * Tracks when users perform important actions like completing tasks or logging in.
 */
public class ActivityLog {
    
    private String logId;
    private String userId;
    private String roomId;
    private ActivityType activityType;
    private String description;
    private long timestamp;
    
    /**
     * Constructor for ActivityLog.
     */
    public ActivityLog(String logId, String userId, String roomId, ActivityType activityType, String description) {
        this.logId = logId;
        this.userId = userId;
        this.roomId = roomId;
        this.activityType = activityType;
        this.description = description;
        this.timestamp = System.currentTimeMillis();
    }
    
    // ===== Getters =====
    
    public String getLogId() {
        return logId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getRoomId() {
        return roomId;
    }
    
    public ActivityType getActivityType() {
        return activityType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    /**
     * Get the time elapsed since this activity was recorded.
     * @return milliseconds elapsed since activity
     */
    public long getTimeElapsed() {
        return System.currentTimeMillis() - timestamp;
    }
    
    /**
     * Convert timestamp to a readable date format.
     * @return date string in format: HH:mm:ss
     */
    public String getTimeString() {
        java.util.Date date = new java.util.Date(timestamp);
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss");
        return sdf.format(date);
    }
    
    @Override
    public String toString() {
        return String.format("ActivityLog{id='%s', user='%s', room='%s', type=%s, time=%s}",
                logId, userId, roomId, activityType.getDisplayName(), getTimeString());
    }
    
    /**
     * Convert to CSV format for file storage.
     * @return CSV formatted string
     */
    public String toCSVString() {
        return String.format("%s,%s,%s,%s,%s,%d",
                logId, userId, roomId, activityType.getDisplayName(), description, timestamp);
    }
}
