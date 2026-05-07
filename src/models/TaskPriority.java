package models;

/**
 * Enum for task priority levels.
 */
public enum TaskPriority {
    LOW(1),
    MEDIUM(2),
    HIGH(3);
    
    private final int value;
    
    TaskPriority(int value) {
        this.value = value;
    }
    
    public int getValue() {
        return value;
    }
    
    public static TaskPriority fromString(String priority) {
        try {
            return TaskPriority.valueOf(priority.toUpperCase());
        } catch (IllegalArgumentException e) {
            return TaskPriority.MEDIUM; // default
        }
    }
}
