package exceptions;

/**
 * Exception thrown when room-related operations fail.
 */
public class RoomException extends ApplicationException {
    
    public RoomException(String message) {
        super(message);
    }
    
    public RoomException(String message, Throwable cause) {
        super(message, cause);
    }
}
