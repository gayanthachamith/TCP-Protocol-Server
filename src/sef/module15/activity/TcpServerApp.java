package sef.module15.activity;


import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServerApp {

    public static final int PORT = 9090;
    public static final int CLIENT_TIMEOUT_MS = 30_000; // 30 seconds

    public static void main(String[] args) {
        System.out.println("TCP Server starting on port " + PORT + " ...");

        ServerState state = new ServerState();
        ExecutorService pool = Executors.newFixedThreadPool(20); // thread pool (Part C)

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            // Optional: so accept() doesn't block forever (lets you add shutdown logic later)
            serverSocket.setSoTimeout(2000);

            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    clientSocket.setSoTimeout(CLIENT_TIMEOUT_MS);

                    System.out.println("Client connected: " + clientSocket.getRemoteSocketAddress());

                    pool.submit(new ClientHandler(clientSocket, state));
                } catch (SocketTimeoutException ignored) {
                    // just loop again
                }
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdown();
            System.out.println("Server stopped.");
        }
    }
}

