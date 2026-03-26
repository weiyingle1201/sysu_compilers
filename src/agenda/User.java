package agenda;

import agenda.exception.InvalidMeetingException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a user in the Agenda system.
 * A user has a unique username, password, and maintains lists of meetings
 * that they initiated and meetings that they were scheduled to attend.
 *
 * @author Student
 * @version 1.0
 */
public class User {

    private final String username;
    private final String password;
    private final List<Meeting> initiatedMeetings;
    private final List<Meeting> scheduledMeetings;

    /**
     * Constructs a new User with the specified username and password.
     *
     * @param username the unique username for this user
     * @param password the password for this user
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.initiatedMeetings = new ArrayList<>();
        this.scheduledMeetings = new ArrayList<>();
    }

    /**
     * Gets the username of this user.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Verifies if the provided password matches this user's password.
     *
     * @param password the password to verify
     * @return true if the password matches, false otherwise
     */
    public boolean verifyPassword(String password) {
        return this.password.equals(password);
    }

    /**
     * Gets an unmodifiable list of meetings initiated by this user.
     *
     * @return an unmodifiable list of initiated meetings
     */
    public List<Meeting> getInitiatedMeetings() {
        return Collections.unmodifiableList(initiatedMeetings);
    }

    /**
     * Gets an unmodifiable list of meetings where this user was scheduled.
     *
     * @return an unmodifiable list of scheduled meetings
     */
    public List<Meeting> getScheduledMeetings() {
        return Collections.unmodifiableList(scheduledMeetings);
    }

    /**
     * Gets all meetings involving this user, including both initiated and scheduled meetings.
     *
     * @return a list of all meetings involving this user
     */
    public List<Meeting> getAllMeetings() {
        List<Meeting> allMeetings = new ArrayList<>();
        allMeetings.addAll(initiatedMeetings);
        allMeetings.addAll(scheduledMeetings);
        return Collections.unmodifiableList(allMeetings);
    }

    /**
     * Adds a meeting initiated by this user.
     *
     * @param meeting the meeting to add
     * @throws InvalidMeetingException if the meeting's sponsor is not this user
     */
    public void addInitiatedMeeting(Meeting meeting) throws InvalidMeetingException {
        if (!meeting.getSponsor().equals(username)) {
            throw new InvalidMeetingException("Meeting sponsor does not match this user");
        }
        initiatedMeetings.add(meeting);
        Collections.sort(initiatedMeetings);
    }

    /**
     * Adds a meeting where this user was scheduled.
     *
     * @param meeting the meeting to add
     * @throws InvalidMeetingException if the meeting's other participant is not this user
     */
    public void addScheduledMeeting(Meeting meeting) throws InvalidMeetingException {
        if (!meeting.getOther().equals(username)) {
            throw new InvalidMeetingException("Meeting other participant does not match this user");
        }
        scheduledMeetings.add(meeting);
        Collections.sort(scheduledMeetings);
    }

    /**
     * Removes a meeting from this user's schedule.
     * The meeting is removed from both initiated and scheduled lists if present.
     *
     * @param meeting the meeting to remove
     * @return true if the meeting was found and removed, false otherwise
     */
    public boolean removeMeeting(Meeting meeting) {
        boolean removed = false;
        removed = initiatedMeetings.remove(meeting) || removed;
        removed = scheduledMeetings.remove(meeting) || removed;
        return removed;
    }

    /**
     * Clears all meetings initiated by this user.
     */
    public void clearInitiatedMeetings() {
        initiatedMeetings.clear();
    }

    /**
     * Clears all meetings where this user was scheduled.
     */
    public void clearScheduledMeetings() {
        scheduledMeetings.clear();
    }

    /**
     * Clears all meetings involving this user.
     */
    public void clearAllMeetings() {
        clearInitiatedMeetings();
        clearScheduledMeetings();
    }

    /**
     * Finds a meeting initiated by this user by its title.
     *
     * @param title the title of the meeting
     * @return the meeting if found, null otherwise
     */
    public Meeting findInitiatedMeetingByTitle(String title) {
        for (Meeting meeting : initiatedMeetings) {
            if (meeting.getTitle().equals(title)) {
                return meeting;
            }
        }
        return null;
    }

    /**
     * Checks if this user is available for a meeting in the given time interval.
     * A user is available if they have no overlapping meetings.
     *
     * @param startTime the start time to check
     * @param endTime the end time to check
     * @return true if the user is available, false if there's a conflict
     */
    public boolean isAvailable(Meeting newMeeting) {
        for (Meeting meeting : initiatedMeetings) {
            if (meeting.overlapsWith(newMeeting)) {
                return false;
            }
        }
        for (Meeting meeting : scheduledMeetings) {
            if (meeting.overlapsWith(newMeeting)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns a string representation of this user.
     *
     * @return a string representation
     */
    @Override
    public String toString() {
        return "User{username='" + username + "'}";
    }

    /**
     * Checks if this user is equal to another object.
     * Two users are equal if they have the same username.
     *
     * @param obj the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        User user = (User) obj;
        return username.equals(user.username);
    }

    /**
     * Returns the hash code for this user based on username.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return username.hashCode();
    }
}
