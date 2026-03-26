package agenda;

import java.util.Date;

/**
 * Represents a meeting between two users in the Agenda system.
 * A meeting contains information about the initiating user, the scheduled user,
 * the start time, end time, and a title/label for the meeting.
 *
 * @author Student
 * @version 1.0
 */
public class Meeting implements Comparable<Meeting> {

    private final String sponsor;
    private final String other;
    private final Date startTime;
    private final Date endTime;
    private final String title;

    /**
     * Constructs a new Meeting with the specified parameters.
     *
     * @param sponsor the username of the user who initiated the meeting
     * @param other the username of the scheduled user (the other participant)
     * @param startTime the start time of the meeting
     * @param endTime the end time of the meeting
     * @param title the title or label of the meeting
     * @throws IllegalArgumentException if startTime is after endTime
     */
    public Meeting(String sponsor, String other, Date startTime, Date endTime, String title) {
        if (startTime.after(endTime)) {
            throw new IllegalArgumentException("Start time cannot be after end time");
        }
        this.sponsor = sponsor;
        this.other = other;
        this.startTime = new Date(startTime.getTime());
        this.endTime = new Date(endTime.getTime());
        this.title = title;
    }

    /**
     * Gets the username of the user who initiated this meeting.
     *
     * @return the sponsor's username
     */
    public String getSponsor() {
        return sponsor;
    }

    /**
     * Gets the username of the scheduled user (the other participant).
     *
     * @return the other participant's username
     */
    public String getOther() {
        return other;
    }

    /**
     * Gets the start time of this meeting.
     *
     * @return the start time
     */
    public Date getStartTime() {
        return new Date(startTime.getTime());
    }

    /**
     * Gets the end time of this meeting.
     *
     * @return the end time
     */
    public Date getEndTime() {
        return new Date(endTime.getTime());
    }

    /**
     * Gets the title or label of this meeting.
     *
     * @return the meeting title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Checks if this meeting overlaps with another meeting.
     * Two meetings overlap if their time ranges intersect.
     *
     * @param otherMeeting the other meeting to check against
     * @return true if the meetings overlap, false otherwise
     */
    public boolean overlapsWith(Meeting otherMeeting) {
        return !(this.endTime.before(otherMeeting.getStartTime())
                || this.startTime.after(otherMeeting.getEndTime()));
    }

    /**
     * Compares this meeting with another meeting based on start time.
     *
     * @param other the other meeting to compare to
     * @return a negative integer, zero, or a positive integer as this meeting's
     *         start time is less than, equal to, or greater than the other's
     */
    @Override
    public int compareTo(Meeting other) {
        return this.startTime.compareTo(other.startTime);
    }

    /**
     * Checks if the given user is a participant in this meeting.
     *
     * @param userName the username to check
     * @return true if the user is the sponsor or the other participant
     */
    public boolean involvesUser(String userName) {
        return sponsor.equals(userName) || other.equals(userName);
    }

    /**
     * Gets the other participant's username for a given user.
     *
     * @param userName the username of one participant
     * @return the other participant's username, or null if userName is not involved
     */
    public String getOtherParticipant(String userName) {
        if (userName.equals(sponsor)) {
            return other;
        } else if (userName.equals(other)) {
            return sponsor;
        }
        return null;
    }

    /**
     * Returns a string representation of this meeting.
     *
     * @return a string representation
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Meeting{");
        sb.append("sponsor='").append(sponsor).append("', ");
        sb.append("other='").append(other).append("', ");
        sb.append("startTime=").append(startTime).append(", ");
        sb.append("endTime=").append(endTime).append(", ");
        sb.append("title='").append(title).append("'");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Checks if this meeting is equal to another object.
     * Two meetings are considered equal if they have the same sponsor, other participant,
     * start time, end time, and title.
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
        Meeting meeting = (Meeting) obj;
        return sponsor.equals(meeting.sponsor)
                && other.equals(meeting.other)
                && startTime.equals(meeting.startTime)
                && endTime.equals(meeting.endTime)
                && title.equals(meeting.title);
    }

    /**
     * Returns the hash code for this meeting.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        int result = sponsor.hashCode();
        result = 31 * result + other.hashCode();
        result = 31 * result + startTime.hashCode();
        result = 31 * result + endTime.hashCode();
        result = 31 * result + title.hashCode();
        return result;
    }
}
