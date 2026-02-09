package sef.module15.activity;


import java.io.*;
import java.net.Socket;

public class TcpClientApp {

    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 9090);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
             BufferedReader user = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Connected to server.");
            System.out.println("SERVER: " + in.readLine());

            String line;
            while (true) {
                System.out.print("> ");
                line = user.readLine();
                if (line == null) break;

                out.println(line);

                String response = in.readLine();
                if (response == null) break;

                System.out.println("SERVER: " + response);

                if (line.trim().equalsIgnoreCase("QUIT")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
