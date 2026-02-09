package sef.module15.activity;


import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ServerState state;
    private final CommandProcessor processor;

    public ClientHandler(Socket socket, ServerState state) {
        this.socket = socket;
        this.state = state;
        this.processor = new CommandProcessor(state);
    }

    @Override
    public void run() {
        // try-with-resources for socket + streams (Constraint)
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true)) {

            // Add to connected clients list (bonus broadcast support)
            state.addClient(out);

            out.println("WELCOME. Commands: TIME, UPPER <text>, CUSTOM, QUIT. Or type anything for echo.");

            String line;
            while (true) {
                try {
                    line = in.readLine(); // null means client disconnected
                } catch (SocketTimeoutException timeout) {
                    out.println("ERROR: Timeout (30s). Closing connection.");
                    break;
                }

                if (line == null) {
                    // Must close cleanly when client disconnects (Part A)
                    break;
                }

                String response = processor.handle(line, out);

                // If command processor returns null, it means QUIT handled closing logic
                if (response == null) {
                    break;
                }

                out.println(response);
            }

        } catch (IOException e) {
            System.out.println("Client handler error: " + e.getMessage());
        } finally {
            state.removeClientBySocketWriter(socket);
            System.out.println("Client disconnected: " + socket.getRemoteSocketAddress());
        }
    }
}
