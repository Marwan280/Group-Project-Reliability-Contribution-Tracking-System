package utils;

/**
 * Utility class for generating unique IDs.
 */
public class IDGenerator {
    
    private static long counter = System.currentTimeMillis();
    
    /**
     * Generate a unique user ID.
     * @return user ID in format U_<timestamp>_<counter>
     */
    public static synchronized String generateUserId() {
        return "U_" + (counter++) + "_" + System.nanoTime();
    }
    
    /**
     * Generate a unique room ID.
     * @return room ID in format R_<timestamp>_<counter>
     */
    public static synchronized String generateRoomId() {
        return "R_" + (counter++) + "_" + System.nanoTime();
    }
    
    /**
     * Generate a unique task ID.
     * @return task ID in format T_<timestamp>_<counter>
     */
    public static synchronized String generateTaskId() {
        return "T_" + (counter++) + "_" + System.nanoTime();
    }
    
    /**
     * Generate a unique activity log ID.
     * @return log ID in format L_<timestamp>_<counter>
     */
    public static synchronized String generateLogId() {
        return "L_" + (counter++) + "_" + System.nanoTime();
    }
}
