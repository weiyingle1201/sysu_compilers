package agenda.exception;

/**
 * Exception thrown when the provided password does not match
 * the user's registered password.
 *
 * @author Student
 * @version 1.0
 */
public class PasswordIncorrectException extends AgendaException {

    /**
     * Constructs a new PasswordIncorrectException with no detail message.
     */
    public PasswordIncorrectException() {
        super("Password incorrect.");
    }

    /**
     * Constructs a new PasswordIncorrectException with the specified username.
     *
     * @param userName the username for which password was incorrect
     */
    public PasswordIncorrectException(String userName) {
        super("Password incorrect for user '" + userName + "'.");
    }
}
