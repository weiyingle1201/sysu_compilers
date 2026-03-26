package agenda;

import agenda.exception.AgendaException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * The presentation layer for the Agenda management system.
 * This class handles command-line interaction, parses commands,
 * and delegates to the AgendaService for business logic.
 *
 * <p>This class demonstrates the Separation of Concerns principle,
 * keeping presentation logic separate from business logic.</p>
 *
 * @author Student
 * @version 1.0
 */
public class AgendaApp {

    private final AgendaService service;
    private final Scanner scanner;
    private final SimpleDateFormat outputFormat;

    /**
     * Constructs a new AgendaApp.
     * Initializes the service and scanner.
     */
    public AgendaApp() {
        this.service = AgendaService.getInstance();
        this.scanner = new Scanner(System.in);
        this.outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    }

    /**
     * Main entry point for the Agenda application.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        AgendaApp app = new AgendaApp();
        app.run();
    }

    /**
     * Runs the main application loop.
     * Displays prompt and processes commands until "quit" is entered.
     */
    public void run() {
        System.out.println("========================================");
        System.out.println("     Agenda Management System v1.0");
        System.out.println("========================================");
        System.out.println();
        printHelp();

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            // Split command into tokens (support quoted strings with spaces)
            List<String> tokenList = new ArrayList<>();
            StringBuilder currentToken = new StringBuilder();
            boolean inQuotes = false;

            for (int i = 0; i < input.length(); i++) {
                char c = input.charAt(i);
                if (c == '"') {
                    inQuotes = !inQuotes;
                } else if (c == ' ' && !inQuotes) {
                    if (currentToken.length() > 0) {
                        tokenList.add(currentToken.toString());
                        currentToken = new StringBuilder();
                    }
                } else {
                    currentToken.append(c);
                }
            }
            if (currentToken.length() > 0) {
                tokenList.add(currentToken.toString());
            }

            String[] tokens = tokenList.toArray(new String[0]);
            String command = tokens[0].toLowerCase();

            try {
                boolean shouldQuit = processCommand(command, tokens);
                if (shouldQuit) {
                    break;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
    }

    /**
     * Processes a command and executes the corresponding operation.
     *
     * @param command the command name
     * @param tokens the command tokens including parameters
     * @return true if the application should quit, false otherwise
     * @throws Exception if an error occurs during command processing
     */
    private boolean processCommand(String command, String[] tokens) throws Exception {
        switch (command) {
            case "register":
                handleRegister(tokens);
                break;

            case "add":
                handleAdd(tokens);
                break;

            case "query":
                handleQuery(tokens);
                break;

            case "delete":
                handleDelete(tokens);
                break;

            case "clear":
                handleClear(tokens);
                break;

            case "batch":
                handleBatch(tokens);
                break;

            case "quit":
                handleQuit();
                return true;

            case "help":
                printHelp();
                break;

            default:
                System.out.println("Unknown command: " + command);
                System.out.println("Type 'help' for available commands");
        }
        return false;
    }

    /**
     * Handles the register command.
     *
     * @param tokens the command tokens
     * @throws AgendaException if registration fails
     */
    private void handleRegister(String[] tokens) throws AgendaException {
        if (tokens.length != 3) {
            System.out.println("Usage: register [userName] [password]");
            return;
        }

        String userName = tokens[1];
        String password = tokens[2];

        try {
            service.register(userName, password);
            System.out.println("Successfully registered user '" + userName + "'");
        } catch (agenda.exception.UserExistsException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Handles the add command.
     *
     * @param tokens the command tokens
     * @throws AgendaException if adding the meeting fails
     */
    private void handleAdd(String[] tokens) throws AgendaException {
        if (tokens.length != 7) {
            System.out.println("Usage: add [userName] [password] [other] [start] [end] [title]");
            System.out.println("Date format: yyyy-MM-dd HH:mm");
            return;
        }

        String userName = tokens[1];
        String password = tokens[2];
        String other = tokens[3];
        String start = tokens[4];
        String end = tokens[5];
        String title = tokens[6];

        service.addMeeting(userName, password, other, start, end, title);
        System.out.println("Successfully added meeting '" + title + "'");
    }

    /**
     * Handles the query command.
     *
     * @param tokens the command tokens
     * @throws AgendaException if query fails
     */
    private void handleQuery(String[] tokens) throws AgendaException {
        if (tokens.length != 5) {
            System.out.println("Usage: query [userName] [password] [start] [end]");
            System.out.println("Date format: yyyy-MM-dd HH:mm");
            return;
        }

        String userName = tokens[1];
        String password = tokens[2];
        String start = tokens[3];
        String end = tokens[4];

        List<Meeting> meetings = service.queryMeetings(userName, password, start, end);

        if (meetings.isEmpty()) {
            System.out.println("No meetings found in the specified time interval");
            return;
        }

        System.out.println("Found " + meetings.size() + " meeting(s):");
        System.out.println("----------------------------------------");
        for (Meeting meeting : meetings) {
            printMeeting(userName, meeting);
            System.out.println("----------------------------------------");
        }
    }

    /**
     * Handles the delete command.
     *
     * @param tokens the command tokens
     * @throws AgendaException if deletion fails
     */
    private void handleDelete(String[] tokens) throws AgendaException {
        if (tokens.length != 4) {
            System.out.println("Usage: delete [userName] [password] [meetingId]");
            System.out.println("Note: meetingId is the meeting title");
            return;
        }

        String userName = tokens[1];
        String password = tokens[2];
        String meetingId = tokens[3];

        boolean deleted = service.deleteMeeting(userName, password, meetingId);
        if (deleted) {
            System.out.println("Successfully deleted meeting '" + meetingId + "'");
        } else {
            System.out.println("Meeting '" + meetingId + "' not found");
        }
    }

    /**
     * Handles the clear command.
     *
     * @param tokens the command tokens
     * @throws AgendaException if clearing fails
     */
    private void handleClear(String[] tokens) throws AgendaException {
        if (tokens.length != 3) {
            System.out.println("Usage: clear [userName] [password]");
            return;
        }

        String userName = tokens[1];
        String password = tokens[2];

        service.clearMeetings(userName, password);
        System.out.println("Successfully cleared all meetings for user '" + userName + "'");
    }

    /**
     * Handles the batch command.
     *
     * @param tokens the command tokens
     * @throws Exception if batch processing fails
     */
    private void handleBatch(String[] tokens) throws Exception {
        if (tokens.length != 2) {
            System.out.println("Usage: batch [fileName]");
            return;
        }

        String fileName = tokens[1];
        processBatchFile(fileName);
    }

    /**
     * Processes a batch file containing commands.
     *
     * @param fileName the batch file path
     * @throws Exception if file processing fails
     */
    private void processBatchFile(String fileName) throws Exception {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            int lineNumber = 0;

            System.out.println("Processing batch file: " + fileName);
            System.out.println("----------------------------------------");

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                System.out.println("[Line " + lineNumber + "] $ " + line);

                // Split command into tokens
                String[] tokens = line.split("\\s+");
                String command = tokens[0].toLowerCase();

                try {
                    boolean shouldQuit = processCommand(command, tokens);
                    if (shouldQuit) {
                        System.out.println("Batch processing stopped by 'quit' command");
                        break;
                    }
                } catch (Exception e) {
                    System.out.println("Error at line " + lineNumber + ": " + e.getMessage());
                }
                System.out.println();
            }

            System.out.println("----------------------------------------");
            System.out.println("Batch processing completed");
        } catch (IOException e) {
            System.out.println("Error reading batch file: " + e.getMessage());
        }
    }

    /**
     * Handles the quit command.
     */
    private void handleQuit() {
        System.out.println("Thank you for using the Agenda Management System!");
    }

    /**
     * Prints help information for available commands.
     */
    private void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  register [userName] [password]");
        System.out.println("    - Register a new user");
        System.out.println();
        System.out.println("  add [userName] [password] [other] [start] [end] [title]");
        System.out.println("    - Add a new meeting (date format: yyyy-MM-dd HH:mm)");
        System.out.println();
        System.out.println("  query [userName] [password] [start] [end]");
        System.out.println("    - Query meetings in a time interval");
        System.out.println();
        System.out.println("  delete [userName] [password] [meetingId]");
        System.out.println("    - Delete a meeting (meetingId is the title)");
        System.out.println();
        System.out.println("  clear [userName] [password]");
        System.out.println("    - Clear all meetings for a user");
        System.out.println();
        System.out.println("  batch [fileName]");
        System.out.println("    - Execute commands from a batch file");
        System.out.println();
        System.out.println("  quit");
        System.out.println("    - Exit the program");
        System.out.println();
    }

    /**
     * Prints a meeting's details.
     *
     * @param currentUser the current user (to show correct participant)
     * @param meeting the meeting to print
     */
    private void printMeeting(String currentUser, Meeting meeting) {
        System.out.println("Title:   " + meeting.getTitle());
        System.out.println("Sponsor: " + meeting.getSponsor());
        System.out.println("Other:   " + meeting.getOther());
        System.out.println("Start:   " + outputFormat.format(meeting.getStartTime()));
        System.out.println("End:     " + outputFormat.format(meeting.getEndTime()));
    }

    /**
     * Closes the scanner when the app is done.
     */
    public void close() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
