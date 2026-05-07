package exceptions;

/**
 * Exception thrown when task-related operations fail.
 */
public class TaskException extends ApplicationException {
    
    public TaskException(String message) {
        super(message);
    }
    
    public TaskException(String message, Throwable cause) {
        super(message, cause);
    }
}
