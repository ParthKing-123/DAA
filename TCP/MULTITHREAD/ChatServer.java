package TCP.MULTITHREAD;

import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {

    private static final int PORT = 5003;

    private static final Set<PrintWriter> clients =
            Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {

        System.out.println("===== TCP CHAT SERVER =====");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for clients...\n");

            while (true) {
                Socket socket = serverSocket.accept();

                System.out.println(
                        "Client connected: " +
                        socket.getInetAddress()
                );

                Thread clientThread = new Thread(
                        () -> handleClient(socket)
                );

                clientThread.start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket socket) {

        PrintWriter out = null;

        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(), "UTF-8"));

            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(), "UTF-8"), true)
        ) {

            out = writer;
            clients.add(out);

            String username = in.readLine();

            if (username == null || username.trim().isEmpty()) {
                username = "Guest";
            }

            broadcast("SERVER: " + username + " joined the chat.");

            String message;

            while ((message = in.readLine()) != null) {

                if (message.equalsIgnoreCase("/exit")) {
                    break;
                }

                System.out.println(username + ": " + message);

                broadcast(username + ": " + message);
            }

        } catch (IOException e) {
            System.out.println("A client disconnected.");
        } finally {

            if (out != null) {
                clients.remove(out);
            }

            try {
                socket.close();
            } catch (IOException ignored) {
            }

            System.out.println("Client connection closed.");
        }
    }

    private static void broadcast(String message) {

        synchronized (clients) {
            for (PrintWriter client : clients) {
                client.println(message);
            }
        }
    }
}