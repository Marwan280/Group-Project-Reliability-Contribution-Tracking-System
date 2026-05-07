package server;

import models.*;
import utils.*;
import exceptions.*;
import java.io.*;
import java.net.*;

/**
 * ClientHandler class for handling individual client connections.
 * 
 * Each ClientHandler:
 * - Runs in its own thread (managed by ExecutorService)
 * - Reads commands from a connected client
 * - Processes commands and updates server state
 * - Sends responses back to the client
 * - Handles disconnection gracefully
 */
public class ClientHandler implements Runnable {
    
    private Socket socket;
    private Server server;
    private PrintWriter out;
    private BufferedReader in;
    private String currentUserId;
    private boolean isConnected;
    
    /**
     * Constructor for ClientHandler.
     * @param socket the client socket
     * @param server reference to the server
     */
    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.currentUserId = null;
        this.isConnected = true;
    }
    
    /**
     * Main run method - handles client communication.
     */
    @Override
    public void run() {
        try {
            // Initialize streams
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            System.out.println("[ClientHandler] Connection established for " + socket.getInetAddress().getHostAddress());
            
            // Send welcome message
            sendMessage("SUCCESS|Welcome to Group Project Reliability & Contribution Tracking System");
            
            // Read and process commands indefinitely
            String command;
            while (isConnected && (command = in.readLine()) != null) {
                processCommand(command);
            }
            
        } catch (IOException e) {
            if (isConnected) {
                System.out.println("[ClientHandler] Error: " + e.getMessage());
            }
        } finally {
            closeConnection();
        }
    }
    
    /**
     * Process a client command.
     * @param commandString the raw command string
     */
    private void processCommand(String commandString) {
        try {
            System.out.println("[ClientHandler] Received: " + commandString);
            
            // Parse command
            String[] parts = CommandParser.parseCommand(commandString);
            String command = CommandParser.getCommand(parts);
            
            // Validate command
            if (!CommandParser.isValidCommand(command)) {
                sendMessage("ERROR|INVALID_COMMAND|" + command + " is not a valid command");
                return;
            }
            
            // Route to appropriate handler
            switch(command) {
                case CommandParser.REGISTER:
                    handleRegister(parts);
                    break;
                case CommandParser.LOGIN:
                    handleLogin(parts);
                    break;
                case CommandParser.LOGOUT:
                    handleLogout(parts);
                    break;
                case CommandParser.CREATE_ROOM:
                    handleCreateRoom(parts);
                    break;
                case CommandParser.JOIN_ROOM:
                    handleJoinRoom(parts);
                    break;
                case CommandParser.LEAVE_ROOM:
                    handleLeaveRoom(parts);
                    break;
                case CommandParser.CREATE_TASK:
                    handleCreateTask(parts);
                    break;
                case CommandParser.ASSIGN_TASK:
                    handleAssignTask(parts);
                    break;
                case CommandParser.COMPLETE_TASK:
                    handleCompleteTask(parts);
                    break;
                case CommandParser.VIEW_TASKS:
                    handleViewTasks(parts);
                    break;
                case CommandParser.VIEW_SCORE:
                    handleViewScore(parts);
                    break;
                case CommandParser.VIEW_ACTIVITY:
                    handleViewActivity(parts);
                    break;
                case CommandParser.VIEW_ROOMS:
                    handleViewRooms(parts);
                    break;
                case CommandParser.GET_ROOM_MEMBERS:
                    handleGetRoomMembers(parts);
                    break;
                default:
                    sendMessage("ERROR|UNKNOWN_COMMAND|" + command);
            }
        } catch (Exception e) {
            System.out.println("[ClientHandler] Error processing command: " + e.getMessage());
            sendMessage("ERROR|SERVER_ERROR|" + e.getMessage());
        }
    }
    
    // ===== COMMAND HANDLERS =====
    
    /**
     * Handle REGISTER command.
     * Format: REGISTER|username|password|email|role
     */
    private void handleRegister(String[] parts) throws FileStorageException, ApplicationException {
        CommandParser.validateParamCount(parts, 4);
        
        String username = CommandParser.getParameter(parts, 1);
        String password = CommandParser.getParameter(parts, 2);
        String email = CommandParser.getParameter(parts, 3);
        String role = CommandParser.getParameter(parts, 4);
        
        // Check if user already exists
        if (FileManager.findUserByUsername(username) != null) {
            sendMessage("ERROR|USER_EXISTS|Username already taken");
            return;
        }
        
        // Create new user
        String userId = IDGenerator.generateUserId();
        User user;
        
        if ("LEADER".equals(role)) {
            user = new Leader(userId, username, password, email);
        } else {
            user = new Member(userId, username, password, email);
        }
        
        // Save user
        server.addOrUpdateUser(user);
        
        // Log activity
        ActivityLog log = new ActivityLog(
                IDGenerator.generateLogId(),
                userId,
                "",
                ActivityType.LOGIN,
                "User registered"
        );
        server.logActivity(log);
        
        System.out.println("[ClientHandler] User registered: " + username + " (" + role + ")");
        sendMessage("SUCCESS|REGISTERED|" + userId + "|" + username + "|" + role);
    }
    
    /**
     * Handle LOGIN command.
     * Format: LOGIN|username|password
     */
    private void handleLogin(String[] parts) throws FileStorageException, AuthenticationException {
        CommandParser.validateParamCount(parts, 2);
        
        String username = CommandParser.getParameter(parts, 1);
        String password = CommandParser.getParameter(parts, 2);
        
        // Find user
        User user = FileManager.findUserByUsername(username);
        if (user == null) {
            sendMessage("ERROR|INVALID_CREDENTIALS|User not found");
            return;
        }
        
        // Verify password
        if (!user.getPassword().equals(password)) {
            sendMessage("ERROR|INVALID_CREDENTIALS|Password incorrect");
            return;
        }
        
        // Update login time
        user.setLastLoginTime(System.currentTimeMillis());
        user.setActive(true);
        server.addOrUpdateUser(user);
        
        // Set current user
        currentUserId = user.getUserId();
        
        // Log activity
        ActivityLog log = new ActivityLog(
                IDGenerator.generateLogId(),
                user.getUserId(),
                "",
                ActivityType.LOGIN,
                "User logged in"
        );
        server.logActivity(log);
        
        System.out.println("[ClientHandler] User logged in: " + username);
        sendMessage("SUCCESS|LOGIN|" + user.getUserId() + "|" + user.getUsername() + "|" + user.getUserType());
    }
    
    /**
     * Handle LOGOUT command.
     * Format: LOGOUT
     */
    private void handleLogout(String[] parts) throws FileStorageException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You are not logged in");
            return;
        }
        
        User user = server.getUserById(currentUserId);
        if (user != null) {
            user.setActive(false);
            server.addOrUpdateUser(user);
            
            // Log activity
            ActivityLog log = new ActivityLog(
                    IDGenerator.generateLogId(),
                    currentUserId,
                    "",
                    ActivityType.LOGOUT,
                    "User logged out"
            );
            server.logActivity(log);
        }
        
        System.out.println("[ClientHandler] User logged out: " + currentUserId);
        sendMessage("SUCCESS|LOGOUT|You have been logged out");
        currentUserId = null;
    }
    
    /**
     * Handle CREATE_ROOM command.
     * Format: CREATE_ROOM|roomName|description
     */
    private void handleCreateRoom(String[] parts) throws FileStorageException, RoomException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 2);
        
        String roomName = CommandParser.getParameter(parts, 1);
        String description = CommandParser.getParameter(parts, 2);
        
        // Verify user is a leader
        User user = server.getUserById(currentUserId);
        if (user == null || !user.getRole().equals("LEADER")) {
            sendMessage("ERROR|UNAUTHORIZED|Only leaders can create rooms");
            return;
        }
        
        // Create room
        String roomId = IDGenerator.generateRoomId();
        ProjectRoom room = new ProjectRoom(roomId, roomName, description, currentUserId);
        server.addOrUpdateRoom(room);
        
        // Update leader
        if (user instanceof Leader) {
            ((Leader) user).incrementRoomsCreated();
            server.addOrUpdateUser(user);
        }
        
        System.out.println("[ClientHandler] Room created: " + roomName + " by " + currentUserId);
        sendMessage("SUCCESS|ROOM_CREATED|" + roomId + "|" + roomName);
    }
    
    /**
     * Handle JOIN_ROOM command.
     * Format: JOIN_ROOM|roomId
     */
    private void handleJoinRoom(String[] parts) throws FileStorageException, RoomException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 1);
        String roomId = CommandParser.getParameter(parts, 1);
        
        // Get room
        ProjectRoom room = server.getRoomById(roomId);
        if (room == null) {
            sendMessage("ERROR|ROOM_NOT_FOUND|Room does not exist");
            return;
        }
        
        // Check if user is already a member
        if (room.isMember(currentUserId)) {
            sendMessage("ERROR|ALREADY_MEMBER|You are already a member of this room");
            return;
        }
        
        // Check if room is full
        if (!room.hasSpace()) {
            sendMessage("ERROR|ROOM_FULL|Room has reached maximum capacity");
            return;
        }
        
        // Add member
        room.addMember(currentUserId);
        server.addOrUpdateRoom(room);
        
        // Update leader if applicable
        User leader = server.getUserById(room.getLeaderId());
        if (leader instanceof Leader) {
            ((Leader) leader).incrementTeamSize();
            server.addOrUpdateUser(leader);
        }
        
        // Log activity
        ActivityLog log = new ActivityLog(
                IDGenerator.generateLogId(),
                currentUserId,
                roomId,
                ActivityType.ROOM_JOINED,
                "User joined room: " + room.getRoomName()
        );
        server.logActivity(log);
        
        System.out.println("[ClientHandler] User joined room: " + currentUserId + " in " + roomId);
        sendMessage("SUCCESS|JOINED_ROOM|" + roomId + "|" + room.getRoomName());
    }
    
    /**
     * Handle LEAVE_ROOM command.
     * Format: LEAVE_ROOM|roomId
     */
    private void handleLeaveRoom(String[] parts) throws FileStorageException, RoomException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 1);
        String roomId = CommandParser.getParameter(parts, 1);
        
        // Get room
        ProjectRoom room = server.getRoomById(roomId);
        if (room == null) {
            sendMessage("ERROR|ROOM_NOT_FOUND|Room does not exist");
            return;
        }
        
        // Check if user is a member
        if (!room.isMember(currentUserId)) {
            sendMessage("ERROR|NOT_MEMBER|You are not a member of this room");
            return;
        }
        
        // Remove member
        room.removeMember(currentUserId);
        server.addOrUpdateRoom(room);
        
        // Update leader if applicable
        User leader = server.getUserById(room.getLeaderId());
        if (leader instanceof Leader) {
            ((Leader) leader).decrementTeamSize();
            server.addOrUpdateUser(leader);
        }
        
        // Log activity
        ActivityLog log = new ActivityLog(
                IDGenerator.generateLogId(),
                currentUserId,
                roomId,
                ActivityType.ROOM_LEFT,
                "User left room: " + room.getRoomName()
        );
        server.logActivity(log);
        
        System.out.println("[ClientHandler] User left room: " + currentUserId + " from " + roomId);
        sendMessage("SUCCESS|LEFT_ROOM|" + roomId);
    }
    
    /**
     * Handle CREATE_TASK command.
     * Format: CREATE_TASK|roomId|title|description|dueDate|priority
     */
    private void handleCreateTask(String[] parts) throws FileStorageException, TaskException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 5);
        
        String roomId = CommandParser.getParameter(parts, 1);
        String title = CommandParser.getParameter(parts, 2);
        String description = CommandParser.getParameter(parts, 3);
        long dueDate = Long.parseLong(CommandParser.getParameter(parts, 4));
        String priority = CommandParser.getParameter(parts, 5);
        
        // Get room
        ProjectRoom room = server.getRoomById(roomId);
        if (room == null) {
            sendMessage("ERROR|ROOM_NOT_FOUND|Room does not exist");
            return;
        }
        
        // Verify user is the room leader
        if (!room.getLeaderId().equals(currentUserId)) {
            sendMessage("ERROR|NOT_AUTHORIZED|Only room leader can create tasks");
            return;
        }
        
        // Create task
        String taskId = IDGenerator.generateTaskId();
        Task task = new Task(taskId, title, description, currentUserId, dueDate, roomId);
        task.setPriority(TaskPriority.fromString(priority));
        
        server.addOrUpdateTask(task);
        room.addTask(taskId);
        server.addOrUpdateRoom(room);
        
        // Log activity
        ActivityLog log = new ActivityLog(
                IDGenerator.generateLogId(),
                currentUserId,
                roomId,
                ActivityType.TASK_CREATED,
                "Created task: " + title
        );
        server.logActivity(log);
        
        System.out.println("[ClientHandler] Task created: " + title + " in " + roomId);
        sendMessage("SUCCESS|TASK_CREATED|" + taskId + "|" + title);
    }
    
    /**
     * Handle ASSIGN_TASK command.
     * Format: ASSIGN_TASK|taskId|memberId
     */
    private void handleAssignTask(String[] parts) throws FileStorageException, TaskException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 2);
        
        String taskId = CommandParser.getParameter(parts, 1);
        String memberId = CommandParser.getParameter(parts, 2);
        
        // Get task
        Task task = server.getTaskById(taskId);
        if (task == null) {
            sendMessage("ERROR|TASK_NOT_FOUND|Task does not exist");
            return;
        }
        
        // Verify user is the task creator (leader)
        if (!task.getCreatedByUserId().equals(currentUserId)) {
            sendMessage("ERROR|NOT_AUTHORIZED|Only task creator can assign");
            return;
        }
        
        // Verify member exists and is in the room
        User member = server.getUserById(memberId);
        if (member == null) {
            sendMessage("ERROR|USER_NOT_FOUND|Member does not exist");
            return;
        }
        
        ProjectRoom room = server.getRoomById(task.getRoomId());
        if (room == null || !room.isMember(memberId)) {
            sendMessage("ERROR|NOT_IN_ROOM|Member is not in this room");
            return;
        }
        
        // Assign task
        task.setAssignedToUserId(memberId);
        server.addOrUpdateTask(task);
        
        // Update member
        if (member instanceof Member) {
            ((Member) member).incrementTasksAssigned();
            server.addOrUpdateUser(member);
        }
        
        // Log activity
        ActivityLog log = new ActivityLog(
                IDGenerator.generateLogId(),
                currentUserId,
                task.getRoomId(),
                ActivityType.TASK_ASSIGNED,
                "Assigned task: " + task.getTitle() + " to " + member.getUsername()
        );
        server.logActivity(log);
        
        System.out.println("[ClientHandler] Task assigned: " + taskId + " to " + memberId);
        sendMessage("SUCCESS|TASK_ASSIGNED|" + taskId + "|" + memberId);
    }
    
    /**
     * Handle COMPLETE_TASK command.
     * Format: COMPLETE_TASK|taskId
     */
    private void handleCompleteTask(String[] parts) throws FileStorageException, TaskException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 1);
        String taskId = CommandParser.getParameter(parts, 1);
        
        // Get task
        Task task = server.getTaskById(taskId);
        if (task == null) {
            sendMessage("ERROR|TASK_NOT_FOUND|Task does not exist");
            return;
        }
        
        // Verify user is assigned to the task
        if (!currentUserId.equals(task.getAssignedToUserId())) {
            sendMessage("ERROR|NOT_ASSIGNED|You are not assigned to this task");
            return;
        }
        
        // Complete task
        task.completeTask();
        server.addOrUpdateTask(task);
        
        // Update member
        User member = server.getUserById(currentUserId);
        if (member instanceof Member) {
            ((Member) member).incrementTasksCompleted();
            server.addOrUpdateUser(member);
        }
        
        // Log activity
        ActivityLog log = new ActivityLog(
                IDGenerator.generateLogId(),
                currentUserId,
                task.getRoomId(),
                ActivityType.TASK_COMPLETED,
                "Completed task: " + task.getTitle()
        );
        server.logActivity(log);
        
        System.out.println("[ClientHandler] Task completed: " + taskId);
        sendMessage("SUCCESS|TASK_COMPLETED|" + taskId + "|Task marked as completed");
    }
    
    /**
     * Handle VIEW_TASKS command.
     * Format: VIEW_TASKS|roomId
     */
    private void handleViewTasks(String[] parts) throws FileStorageException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 1);
        String roomId = CommandParser.getParameter(parts, 1);
        
        // Get room
        ProjectRoom room = server.getRoomById(roomId);
        if (room == null) {
            sendMessage("ERROR|ROOM_NOT_FOUND|Room does not exist");
            return;
        }
        
        // Verify user is a member
        if (!room.isMember(currentUserId)) {
            sendMessage("ERROR|NOT_MEMBER|You are not a member of this room");
            return;
        }
        
        // Get all tasks in room
        java.util.List<Task> tasks = server.getTasksByRoom(roomId);
        
        StringBuilder response = new StringBuilder("SUCCESS|TASKS_LIST");
        for (Task task : tasks) {
            response.append("|").append(task.getTaskId()).append(",").append(task.getTitle())
                    .append(",").append(task.getStatus().getDisplayName()).append(",")
                    .append(task.getAssignedToUserId() != null ? task.getAssignedToUserId() : "UNASSIGNED");
        }
        
        sendMessage(response.toString());
    }
    
    /**
     * Handle VIEW_SCORE command.
     * Format: VIEW_SCORE|roomId
     */
    private void handleViewScore(String[] parts) throws FileStorageException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 1);
        String roomId = CommandParser.getParameter(parts, 1);
        
        // Get room
        ProjectRoom room = server.getRoomById(roomId);
        if (room == null) {
            sendMessage("ERROR|ROOM_NOT_FOUND|Room does not exist");
            return;
        }
        
        // Verify user is a member
        if (!room.isMember(currentUserId)) {
            sendMessage("ERROR|NOT_MEMBER|You are not a member of this room");
            return;
        }
        
        // Get user and calculate score
        User user = server.getUserById(currentUserId);
        if (user == null || !(user instanceof Member)) {
            sendMessage("ERROR|NOT_MEMBER|User is not a member");
            return;
        }
        
        Member member = (Member) user;
        int totalTasks = server.getTasksByRoom(roomId).size();
        java.util.List<ActivityLog> logs = server.getActivityLogs(currentUserId, 30);
        
        double score = ReliabilityCalculator.calculateReliabilityScore(member, totalTasks, logs);
        String level = ReliabilityCalculator.getReliabilityLevel(score);
        
        System.out.println("[ClientHandler] Score requested for " + currentUserId + ": " + score);
        sendMessage("SUCCESS|SCORE|" + String.format("%.2f", score) + "|" + level);
    }
    
    /**
     * Handle VIEW_ACTIVITY command.
     * Format: VIEW_ACTIVITY|daysBack
     */
    private void handleViewActivity(String[] parts) throws FileStorageException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        int daysBack = parts.length > 1 ? Integer.parseInt(CommandParser.getParameter(parts, 1)) : 7;
        
        // Get activity logs
        java.util.List<ActivityLog> logs = server.getActivityLogs(currentUserId, daysBack);
        
        StringBuilder response = new StringBuilder("SUCCESS|ACTIVITY");
        for (ActivityLog log : logs) {
            response.append("|").append(log.getActivityType().getDisplayName()).append(",").append(log.getTimeString());
        }
        
        sendMessage(response.toString());
    }
    
    /**
     * Handle VIEW_ROOMS command.
     * Format: VIEW_ROOMS
     */
    private void handleViewRooms(String[] parts) throws FileStorageException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        // Get all rooms that user is a member of
        java.util.Map<String, ProjectRoom> allRooms = server.getAllRooms();
        
        StringBuilder response = new StringBuilder("SUCCESS|ROOMS_LIST");
        for (ProjectRoom room : allRooms.values()) {
            if (room.isMember(currentUserId)) {
                response.append("|").append(room.getRoomId()).append(",").append(room.getRoomName());
            }
        }
        
        sendMessage(response.toString());
    }
    
    /**
     * Handle GET_ROOM_MEMBERS command.
     * Format: GET_ROOM_MEMBERS|roomId
     */
    private void handleGetRoomMembers(String[] parts) throws FileStorageException {
        if (currentUserId == null) {
            sendMessage("ERROR|NOT_LOGGED_IN|You must be logged in");
            return;
        }
        
        CommandParser.validateParamCount(parts, 1);
        String roomId = CommandParser.getParameter(parts, 1);
        
        // Get room
        ProjectRoom room = server.getRoomById(roomId);
        if (room == null) {
            sendMessage("ERROR|ROOM_NOT_FOUND|Room does not exist");
            return;
        }
        
        // Verify user is a member
        if (!room.isMember(currentUserId)) {
            sendMessage("ERROR|NOT_MEMBER|You are not a member of this room");
            return;
        }
        
        // Get members
        StringBuilder response = new StringBuilder("SUCCESS|MEMBERS_LIST");
        for (String memberId : room.getMemberIds()) {
            User user = server.getUserById(memberId);
            if (user != null) {
                response.append("|").append(user.getUsername()).append(",").append(user.getRole());
            }
        }
        
        sendMessage(response.toString());
    }
    
    // ===== UTILITY METHODS =====
    
    /**
     * Send a message to this client.
     * @param message the message to send
     */
    public synchronized void sendMessage(String message) {
        if (out != null) {
            out.println(message);
            out.flush();
        }
    }
    
    /**
     * Close the connection.
     */
    public void closeConnection() {
        if (!isConnected) {
            return;
        }
        
        isConnected = false;
        
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.out.println("[ClientHandler] Error closing connection: " + e.getMessage());
        }
        
        // Notify server of disconnection
        server.onClientDisconnected(this);
        System.out.println("[ClientHandler] Connection closed");
    }
    
    /**
     * Get the ID of the currently logged-in user.
     * @return user ID or null if not logged in
     */
    public String getCurrentUserId() {
        return currentUserId;
    }
}
