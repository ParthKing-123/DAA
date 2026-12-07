package TCP.MULTITHREAD;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {

   private static final int PORT = 5003;

   public static void main(String[] args) {

       Scanner sc = new Scanner(System.in);

       System.out.println("===== TCP CHAT CLIENT =====");

       System.out.print(
           "Enter server IP (127.0.0.1 for same computer): ");
       String serverIP = sc.nextLine().trim();

       System.out.print("Enter your username: ");
       String username = sc.nextLine().trim();

       if (username.isEmpty()) {
           username = "Guest";
       }

       try (
           Socket socket = new Socket(serverIP, PORT);

           BufferedReader in = new BufferedReader(
               new InputStreamReader(
                   socket.getInputStream(), "UTF-8"
               )
           );

           PrintWriter out = new PrintWriter(
               new OutputStreamWriter(
                   socket.getOutputStream(), "UTF-8"
               ), true
           )
       ) {
           // Send username to the server.
           out.println(username);

           System.out.println("\nConnected to chat server!");
           System.out.println("Type your messages and press Enter.");
           System.out.println("Type /exit to leave the chat.\n");

           // Separate thread receives messages continuously.
           Thread receiver = new Thread(() -> {
               try {
                   String message;

                   while ((message = in.readLine()) != null) {
                       System.out.println("\n" + message);
                       System.out.print("> ");
                   }

                   System.out.println("\nServer disconnected.");

               } catch (IOException e) {
                   System.out.println("\nConnection closed.");
               }
           });

           receiver.setDaemon(true);
           receiver.start();

           // Main thread sends messages.
           while (true) {
               System.out.print("> ");

               String message = sc.nextLine();
               out.println(message);

               if (message.equalsIgnoreCase("/exit")) {
                   break;
               }
           }

       } catch (ConnectException e) {
           System.out.println(
               "Connection failed. Start the server and check its IP and port."
           );

       } catch (IOException e) {
           System.out.println("Chat error: " + e.getMessage());

       } finally {
           sc.close();
       }
   }
}
