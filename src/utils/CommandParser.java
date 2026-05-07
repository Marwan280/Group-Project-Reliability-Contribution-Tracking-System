package utils;

import exceptions.ApplicationException;
import java.util.*;

/**
 * CommandParser class for parsing and validating client commands.
 * Uses pipe-delimited protocol format: COMMAND|param1|param2|...
 */
public class CommandParser {
    
    // Command constants
    public static final String REGISTER = "REGISTER";
    public static final String LOGIN = "LOGIN";
    public static final String LOGOUT = "LOGOUT";
    public static final String CREATE_ROOM = "CREATE_ROOM";
    public static final String JOIN_ROOM = "JOIN_ROOM";
    public static final String LEAVE_ROOM = "LEAVE_ROOM";
    public static final String CREATE_TASK = "CREATE_TASK";
    public static final String ASSIGN_TASK = "ASSIGN_TASK";
    public static final String COMPLETE_TASK = "COMPLETE_TASK";
    public static final String VIEW_TASKS = "VIEW_TASKS";
    public static final String VIEW_SCORE = "VIEW_SCORE";
    public static final String VIEW_ACTIVITY = "VIEW_ACTIVITY";
    public static final String VIEW_ROOMS = "VIEW_ROOMS";
    public static final String GET_ROOM_MEMBERS = "GET_ROOM_MEMBERS";
    
    private static final String DELIMITER = "\\|";
    
    /**
     * Parse a command string into its components.
     * @param commandString the raw command string from client
     * @return array of command components
     * @throws ApplicationException if command is invalid
     */
    public static String[] parseCommand(String commandString) throws ApplicationException {
        if (commandString == null || commandString.trim().isEmpty()) {
            throw new ApplicationException("Command cannot be empty");
        }
        
        String[] parts = commandString.split(DELIMITER);
        
        if (parts.length == 0) {
            throw new ApplicationException("Invalid command format");
        }
        
        return parts;
    }
    
    /**
     * Get the command name (first part).
     * @param parts parsed command parts
     * @return the command name
     */
    public static String getCommand(String[] parts) {
        return parts.length > 0 ? parts[0] : "";
    }
    
    /**
     * Get a parameter at a specific index.
     * @param parts parsed command parts
     * @param index the index of the parameter
     * @return the parameter value, or null if index is out of bounds
     */
    public static String getParameter(String[] parts, int index) {
        return index < parts.length ? parts[index] : null;
    }
    
    /**
     * Get all parameters after the command.
     * @param parts parsed command parts
     * @return array of parameters
     */
    public static String[] getParameters(String[] parts) {
        if (parts.length <= 1) {
            return new String[0];
        }
        return Arrays.copyOfRange(parts, 1, parts.length);
    }
    
    /**
     * Validate command has minimum parameter count.
     * @param parts parsed command parts
     * @param minParams minimum number of parameters (not including command)
     * @return true if valid, throws exception otherwise
     * @throws ApplicationException if invalid
     */
    public static boolean validateParamCount(String[] parts, int minParams) throws ApplicationException {
        int paramCount = parts.length - 1;
        if (paramCount < minParams) {
            throw new ApplicationException("Command requires at least " + minParams + " parameters, got " + paramCount);
        }
        return true;
    }
    
    /**
     * Build a response string using pipe-delimited format.
     * @param status status type (SUCCESS, ERROR, NOTIFICATION)
     * @param parts response parts
     * @return formatted response string
     */
    public static String buildResponse(String status, String... parts) {
        StringBuilder sb = new StringBuilder(status);
        for (String part : parts) {
            sb.append("|").append(part != null ? part : "");
        }
        return sb.toString();
    }
    
    /**
     * Check if a command is valid.
     * @param command the command name
     * @return true if the command is recognized
     */
    public static boolean isValidCommand(String command) {
        switch(command) {
            case REGISTER:
            case LOGIN:
            case LOGOUT:
            case CREATE_ROOM:
            case JOIN_ROOM:
            case LEAVE_ROOM:
            case CREATE_TASK:
            case ASSIGN_TASK:
            case COMPLETE_TASK:
            case VIEW_TASKS:
            case VIEW_SCORE:
            case VIEW_ACTIVITY:
            case VIEW_ROOMS:
            case GET_ROOM_MEMBERS:
                return true;
            default:
                return false;
        }
    }
    
    /**
     * Get a human-readable description of a command.
     * @param command the command name
     * @return description of what the command does
     */
    public static String getCommandDescription(String command) {
        switch(command) {
            case REGISTER:
                return "Register a new user account";
            case LOGIN:
                return "Login to the system";
            case LOGOUT:
                return "Logout from the system";
            case CREATE_ROOM:
                return "Create a new project room";
            case JOIN_ROOM:
                return "Join an existing project room";
            case LEAVE_ROOM:
                return "Leave a project room";
            case CREATE_TASK:
                return "Create a new task in a room";
            case ASSIGN_TASK:
                return "Assign a task to a member";
            case COMPLETE_TASK:
                return "Mark a task as completed";
            case VIEW_TASKS:
                return "View tasks in a room";
            case VIEW_SCORE:
                return "View reliability score";
            case VIEW_ACTIVITY:
                return "View activity history";
            case VIEW_ROOMS:
                return "View all available rooms";
            case GET_ROOM_MEMBERS:
                return "Get members of a room";
            default:
                return "Unknown command";
        }
    }
}
