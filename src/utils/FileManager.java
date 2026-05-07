package utils;

import models.*;
import exceptions.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * FileManager class for managing persistent file storage in CSV format.
 * Handles reading and writing users, tasks, rooms, and activity logs.
 */
public class FileManager {
    
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = "data/users.csv";
    private static final String TASKS_FILE = "data/tasks.csv";
    private static final String ROOMS_FILE = "data/rooms.csv";
    private static final String LOGS_FILE = "data/activity_logs.csv";
    private static final String DELIMITER = ",";
    
    // Locks for thread-safe file operations
    private static final Object USERS_LOCK = new Object();
    private static final Object TASKS_LOCK = new Object();
    private static final Object ROOMS_LOCK = new Object();
    private static final Object LOGS_LOCK = new Object();
    
    /**
     * Initialize the file system - create directories and files if needed.
     * @throws FileStorageException if initialization fails
     */
    public static void initializeFileSystem() throws FileStorageException {
        try {
            // Create data directory
            Files.createDirectories(Paths.get(DATA_DIR));
            
            // Create CSV files with headers if they don't exist
            createFileIfNotExists(USERS_FILE, "userId,username,password,email,joinDate,lastLoginTime,isActive,userType");
            createFileIfNotExists(TASKS_FILE, "taskId,title,description,createdBy,createdDate,dueDate,assignedTo,status,completionDate,priority,roomId");
            createFileIfNotExists(ROOMS_FILE, "roomId,roomName,description,leaderId,createdDate,memberIds,taskIds,isActive,maxMembers");
            createFileIfNotExists(LOGS_FILE, "logId,userId,roomId,activityType,description,timestamp");
            
            System.out.println("[FileManager] File system initialized successfully");
        } catch (IOException e) {
            throw new FileStorageException("Failed to initialize file system", e);
        }
    }
    
    /**
     * Create a file with header if it doesn't exist.
     */
    private static void createFileIfNotExists(String filePath, String header) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.createFile(path);
            Files.write(path, (header + "\n").getBytes());
        }
    }
    
    // ===== USER OPERATIONS =====
    
    /**
     * Save a user to file.
     * @param user the user to save
     * @throws FileStorageException if save fails
     */
    public static void saveUser(User user) throws FileStorageException {
        synchronized(USERS_LOCK) {
            try {
                String userData = String.format("%s,%s,%s,%s,%d,%d,%b,%s",
                        user.getUserId(),
                        user.getUsername(),
                        user.getPassword(),
                        user.getEmail(),
                        user.getJoinDate(),
                        user.getLastLoginTime(),
                        user.isActive(),
                        user.getUserType());
                
                // Append to file
                Files.write(Paths.get(USERS_FILE), (userData + "\n").getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new FileStorageException("Failed to save user: " + user.getUsername(), e);
            }
        }
    }
    
    /**
     * Update a user in file.
     * @param user the user to update
     * @throws FileStorageException if update fails
     */
    public static void updateUser(User user) throws FileStorageException {
        synchronized(USERS_LOCK) {
            try {
                List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
                List<String> updated = new ArrayList<>();
                updated.add(lines.get(0)); // Keep header
                
                String userData = String.format("%s,%s,%s,%s,%d,%d,%b,%s",
                        user.getUserId(),
                        user.getUsername(),
                        user.getPassword(),
                        user.getEmail(),
                        user.getJoinDate(),
                        user.getLastLoginTime(),
                        user.isActive(),
                        user.getUserType());
                
                boolean found = false;
                for (int i = 1; i < lines.size(); i++) {
                    String line = lines.get(i);
                    if (line.startsWith(user.getUserId() + ",")) {
                        updated.add(userData);
                        found = true;
                    } else {
                        updated.add(line);
                    }
                }
                
                if (found) {
                    Files.write(Paths.get(USERS_FILE), updated);
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to update user: " + user.getUsername(), e);
            }
        }
    }
    
    /**
     * Load all users from file.
     * @return list of users
     * @throws FileStorageException if load fails
     */
    public static List<User> loadAllUsers() throws FileStorageException {
        synchronized(USERS_LOCK) {
            List<User> users = new ArrayList<>();
            try {
                List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
                for (int i = 1; i < lines.size(); i++) { // Skip header
                    String line = lines.get(i).trim();
                    if (line.isEmpty()) continue;
                    
                    String[] parts = line.split(",");
                    if (parts.length >= 8) {
                        String userId = parts[0];
                        String username = parts[1];
                        String password = parts[2];
                        String email = parts[3];
                        String userType = parts[7];
                        
                        User user;
                        if ("MEMBER".equals(userType)) {
                            user = new Member(userId, username, password, email);
                        } else {
                            user = new Leader(userId, username, password, email);
                        }
                        
                        // Restore state
                        user.setLastLoginTime(Long.parseLong(parts[5]));
                        user.setActive(Boolean.parseBoolean(parts[6]));
                        
                        users.add(user);
                    }
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to load users", e);
            }
            return users;
        }
    }
    
    /**
     * Find a user by username.
     * @param username the username to search for
     * @return the user if found, null otherwise
     * @throws FileStorageException if operation fails
     */
    public static User findUserByUsername(String username) throws FileStorageException {
        synchronized(USERS_LOCK) {
            try {
                List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
                for (int i = 1; i < lines.size(); i++) {
                    String line = lines.get(i).trim();
                    if (line.isEmpty()) continue;
                    
                    String[] parts = line.split(",");
                    if (parts.length >= 2 && username.equals(parts[1])) {
                        String userId = parts[0];
                        String password = parts[2];
                        String email = parts[3];
                        String userType = parts[7];
                        
                        User user;
                        if ("MEMBER".equals(userType)) {
                            user = new Member(userId, username, password, email);
                        } else {
                            user = new Leader(userId, username, password, email);
                        }
                        
                        user.setLastLoginTime(Long.parseLong(parts[5]));
                        user.setActive(Boolean.parseBoolean(parts[6]));
                        return user;
                    }
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to search for user", e);
            }
            return null;
        }
    }
    
    // ===== ROOM OPERATIONS =====
    
    /**
     * Save a room to file.
     * @param room the room to save
     * @throws FileStorageException if save fails
     */
    public static void saveRoom(ProjectRoom room) throws FileStorageException {
        synchronized(ROOMS_LOCK) {
            try {
                String memberIds = String.join(";", room.getMemberIds());
                String taskIds = String.join(";", room.getTaskIds());
                
                String roomData = String.format("%s,%s,%s,%s,%d,%s,%s,%b,%d",
                        room.getRoomId(),
                        room.getRoomName(),
                        room.getDescription(),
                        room.getLeaderId(),
                        room.getCreatedDate(),
                        memberIds,
                        taskIds,
                        room.isActive(),
                        room.getMaxMembers());
                
                Files.write(Paths.get(ROOMS_FILE), (roomData + "\n").getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new FileStorageException("Failed to save room", e);
            }
        }
    }
    
    /**
     * Update a room in file.
     * @param room the room to update
     * @throws FileStorageException if update fails
     */
    public static void updateRoom(ProjectRoom room) throws FileStorageException {
        synchronized(ROOMS_LOCK) {
            try {
                List<String> lines = Files.readAllLines(Paths.get(ROOMS_FILE));
                List<String> updated = new ArrayList<>();
                updated.add(lines.get(0)); // Keep header
                
                String memberIds = String.join(";", room.getMemberIds());
                String taskIds = String.join(";", room.getTaskIds());
                
                String roomData = String.format("%s,%s,%s,%s,%d,%s,%s,%b,%d",
                        room.getRoomId(),
                        room.getRoomName(),
                        room.getDescription(),
                        room.getLeaderId(),
                        room.getCreatedDate(),
                        memberIds,
                        taskIds,
                        room.isActive(),
                        room.getMaxMembers());
                
                boolean found = false;
                for (int i = 1; i < lines.size(); i++) {
                    String line = lines.get(i);
                    if (line.startsWith(room.getRoomId() + ",")) {
                        updated.add(roomData);
                        found = true;
                    } else {
                        updated.add(line);
                    }
                }
                
                if (found) {
                    Files.write(Paths.get(ROOMS_FILE), updated);
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to update room", e);
            }
        }
    }
    
    /**
     * Load all rooms from file.
     * @return list of rooms
     * @throws FileStorageException if load fails
     */
    public static List<ProjectRoom> loadAllRooms() throws FileStorageException {
        synchronized(ROOMS_LOCK) {
            List<ProjectRoom> rooms = new ArrayList<>();
            try {
                List<String> lines = Files.readAllLines(Paths.get(ROOMS_FILE));
                for (int i = 1; i < lines.size(); i++) {
                    String line = lines.get(i).trim();
                    if (line.isEmpty()) continue;
                    
                    String[] parts = line.split(",");
                    if (parts.length >= 9) {
                        String roomId = parts[0];
                        String roomName = parts[1];
                        String description = parts[2];
                        String leaderId = parts[3];
                        
                        ProjectRoom room = new ProjectRoom(roomId, roomName, description, leaderId);
                        
                        // Restore members
                        if (!parts[5].isEmpty()) {
                            String[] members = parts[5].split(";");
                            for (String memberId : members) {
                                if (!memberId.isEmpty() && !memberId.equals(leaderId)) {
                                    room.addMember(memberId);
                                }
                            }
                        }
                        
                        // Restore tasks
                        if (!parts[6].isEmpty()) {
                            String[] tasks = parts[6].split(";");
                            for (String taskId : tasks) {
                                if (!taskId.isEmpty()) {
                                    room.addTask(taskId);
                                }
                            }
                        }
                        
                        room.setActive(Boolean.parseBoolean(parts[7]));
                        room.setMaxMembers(Integer.parseInt(parts[8]));
                        
                        rooms.add(room);
                    }
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to load rooms", e);
            }
            return rooms;
        }
    }
    
    // ===== TASK OPERATIONS =====
    
    /**
     * Save a task to file.
     * @param task the task to save
     * @throws FileStorageException if save fails
     */
    public static void saveTask(Task task) throws FileStorageException {
        synchronized(TASKS_LOCK) {
            try {
                String taskData = String.format("%s,%s,%s,%s,%d,%d,%s,%s,%d,%s,%s",
                        task.getTaskId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getCreatedByUserId(),
                        task.getCreatedDate(),
                        task.getDueDate(),
                        task.getAssignedToUserId() != null ? task.getAssignedToUserId() : "",
                        task.getStatus().getDisplayName(),
                        task.getCompletionDate(),
                        task.getPriority().toString(),
                        task.getRoomId());
                
                Files.write(Paths.get(TASKS_FILE), (taskData + "\n").getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new FileStorageException("Failed to save task", e);
            }
        }
    }
    
    /**
     * Update a task in file.
     * @param task the task to update
     * @throws FileStorageException if update fails
     */
    public static void updateTask(Task task) throws FileStorageException {
        synchronized(TASKS_LOCK) {
            try {
                List<String> lines = Files.readAllLines(Paths.get(TASKS_FILE));
                List<String> updated = new ArrayList<>();
                updated.add(lines.get(0)); // Keep header
                
                String taskData = String.format("%s,%s,%s,%s,%d,%d,%s,%s,%d,%s,%s",
                        task.getTaskId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getCreatedByUserId(),
                        task.getCreatedDate(),
                        task.getDueDate(),
                        task.getAssignedToUserId() != null ? task.getAssignedToUserId() : "",
                        task.getStatus().getDisplayName(),
                        task.getCompletionDate(),
                        task.getPriority().toString(),
                        task.getRoomId());
                
                boolean found = false;
                for (int i = 1; i < lines.size(); i++) {
                    String line = lines.get(i);
                    if (line.startsWith(task.getTaskId() + ",")) {
                        updated.add(taskData);
                        found = true;
                    } else {
                        updated.add(line);
                    }
                }
                
                if (found) {
                    Files.write(Paths.get(TASKS_FILE), updated);
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to update task", e);
            }
        }
    }
    
    /**
     * Load all tasks from file.
     * @return list of tasks
     * @throws FileStorageException if load fails
     */
    public static List<Task> loadAllTasks() throws FileStorageException {
        synchronized(TASKS_LOCK) {
            List<Task> tasks = new ArrayList<>();
            try {
                List<String> lines = Files.readAllLines(Paths.get(TASKS_FILE));
                for (int i = 1; i < lines.size(); i++) {
                    String line = lines.get(i).trim();
                    if (line.isEmpty()) continue;
                    
                    String[] parts = line.split(",");
                    if (parts.length >= 11) {
                        String taskId = parts[0];
                        String title = parts[1];
                        String description = parts[2];
                        String createdBy = parts[3];
                        long dueDate = Long.parseLong(parts[5]);
                        String roomId = parts[10];
                        
                        Task task = new Task(taskId, title, description, createdBy, dueDate, roomId);
                        
                        // Restore state
                        if (!parts[6].isEmpty()) {
                            task.setAssignedToUserId(parts[6]);
                        }
                        task.setStatus(TaskStatus.fromString(parts[7]));
                        task.setPriority(TaskPriority.fromString(parts[9]));
                        
                        tasks.add(task);
                    }
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to load tasks", e);
            }
            return tasks;
        }
    }
    
    // ===== ACTIVITY LOG OPERATIONS =====
    
    /**
     * Save an activity log entry to file.
     * @param log the activity log to save
     * @throws FileStorageException if save fails
     */
    public static void saveActivityLog(ActivityLog log) throws FileStorageException {
        synchronized(LOGS_LOCK) {
            try {
                String logData = log.toCSVString();
                Files.write(Paths.get(LOGS_FILE), (logData + "\n").getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new FileStorageException("Failed to save activity log", e);
            }
        }
    }
    
    /**
     * Load activity logs for a specific user.
     * @param userId the user ID to load logs for
     * @param daysBack how many days back to load (0 for all)
     * @return list of activity logs
     * @throws FileStorageException if load fails
     */
    public static List<ActivityLog> loadActivityLogs(String userId, int daysBack) throws FileStorageException {
        synchronized(LOGS_LOCK) {
            List<ActivityLog> logs = new ArrayList<>();
            try {
                List<String> lines = Files.readAllLines(Paths.get(LOGS_FILE));
                long cutoffTime = System.currentTimeMillis() - (daysBack * 24L * 60 * 60 * 1000);
                
                for (int i = 1; i < lines.size(); i++) {
                    String line = lines.get(i).trim();
                    if (line.isEmpty()) continue;
                    
                    String[] parts = line.split(",");
                    if (parts.length >= 6 && userId.equals(parts[1])) {
                        long timestamp = Long.parseLong(parts[5]);
                        if (daysBack == 0 || timestamp > cutoffTime) {
                            String logId = parts[0];
                            String roomId = parts[2];
                            ActivityType activityType = ActivityType.fromString(parts[3]);
                            String description = parts[4];
                            
                            ActivityLog log = new ActivityLog(logId, userId, roomId, activityType, description);
                            logs.add(log);
                        }
                    }
                }
            } catch (IOException e) {
                throw new FileStorageException("Failed to load activity logs", e);
            }
            return logs;
        }
    }
}
