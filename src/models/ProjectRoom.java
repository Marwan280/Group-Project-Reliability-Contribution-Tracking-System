package models;

import java.util.*;

/**
 * ProjectRoom class representing a project collaboration room.
 * Rooms are created by leaders and contain members and tasks.
 */
public class ProjectRoom {
    
    private String roomId;
    private String roomName;
    private String description;
    private String leaderId;
    private long createdDate;
    private List<String> memberIds; // List of user IDs
    private List<String> taskIds; // List of task IDs
    private boolean isActive;
    private int maxMembers; // Maximum members allowed
    
    /**
     * Constructor for ProjectRoom.
     */
    public ProjectRoom(String roomId, String roomName, String description, String leaderId) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.description = description;
        this.leaderId = leaderId;
        this.createdDate = System.currentTimeMillis();
        this.memberIds = new ArrayList<>();
        this.taskIds = new ArrayList<>();
        this.isActive = true;
        this.maxMembers = 10; // Default max members
        
        // Add the leader as the first member
        this.memberIds.add(leaderId);
    }
    
    // ===== Getters and Setters =====
    
    public String getRoomId() {
        return roomId;
    }
    
    public String getRoomName() {
        return roomName;
    }
    
    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLeaderId() {
        return leaderId;
    }
    
    public long getCreatedDate() {
        return createdDate;
    }
    
    public List<String> getMemberIds() {
        return new ArrayList<>(memberIds); // Return copy for safety
    }
    
    public int getMemberCount() {
        return memberIds.size();
    }
    
    public List<String> getTaskIds() {
        return new ArrayList<>(taskIds); // Return copy for safety
    }
    
    public int getTaskCount() {
        return taskIds.size();
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public int getMaxMembers() {
        return maxMembers;
    }
    
    public void setMaxMembers(int maxMembers) {
        this.maxMembers = maxMembers;
    }
    
    // ===== Member Management =====
    
    /**
     * Add a member to this room.
     * @param userId the ID of the user to add
     * @return true if successfully added, false if already a member or room full
     */
    public synchronized boolean addMember(String userId) {
        if (memberIds.contains(userId)) {
            return false; // Already a member
        }
        if (memberIds.size() >= maxMembers) {
            return false; // Room is full
        }
        return memberIds.add(userId);
    }
    
    /**
     * Remove a member from this room.
     * @param userId the ID of the user to remove
     * @return true if successfully removed, false otherwise
     */
    public synchronized boolean removeMember(String userId) {
        if (userId.equals(leaderId)) {
            return false; // Cannot remove the leader
        }
        return memberIds.remove(userId);
    }
    
    /**
     * Check if a user is a member of this room.
     * @param userId the ID of the user to check
     * @return true if the user is a member, false otherwise
     */
    public boolean isMember(String userId) {
        return memberIds.contains(userId);
    }
    
    /**
     * Check if this room has space for more members.
     * @return true if there is space, false otherwise
     */
    public boolean hasSpace() {
        return memberIds.size() < maxMembers;
    }
    
    // ===== Task Management =====
    
    /**
     * Add a task to this room.
     * @param taskId the ID of the task to add
     * @return true if successfully added, false if already exists
     */
    public synchronized boolean addTask(String taskId) {
        if (taskIds.contains(taskId)) {
            return false;
        }
        return taskIds.add(taskId);
    }
    
    /**
     * Remove a task from this room.
     * @param taskId the ID of the task to remove
     * @return true if successfully removed, false otherwise
     */
    public synchronized boolean removeTask(String taskId) {
        return taskIds.remove(taskId);
    }
    
    /**
     * Check if a task belongs to this room.
     * @param taskId the ID of the task to check
     * @return true if the task is in this room, false otherwise
     */
    public boolean hasTask(String taskId) {
        return taskIds.contains(taskId);
    }
    
    @Override
    public String toString() {
        return String.format("ProjectRoom{id='%s', name='%s', leader='%s', members=%d, tasks=%d, active=%b}",
                roomId, roomName, leaderId, memberIds.size(), taskIds.size(), isActive);
    }
}
