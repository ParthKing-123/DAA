package UDP.MULTITHREAD;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPChatClient {

   private static final int SERVER_PORT = 5004;
   private static final int BUFFER_SIZE = 4096;

   public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
       DatagramSocket socket = null;

       try {
           System.out.println("===== UDP CHAT CLIENT =====");

           System.out.print(
                   "Enter server IP (127.0.0.1 for same computer): ");
           String serverIP = sc.nextLine().trim();

           System.out.print("Enter your username: ");
           String username = sc.nextLine().trim();

           if (username.isEmpty()) {
               username = "Guest";
           }

           InetAddress serverAddress =
                   InetAddress.getByName(serverIP);

           socket = new DatagramSocket();
           socket.setSoTimeout(0);

           final DatagramSocket clientSocket = socket;

           // Dedicated thread receives messages from the server.
           Thread receiver = new Thread(() -> {
               byte[] buffer = new byte[BUFFER_SIZE];

               while (!clientSocket.isClosed()) {
                   try {
                       DatagramPacket packet =
                               new DatagramPacket(buffer, buffer.length);

                       clientSocket.receive(packet);

                       String message = new String(
                               packet.getData(),
                               packet.getOffset(),
                               packet.getLength(),
                               StandardCharsets.UTF_8);

                       System.out.println("\n" + message);
                       System.out.print("> ");

                   } catch (SocketException e) {
                       break;
                   } catch (IOException e) {
                       System.out.println(
                               "\nReceive error: " + e.getMessage());
                   }
               }
           });

           receiver.setDaemon(true);
           receiver.start();

           // Register the client with the server.
           sendMessage(socket, serverAddress, username, "JOIN|" + username);

           System.out.println("\nConnected to UDP chat server.");
           System.out.println("Type messages and press Enter.");
           System.out.println("Type /exit to leave.\n");

           while (true) {
               System.out.print("> ");
               String message = sc.nextLine();

               if (message.equalsIgnoreCase("/exit")) {
                   sendMessage(socket, serverAddress,
                           username, "LEAVE");
                   break;
               }

               sendMessage(socket, serverAddress,
                       username, "MSG|" + message);
           }

       } catch (UnknownHostException e) {
           System.out.println("Invalid server IP address.");
       } catch (SocketException e) {
           System.out.println("Socket error: " + e.getMessage());
       } catch (IOException e) {
           System.out.println("Client error: " + e.getMessage());
       } finally {
           if (socket != null && !socket.isClosed()) {
               socket.close();
           }
           sc.close();
       }
   }

   private static void sendMessage(
           DatagramSocket socket,
           InetAddress address,
           String username,
           String message) throws IOException {

       byte[] data = message.getBytes(StandardCharsets.UTF_8);

       DatagramPacket packet = new DatagramPacket(
               data,
               data.length,
               address,
               SERVER_PORT);

       socket.send(packet);
   }
}
