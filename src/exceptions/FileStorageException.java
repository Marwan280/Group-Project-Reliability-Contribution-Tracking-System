package exceptions;

/**
 * Exception thrown when file storage operations fail.
 */
public class FileStorageException extends ApplicationException {
    
    public FileStorageException(String message) {
        super(message);
    }
    
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
