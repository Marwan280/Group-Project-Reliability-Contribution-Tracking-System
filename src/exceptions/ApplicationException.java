package exceptions;

/**
 * Base exception class for all application-specific exceptions.
 * Provides a common parent for custom exception hierarchy.
 */
public class ApplicationException extends Exception {
    
    public ApplicationException(String message) {
        super(message);
    }
    
    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
