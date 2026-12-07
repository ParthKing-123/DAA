package UDP.MULTITHREAD;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UDPChatServer {

   private static final int PORT = 5004;
   private static final int BUFFER_SIZE = 4096;

   private static final Map<SocketAddress, String> clients =
           new ConcurrentHashMap<>();

   private static DatagramSocket serverSocket;

   public static void main(String[] args) {
       System.out.println("===== MULTITHREADED UDP CHAT SERVER =====");

       try {
           serverSocket = new DatagramSocket(PORT);

           System.out.println("Server listening on UDP port " + PORT);
           System.out.println("Waiting for chat messages...");

           // A dedicated thread receives and processes datagrams.
           Thread receiver = new Thread(() -> {
               byte[] buffer = new byte[BUFFER_SIZE];

               while (!serverSocket.isClosed()) {
                   try {
                       DatagramPacket packet =
                               new DatagramPacket(buffer, buffer.length);

                       serverSocket.receive(packet);

                       String message = new String(
                               packet.getData(),
                               packet.getOffset(),
                               packet.getLength(),
                               StandardCharsets.UTF_8);

                       SocketAddress clientAddress =
                               new InetSocketAddress(
                                       packet.getAddress(),
                                       packet.getPort());

                       // Process each received datagram independently.
                       Thread handler = new Thread(
                               () -> processMessage(message, clientAddress));

                       handler.start();

                   } catch (SocketException e) {
                       if (!serverSocket.isClosed()) {
                           System.out.println(
                                   "Socket error: " + e.getMessage());
                       }
                   } catch (IOException e) {
                       System.out.println(
                               "Receive error: " + e.getMessage());
                   }
               }
           });

           receiver.start();
           receiver.join();

       } catch (IOException e) {
           System.out.println("Server error: " + e.getMessage());
       } catch (InterruptedException e) {
           Thread.currentThread().interrupt();
       } finally {
           if (serverSocket != null && !serverSocket.isClosed()) {
               serverSocket.close();
           }
       }
   }

   private static void processMessage(
           String message, SocketAddress sender) {

       if (message.startsWith("JOIN|")) {
           String username = message.substring(5).trim();

           if (username.isEmpty()) {
               return;
           }

           clients.put(sender, username);

           System.out.println(username + " joined from " + sender);

           broadcast("*** " + username + " joined the chat ***");
       } else if (message.equals("LEAVE")) {
           String username = clients.remove(sender);

           if (username != null) {
               System.out.println(username + " left the chat.");
               broadcast("*** " + username + " left the chat ***");
           }
       } else if (message.startsWith("MSG|")) {
           String username = clients.get(sender);

           if (username != null) {
               String text = message.substring(4);
               String formatted = username + ": " + text;

               System.out.println(formatted);
               broadcast(formatted);
           }
       }
   }

   private static void broadcast(String message) {
       byte[] data = message.getBytes(StandardCharsets.UTF_8);

       for (SocketAddress address : clients.keySet()) {
           try {
               InetSocketAddress target = (InetSocketAddress) address;

               DatagramPacket packet = new DatagramPacket(
                       data,
                       data.length,
                       target.getAddress(),
                       target.getPort());

               synchronized (serverSocket) {
                   if (!serverSocket.isClosed()) {
                       serverSocket.send(packet);
                   }
               }

           } catch (IOException e) {
               System.out.println(
                       "Could not send message: " + e.getMessage());
           }
       }
   }
}
