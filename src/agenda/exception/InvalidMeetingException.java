package agenda.exception;

/**
 * Exception thrown when attempting to create or manage a meeting
 * with invalid parameters (e.g., end time before start time,
 * meeting with oneself, etc.).
 *
 * @author Student
 * @version 1.0
 */
public class InvalidMeetingException extends AgendaException {

    /**
     * Constructs a new InvalidMeetingException with no detail message.
     */
    public InvalidMeetingException() {
        super("Invalid meeting.");
    }

    /**
     * Constructs a new InvalidMeetingException with the specified detail message.
     *
     * @param message the detail message
     */
    public InvalidMeetingException(String message) {
        super(message);
    }
}
