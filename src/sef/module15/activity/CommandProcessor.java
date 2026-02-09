package sef.module15.activity;



import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class CommandProcessor {

    private final ServerState state;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public CommandProcessor(ServerState state) {
        this.state = state;
    }

    public String handle(String line, PrintWriter clientOut) {
        String trimmed = line.trim();

        // Part B: QUIT
        if (trimmed.equalsIgnoreCase("QUIT")) {
            clientOut.println("BYE. Connection closing.");
            return null; // signals handler to stop loop
        }

        // Part B: TIME
        if (trimmed.equalsIgnoreCase("TIME")) {
            return "TIME: " + LocalTime.now().format(TIME_FMT);
        }

        // Part B: UPPER <text>
        if (trimmed.toUpperCase().startsWith("UPPER ")) {
            String text = trimmed.substring(6); // after "UPPER "
            return "UPPER: " + text.toUpperCase();
        }

        // Part B: CUSTOM (your own command)
        // Example: CUSTOM -> returns a “secret” motivational line
        if (trimmed.equalsIgnoreCase("CUSTOM")) {
            return "CUSTOM: Keep going — small steps daily.";
        }

        // Bonus optional: broadcast mini-chat
        // e.g., "BROADCAST hello everyone"
        if (trimmed.toUpperCase().startsWith("BROADCAST ")) {
            String msg = trimmed.substring(10);
            state.broadcast("CHAT: " + msg);
            return "OK: Broadcast sent";
        }


        // If it looks like a command word but isn't valid -> error
        // We treat single-word uppercase-ish commands as commands.
        if (trimmed.matches("^[A-Za-z]+.*") && trimmed.split("\\s+").length >= 1) {
            String cmd = trimmed.split("\\s+")[0];
            boolean looksLikeCommand = cmd.equals(cmd.toUpperCase()) || cmd.length() <= 8;
            if (looksLikeCommand && (
                    cmd.equalsIgnoreCase("TIME") ||
                            cmd.equalsIgnoreCase("UPPER") ||
                            cmd.equalsIgnoreCase("QUIT") ||
                            cmd.equalsIgnoreCase("CUSTOM") ||
                            cmd.equalsIgnoreCase("BROADCAST")
            ) == false) {
                // Invalid command (Part B)
                // Note: plain text still echoes, so we only error if it seems command-like.
                // If you want STRICT commands only, remove this "looksLikeCommand" rule.
                return "ERROR: Unknown command";
            }
        }

        // Part A: default echo
        return "ECHO: " + line;
    }
}
