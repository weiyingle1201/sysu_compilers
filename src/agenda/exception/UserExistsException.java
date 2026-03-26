package agenda.exception;

/**
 * Exception thrown when attempting to register a user with a username
 * that already exists in the system.
 *
 * @author Student
 * @version 1.0
 */
public class UserExistsException extends AgendaException {

    /**
     * Constructs a new UserExistsException with no detail message.
     */
    public UserExistsException() {
        super("User already exists.");
    }

    /**
     * Constructs a new UserExistsException with the specified username.
     *
     * @param userName the username that already exists
     */
    public UserExistsException(String userName) {
        super("User '" + userName + "' already exists.");
    }
}
