package sef.module15.activity;


import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ServerState {

    private final Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();

    public void addClient(PrintWriter out) {
        clients.add(out);
    }

    public void removeClient(PrintWriter out) {
        clients.remove(out);
    }

    // Simple broadcast to all connected clients
    public void broadcast(String message) {
        for (PrintWriter out : clients) {
            out.println(message);
        }
    }

    // Helper: in our handler we close socket automatically; just a safe cleanup method
    public void removeClientBySocketWriter(Socket socket) {
        // No direct mapping socket->writer in this simple version,
        // but cleanup happens automatically when a writer is removed on disconnect in handler.
        // You can ignore this method or later improve mapping if needed.
    }
}
