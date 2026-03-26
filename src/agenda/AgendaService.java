package agenda;

import agenda.exception.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The main service class for the Agenda management system.
 * This class implements the Business Logic Tier, providing methods for
 * user registration, meeting management, and query operations.
 *
 * <p>The class follows the Singleton design pattern to ensure only one
 * instance of the service exists during runtime.</p>
 *
 * @author Student
 * @version 1.0
 */
public class AgendaService {

    private static AgendaService instance;
    private final Map<String, User> users;
    private final List<Meeting> allMeetings;
    private final SimpleDateFormat dateFormat;

    /**
     * Private constructor for singleton pattern.
     * Initializes the user map and meeting list.
     */
    private AgendaService() {
        users = new HashMap<>();
        allMeetings = new ArrayList<>();
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        dateFormat.setLenient(false);
    }

    /**
     * Gets the singleton instance of AgendaService.
     *
     * @return the singleton instance
     */
    public static synchronized AgendaService getInstance() {
        if (instance == null) {
            instance = new AgendaService();
        }
        return instance;
    }

    /**
     * Parses a date string into a Date object.
     *
     * @param dateStr the date string in format "yyyy-MM-dd HH:mm"
     * @return the parsed Date object
     * @throws InvalidMeetingException if the date format is invalid
     */
    public Date parseDate(String dateStr) throws InvalidMeetingException {
        try {
            return dateFormat.parse(dateStr);
        } catch (ParseException e) {
            throw new InvalidMeetingException("Invalid date format: " + dateStr
                    + ". Expected format: yyyy-MM-dd HH:mm");
        }
    }

    /**
     * Formats a Date object into a string.
     *
     * @param date the date to format
     * @return the formatted date string
     */
    public String formatDate(Date date) {
        return dateFormat.format(date);
    }

    // ==================== User Operations ====================

    /**
     * Registers a new user with the given username and password.
     *
     * @param userName the desired username
     * @param password the password for the user
     * @throws UserExistsException if the username is already taken
     */
    public void register(String userName, String password) throws UserExistsException {
        if (users.containsKey(userName)) {
            throw new UserExistsException(userName);
        }
        User user = new User(userName, password);
        users.put(userName, user);
    }

    /**
     * Authenticates a user with the given credentials.
     *
     * @param userName the username
     * @param password the password
     * @return the User object if authentication succeeds
     * @throws UserNotFoundException if the user does not exist
     * @throws PasswordIncorrectException if the password is incorrect
     */
    public User authenticate(String userName, String password)
            throws UserNotFoundException, PasswordIncorrectException {
        User user = users.get(userName);
        if (user == null) {
            throw new UserNotFoundException(userName);
        }
        if (!user.verifyPassword(password)) {
            throw new PasswordIncorrectException(userName);
        }
        return user;
    }

    /**
     * Checks if a user exists with the given username.
     *
     * @param userName the username to check
     * @return true if the user exists, false otherwise
     */
    public boolean userExists(String userName) {
        return users.containsKey(userName);
    }

    /**
     * Gets a user by username without authentication.
     *
     * @param userName the username
     * @return the User object, or null if not found
     */
    public User getUser(String userName) {
        return users.get(userName);
    }

    // ==================== Meeting Operations ====================

    /**
     * Adds a new meeting to the system.
     *
     * <p>The meeting is created by the sponsor user and scheduled with another user.
     * Both users must exist and be available during the meeting time.</p>
     *
     * @param userName the username of the meeting sponsor
     * @param password the password of the sponsor
     * @param other the username of the scheduled user
     * @param start the start time string (yyyy-MM-dd HH:mm)
     * @param end the end time string (yyyy-MM-dd HH:mm)
     * @param title the title of the meeting
     * @throws UserNotFoundException if either user does not exist
     * @throws PasswordIncorrectException if the password is incorrect
     * @throws InvalidMeetingException if the meeting parameters are invalid
     * @throws MeetingOverlapException if either participant has a conflict
     */
    public void addMeeting(String userName, String password, String other,
            String start, String end, String title)
            throws AgendaException {
        // Authenticate sponsor
        User sponsor = authenticate(userName, password);

        // Check if other user exists
        if (!userExists(other)) {
            throw new UserNotFoundException(other);
        }

        // Cannot schedule meeting with oneself
        if (userName.equals(other)) {
            throw new InvalidMeetingException("Cannot schedule meeting with yourself");
        }

        // Parse dates
        Date startTime = parseDate(start);
        Date endTime = parseDate(end);

        // Validate times
        if (startTime.after(endTime)) {
            throw new InvalidMeetingException("Start time cannot be after end time");
        }

        // Create meeting object
        Meeting meeting = new Meeting(userName, other, startTime, endTime, title);

        // Check availability for both users
        User otherUser = getUser(other);

        if (!sponsor.isAvailable(meeting)) {
            throw new MeetingOverlapException("Sponsor '" + userName
                    + "' has a time conflict with the new meeting");
        }

        if (!otherUser.isAvailable(meeting)) {
            throw new MeetingOverlapException("User '" + other
                    + "' has a time conflict with the new meeting");
        }

        // Add meeting to both users and global list
        sponsor.addInitiatedMeeting(meeting);
        otherUser.addScheduledMeeting(meeting);
        allMeetings.add(meeting);
    }

    /**
     * Queries meetings for a user within a time interval.
     *
     * @param userName the username
     * @param password the password
     * @param start the start of the query interval
     * @param end the end of the query interval
     * @return a list of meetings within the interval
     * @throws UserNotFoundException if the user does not exist
     * @throws PasswordIncorrectException if the password is incorrect
     * @throws InvalidMeetingException if the date parameters are invalid
     */
    public List<Meeting> queryMeetings(String userName, String password,
            String start, String end) throws AgendaException {
        // Authenticate user
        User user = authenticate(userName, password);

        // Parse dates
        Date startTime = parseDate(start);
        Date endTime = parseDate(end);

        // Validate times
        if (startTime.after(endTime)) {
            throw new InvalidMeetingException("Start time cannot be after end time");
        }

        // Get all meetings for the user
        List<Meeting> userMeetings = user.getAllMeetings();

        // Filter meetings within the time interval
        List<Meeting> result = new ArrayList<>();
        for (Meeting meeting : userMeetings) {
            if (!(meeting.getEndTime().before(startTime)
                    || meeting.getStartTime().after(endTime))) {
                result.add(meeting);
            }
        }

        // Sort by start time
        Collections.sort(result);
        return result;
    }

    /**
     * Deletes a meeting by its title.
     *
     * <p>Only the sponsor of a meeting can delete it.</p>
     *
     * @param userName the username of the sponsor
     * @param password the password
     * @param meetingId the title of the meeting to delete
     * @return true if the meeting was deleted, false if not found
     * @throws UserNotFoundException if the user does not exist
     * @throws PasswordIncorrectException if the password is incorrect
     */
    public boolean deleteMeeting(String userName, String password, String meetingId)
            throws UserNotFoundException, PasswordIncorrectException {
        // Authenticate user
        User sponsor = authenticate(userName, password);

        // Find the meeting by title
        Meeting meeting = sponsor.findInitiatedMeetingByTitle(meetingId);
        if (meeting == null) {
            return false;
        }

        // Remove from sponsor's initiated meetings
        sponsor.removeMeeting(meeting);

        // Remove from other user's scheduled meetings
        User otherUser = getUser(meeting.getOther());
        if (otherUser != null) {
            otherUser.removeMeeting(meeting);
        }

        // Remove from global list
        allMeetings.remove(meeting);

        return true;
    }

    /**
     * Clears all meetings initiated by a user.
     *
     * @param userName the username
     * @param password the password
     * @throws UserNotFoundException if the user does not exist
     * @throws PasswordIncorrectException if the password is incorrect
     */
    public void clearMeetings(String userName, String password)
            throws UserNotFoundException, PasswordIncorrectException {
        // Authenticate user
        User sponsor = authenticate(userName, password);

        // Get all initiated meetings
        List<Meeting> meetingsToRemove = new ArrayList<>(sponsor.getInitiatedMeetings());

        // Remove each meeting from the other user and global list
        for (Meeting meeting : meetingsToRemove) {
            User otherUser = getUser(meeting.getOther());
            if (otherUser != null) {
                otherUser.removeMeeting(meeting);
            }
            allMeetings.remove(meeting);
        }

        // Clear the sponsor's initiated meetings
        sponsor.clearInitiatedMeetings();
    }

    /**
     * Gets all meetings in the system.
     *
     * @return an unmodifiable list of all meetings
     */
    public List<Meeting> getAllMeetings() {
        return Collections.unmodifiableList(allMeetings);
    }

    /**
     * Resets the service instance (useful for testing).
     */
    public static synchronized void resetInstance() {
        instance = null;
    }

    /**
     * Gets all registered users.
     *
     * @return an unmodifiable map of users
     */
    public Map<String, User> getAllUsers() {
        return Collections.unmodifiableMap(users);
    }
}
