package models;

/**
 * Task class representing a project task.
 * Tasks are created by leaders and assigned to members within a project room.
 */
public class Task {
    
    private String taskId;
    private String title;
    private String description;
    private String createdByUserId; // Leader who created the task
    private long createdDate;
    private long dueDate;
    private String assignedToUserId; // Member assigned to complete this task
    private TaskStatus status;
    private TaskPriority priority;
    private long completionDate;
    private String roomId; // Room this task belongs to
    
    /**
     * Constructor for Task.
     */
    public Task(String taskId, String title, String description, String createdByUserId, 
                long dueDate, String roomId) {
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.createdByUserId = createdByUserId;
        this.createdDate = System.currentTimeMillis();
        this.dueDate = dueDate;
        this.roomId = roomId;
        this.status = TaskStatus.PENDING;
        this.priority = TaskPriority.MEDIUM;
        this.assignedToUserId = null;
        this.completionDate = -1;
    }
    
    // ===== Getters and Setters =====
    
    public String getTaskId() {
        return taskId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getCreatedByUserId() {
        return createdByUserId;
    }
    
    public long getCreatedDate() {
        return createdDate;
    }
    
    public long getDueDate() {
        return dueDate;
    }
    
    public String getAssignedToUserId() {
        return assignedToUserId;
    }
    
    public void setAssignedToUserId(String assignedToUserId) {
        this.assignedToUserId = assignedToUserId;
        if (assignedToUserId != null) {
            this.status = TaskStatus.ASSIGNED;
        }
    }
    
    public TaskStatus getStatus() {
        return status;
    }
    
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
    
    public TaskPriority getPriority() {
        return priority;
    }
    
    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }
    
    public long getCompletionDate() {
        return completionDate;
    }
    
    public String getRoomId() {
        return roomId;
    }
    
    // ===== Business Logic =====
    
    /**
     * Mark this task as completed.
     * @return true if successfully completed, false otherwise
     */
    public boolean completeTask() {
        if (status == TaskStatus.COMPLETED) {
            return false; // Already completed
        }
        this.status = TaskStatus.COMPLETED;
        this.completionDate = System.currentTimeMillis();
        return true;
    }
    
    /**
     * Check if this task is overdue.
     * @return true if current time is past due date and task is not completed
     */
    public boolean isOverdue() {
        if (status == TaskStatus.COMPLETED) {
            return false;
        }
        return System.currentTimeMillis() > dueDate;
    }
    
    /**
     * Check if this task is assigned to someone.
     * @return true if assigned, false otherwise
     */
    public boolean isAssigned() {
        return assignedToUserId != null && !assignedToUserId.isEmpty();
    }
    
    /**
     * Get the time remaining until due date in milliseconds.
     * @return milliseconds until due date (negative if overdue)
     */
    public long getTimeRemaining() {
        return dueDate - System.currentTimeMillis();
    }
    
    @Override
    public String toString() {
        return String.format("Task{id='%s', title='%s', status=%s, priority=%s, assignedTo='%s'}",
                taskId, title, status.getDisplayName(), priority, assignedToUserId);
    }
}
