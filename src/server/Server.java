package server;

import models.*;
import utils.*;
import exceptions.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Main Server class for the Group Project Reliability & Contribution Tracking System.
 * 
 * Responsibilities:
 * - Listen for client connections on port 9999
 * - Create ClientHandler threads for each connected client
 * - Manage all active client connections
 * - Coordinate shared data (users, rooms, tasks)
 * - Broadcast notifications to connected clients
 */
public class Server {
    
    private static final int PORT = 9999;
    private static final int THREAD_POOL_SIZE = 20;
    private static final int BACKLOG = 50;
    
    // Server socket
    private ServerSocket serverSocket;
    private boolean isRunning;
    
    // Thread pool for handling client connections
    private ExecutorService threadPool;
    
    // Shared data structures (thread-safe)
    private final Map<String, User> userMap = new ConcurrentHashMap<>();
    private final Map<String, ProjectRoom> roomMap = new ConcurrentHashMap<>();
    private final Map<String, Task> taskMap = new ConcurrentHashMap<>();
    private final Set<ClientHandler> connectedClients = Collections.synchronizedSet(new HashSet<>());
    private final List<ActivityLog> activityLogs = Collections.synchronizedList(new ArrayList<>());
    
    /**
     * Constructor for Server.
     */
    public Server() {
        this.isRunning = false;
        this.threadPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    }
    
    /**
     * Start the server.
     * @throws IOException if server startup fails
     */
    public void start() throws IOException, FileStorageException {
        // Initialize file system
        FileManager.initializeFileSystem();
        
        // Load data from files
        loadDataFromFiles();
        
        // Create server socket
        serverSocket = new ServerSocket(PORT, BACKLOG);
        isRunning = true;
        
        System.out.println("====================================");
        System.out.println("SERVER STARTED");
        System.out.println("====================================");
        System.out.println("Port: " + PORT);
        System.out.println("Thread Pool Size: " + THREAD_POOL_SIZE);
        System.out.println("Users Loaded: " + userMap.size());
        System.out.println("Rooms Loaded: " + roomMap.size());
        System.out.println("Tasks Loaded: " + taskMap.size());
        System.out.println("====================================");
        System.out.println("Waiting for client connections...");
        System.out.println("====================================\n");
        
        // Accept client connections
        acceptConnections();
    }
    
    /**
     * Load all data from files into memory.
     * @throws FileStorageException if loading fails
     */
    private void loadDataFromFiles() throws FileStorageException {
        System.out.println("[Server] Loading data from files...");
        
        // Load users
        try {
            List<User> users = FileManager.loadAllUsers();
            for (User user : users) {
                userMap.put(user.getUserId(), user);
            }
            System.out.println("[Server] Loaded " + users.size() + " users");
        } catch (FileStorageException e) {
            System.out.println("[Server] Warning: Failed to load users - " + e.getMessage());
        }
        
        // Load rooms
        try {
            List<ProjectRoom> rooms = FileManager.loadAllRooms();
            for (ProjectRoom room : rooms) {
                roomMap.put(room.getRoomId(), room);
            }
            System.out.println("[Server] Loaded " + rooms.size() + " rooms");
        } catch (FileStorageException e) {
            System.out.println("[Server] Warning: Failed to load rooms - " + e.getMessage());
        }
        
        // Load tasks
        try {
            List<Task> tasks = FileManager.loadAllTasks();
            for (Task task : tasks) {
                taskMap.put(task.getTaskId(), task);
            }
            System.out.println("[Server] Loaded " + tasks.size() + " tasks");
        } catch (FileStorageException e) {
            System.out.println("[Server] Warning: Failed to load tasks - " + e.getMessage());
        }
    }
    
    /**
     * Accept client connections indefinitely.
     */
    private void acceptConnections() {
        try {
            while (isRunning) {
                // Accept incoming client connection
                Socket clientSocket = serverSocket.accept();
                String clientAddress = clientSocket.getInetAddress().getHostAddress();
                int clientPort = clientSocket.getPort();
                
                System.out.println("[Server] New connection from " + clientAddress + ":" + clientPort);
                
                // Create a new ClientHandler thread for this client
                ClientHandler handler = new ClientHandler(clientSocket, this);
                connectedClients.add(handler);
                
                // Submit handler to thread pool
                threadPool.execute(handler);
                
                System.out.println("[Server] Active connections: " + connectedClients.size());
            }
        } catch (SocketException e) {
            if (isRunning) {
                System.out.println("[Server] Socket exception: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("[Server] Error accepting client connection: " + e.getMessage());
        }
    }
    
    /**
     * Shutdown the server gracefully.
     */
    public void shutdown() {
        System.out.println("\n[Server] Shutting down...");
        isRunning = false;
        
        try {
            // Close all client connections
            synchronized(connectedClients) {
                for (ClientHandler handler : connectedClients) {
                    handler.closeConnection();
                }
            }
            connectedClients.clear();
            
            // Shutdown thread pool
            threadPool.shutdown();
            if (!threadPool.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
            
            // Close server socket
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            
            System.out.println("[Server] Server shutdown complete");
        } catch (IOException | InterruptedException e) {
            System.out.println("[Server] Error during shutdown: " + e.getMessage());
        }
    }
    
    // ===== CLIENT HANDLER CALLBACKS =====
    
    /**
     * Called by ClientHandler when a client disconnects.
     * @param handler the ClientHandler that disconnected
     */
    public void onClientDisconnected(ClientHandler handler) {
        connectedClients.remove(handler);
        System.out.println("[Server] Client disconnected. Active connections: " + connectedClients.size());
    }
    
    // ===== DATA ACCESS METHODS =====
    
    /**
     * Get a user by ID.
     * @param userId the user ID
     * @return the user if found, null otherwise
     */
    public synchronized User getUserById(String userId) {
        return userMap.get(userId);
    }
    
    /**
     * Get a user by username.
     * @param username the username
     * @return the user if found, null otherwise
     * @throws FileStorageException if lookup fails
     */
    public User getUserByUsername(String username) throws FileStorageException {
        return FileManager.findUserByUsername(username);
    }
    
    /**
     * Add or update a user.
     * @param user the user to add/update
     * @throws FileStorageException if operation fails
     */
    public synchronized void addOrUpdateUser(User user) throws FileStorageException {
        User existing = userMap.get(user.getUserId());
        if (existing != null) {
            FileManager.updateUser(user);
        } else {
            FileManager.saveUser(user);
        }
        userMap.put(user.getUserId(), user);
    }
    
    /**
     * Get all users.
     * @return copy of user map
     */
    public synchronized Map<String, User> getAllUsers() {
        return new HashMap<>(userMap);
    }
    
    /**
     * Get a room by ID.
     * @param roomId the room ID
     * @return the room if found, null otherwise
     */
    public synchronized ProjectRoom getRoomById(String roomId) {
        return roomMap.get(roomId);
    }
    
    /**
     * Add or update a room.
     * @param room the room to add/update
     * @throws FileStorageException if operation fails
     */
    public synchronized void addOrUpdateRoom(ProjectRoom room) throws FileStorageException {
        ProjectRoom existing = roomMap.get(room.getRoomId());
        if (existing != null) {
            FileManager.updateRoom(room);
        } else {
            FileManager.saveRoom(room);
        }
        roomMap.put(room.getRoomId(), room);
    }
    
    /**
     * Get all rooms.
     * @return copy of room map
     */
    public synchronized Map<String, ProjectRoom> getAllRooms() {
        return new HashMap<>(roomMap);
    }
    
    /**
     * Get a task by ID.
     * @param taskId the task ID
     * @return the task if found, null otherwise
     */
    public synchronized Task getTaskById(String taskId) {
        return taskMap.get(taskId);
    }
    
    /**
     * Add or update a task.
     * @param task the task to add/update
     * @throws FileStorageException if operation fails
     */
    public synchronized void addOrUpdateTask(Task task) throws FileStorageException {
        Task existing = taskMap.get(task.getTaskId());
        if (existing != null) {
            FileManager.updateTask(task);
        } else {
            FileManager.saveTask(task);
        }
        taskMap.put(task.getTaskId(), task);
    }
    
    /**
     * Get all tasks in a room.
     * @param roomId the room ID
     * @return list of tasks in that room
     */
    public synchronized List<Task> getTasksByRoom(String roomId) {
        List<Task> tasks = new ArrayList<>();
        for (Task task : taskMap.values()) {
            if (task.getRoomId().equals(roomId)) {
                tasks.add(task);
            }
        }
        return tasks;
    }
    
    /**
     * Log an activity.
     * @param log the activity log to record
     * @throws FileStorageException if logging fails
     */
    public void logActivity(ActivityLog log) throws FileStorageException {
        activityLogs.add(log);
        FileManager.saveActivityLog(log);
    }
    
    /**
     * Get activity logs for a user.
     * @param userId the user ID
     * @param daysBack how many days back to retrieve (0 for all)
     * @return list of activity logs
     * @throws FileStorageException if retrieval fails
     */
    public List<ActivityLog> getActivityLogs(String userId, int daysBack) throws FileStorageException {
        return FileManager.loadActivityLogs(userId, daysBack);
    }
    
    /**
     * Broadcast a message to all connected clients.
     * @param message the message to broadcast
     */
    public void broadcastMessage(String message) {
        synchronized(connectedClients) {
            for (ClientHandler handler : connectedClients) {
                handler.sendMessage(message);
            }
        }
    }
    
    /**
     * Send a message to a specific user.
     * @param userId the target user ID
     * @param message the message to send
     */
    public void sendMessageToUser(String userId, String message) {
        synchronized(connectedClients) {
            for (ClientHandler handler : connectedClients) {
                if (userId.equals(handler.getCurrentUserId())) {
                    handler.sendMessage(message);
                    break;
                }
            }
        }
    }
    
    /**
     * Get the number of connected clients.
     * @return number of connected clients
     */
    public int getConnectedClientCount() {
        return connectedClients.size();
    }
    
    /**
     * Main method to start the server.
     */
    public static void main(String[] args) {
        Server server = new Server();
        
        // Handle shutdown gracefully
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdown();
        }));
        
        try {
            server.start();
        } catch (IOException | FileStorageException e) {
            System.out.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
