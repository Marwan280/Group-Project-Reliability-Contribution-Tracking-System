package models;

/**
 * Leader class representing a project leader.
 * Leaders can create rooms, assign tasks, and manage team members.
 * Inherits from User.
 */
public class Leader extends User {
    
    private int roomsCreated;
    private int teamSize;
    
    /**
     * Constructor for Leader.
     */
    public Leader(String userId, String username, String password, String email) {
        super(userId, username, password, email, "LEADER");
        this.roomsCreated = 0;
        this.teamSize = 0;
    }
    
    // ===== Getters and Setters =====
    
    public int getRoomsCreated() {
        return roomsCreated;
    }
    
    public void incrementRoomsCreated() {
        this.roomsCreated++;
    }
    
    public int getTeamSize() {
        return teamSize;
    }
    
    public void setTeamSize(int teamSize) {
        this.teamSize = teamSize;
    }
    
    public void incrementTeamSize() {
        this.teamSize++;
    }
    
    public void decrementTeamSize() {
        if (teamSize > 0) {
            this.teamSize--;
        }
    }
    
    // ===== Override Abstract Methods =====
    
    @Override
    public String getRole() {
        return "LEADER";
    }
    
    @Override
    public boolean hasPermission(String action) {
        // Leaders have more permissions than members
        switch(action) {
            case "VIEW_TASKS":
            case "COMPLETE_TASK":
            case "VIEW_ROOM":
            case "VIEW_SCORE":
            case "CREATE_ROOM":
            case "CREATE_TASK":
            case "ASSIGN_TASK":
            case "MANAGE_ROOM":
            case "VIEW_TEAM_REPORT":
                return true;
            default:
                return false;
        }
    }
    
    @Override
    public String toString() {
        return String.format("Leader{userId='%s', username='%s', roomsCreated=%d, teamSize=%d}",
                getUserId(), getUsername(), roomsCreated, teamSize);
    }
}
