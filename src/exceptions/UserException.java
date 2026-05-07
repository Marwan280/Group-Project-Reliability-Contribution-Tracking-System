package exceptions;

/**
 * Exception thrown when user-related operations fail.
 */
public class UserException extends ApplicationException {
    
    public UserException(String message) {
        super(message);
    }
    
    public UserException(String message, Throwable cause) {
        super(message, cause);
    }
}
