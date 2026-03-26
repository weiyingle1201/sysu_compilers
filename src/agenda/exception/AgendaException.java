package agenda.exception;

/**
 * Base exception class for Agenda system.
 * All custom exceptions in the Agenda management system extend this class.
 *
 * @author Student
 * @version 1.0
 */
public class AgendaException extends Exception {

    /**
     * Constructs a new AgendaException with no detail message.
     */
    public AgendaException() {
        super();
    }

    /**
     * Constructs a new AgendaException with the specified detail message.
     *
     * @param message the detail message
     */
    public AgendaException(String message) {
        super(message);
    }

    /**
     * Constructs a new AgendaException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause
     */
    public AgendaException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new AgendaException with the specified cause.
     *
     * @param cause the cause
     */
    public AgendaException(Throwable cause) {
        super(cause);
    }
}
