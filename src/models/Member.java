package models;

/**
 * Member class representing a regular project member.
 * Members can join rooms, work on tasks, and contribute to projects.
 * Inherits from User.
 */
public class Member extends User {
    
    private int tasksCompleted;
    private int tasksAssigned;
    private double reliabilityScore;
    
    /**
     * Constructor for Member.
     */
    public Member(String userId, String username, String password, String email) {
        super(userId, username, password, email, "MEMBER");
        this.tasksCompleted = 0;
        this.tasksAssigned = 0;
        this.reliabilityScore = 50.0; // Initial score
    }
    
    // ===== Getters and Setters =====
    
    public int getTasksCompleted() {
        return tasksCompleted;
    }
    
    public void incrementTasksCompleted() {
        this.tasksCompleted++;
    }
    
    public int getTasksAssigned() {
        return tasksAssigned;
    }
    
    public void incrementTasksAssigned() {
        this.tasksAssigned++;
    }
    
    public double getReliabilityScore() {
        return reliabilityScore;
    }
    
    public void setReliabilityScore(double reliabilityScore) {
        this.reliabilityScore = reliabilityScore;
    }
    
    /**
     * Calculate the completion rate for this member.
     * @return completion rate as a percentage (0-100)
     */
    public double getCompletionRate() {
        if (tasksAssigned == 0) {
            return 0.0;
        }
        return (tasksCompleted / (double) tasksAssigned) * 100.0;
    }
    
    // ===== Override Abstract Methods =====
    
    @Override
    public String getRole() {
        return "MEMBER";
    }
    
    @Override
    public boolean hasPermission(String action) {
        // Members can perform limited actions
        switch(action) {
            case "VIEW_TASKS":
            case "COMPLETE_TASK":
            case "VIEW_ROOM":
            case "VIEW_SCORE":
                return true;
            default:
                return false;
        }
    }
    
    @Override
    public String toString() {
        return String.format("Member{userId='%s', username='%s', completed=%d, assigned=%d, score=%.2f}",
                getUserId(), getUsername(), tasksCompleted, tasksAssigned, reliabilityScore);
    }
}
