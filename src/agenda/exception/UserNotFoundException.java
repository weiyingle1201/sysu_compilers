package agenda.exception;

/**
 * Exception thrown when attempting to perform an operation for a user
 * that does not exist in the system.
 *
 * @author Student
 * @version 1.0
 */
public class UserNotFoundException extends AgendaException {

    /**
     * Constructs a new UserNotFoundException with no detail message.
     */
    public UserNotFoundException() {
        super("User not found.");
    }

    /**
     * Constructs a new UserNotFoundException with the specified username.
     *
     * @param userName the username that was not found
     */
    public UserNotFoundException(String userName) {
        super("User '" + userName + "' not found.");
    }
}
