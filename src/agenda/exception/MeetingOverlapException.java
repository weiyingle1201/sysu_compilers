package agenda.exception;

/**
 * Exception thrown when attempting to add a meeting that overlaps
 * with an existing meeting for either participant.
 *
 * @author Student
 * @version 1.0
 */
public class MeetingOverlapException extends AgendaException {

    /**
     * Constructs a new MeetingOverlapException with no detail message.
     */
    public MeetingOverlapException() {
        super("Meeting time overlaps with existing meeting.");
    }

    /**
     * Constructs a new MeetingOverlapException with a custom message.
     *
     * @param message the detail message
     */
    public MeetingOverlapException(String message) {
        super(message);
    }
}
