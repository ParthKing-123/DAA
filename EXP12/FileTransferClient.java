package EXP12;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Scanner;

public class FileTransferClient {

   private static final int PORT = 5002;

   public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);

       try {
           System.out.println("===== TCP MEDIA FILE TRANSFER =====");
           System.out.println("1. Audio File Transfer");
           System.out.println("2. Video File Transfer");
           System.out.print("Enter your choice: ");

           String choice = sc.nextLine().trim();

           String type;

           if (choice.equals("1")) {
               type = "AUDIO";
           } else if (choice.equals("2")) {
               type = "VIDEO";
           } else {
               System.out.println("Invalid choice.");
               return;
           }

           System.out.print("Enter receiver IP address "
                   + "(127.0.0.1 for same computer): ");
           String serverIP = sc.nextLine().trim();

           System.out.print("Enter full path of the file: ");
           String filePath = sc.nextLine().trim();

           Path path = Paths.get(filePath).toAbsolutePath().normalize();

           if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
               System.out.println("Error: File does not exist or cannot be read.");
               return;
           }

           String fileName = path.getFileName().toString().toLowerCase();

           boolean validAudio = fileName.matches(
                   ".*\\.(mp3|wav|aac|m4a|ogg|flac)$");

           boolean validVideo = fileName.matches(
                   ".*\\.(mp4|avi|mkv|mov|wmv|webm|mpeg|mpg)$");

           if ((type.equals("AUDIO") && !validAudio)
                   || (type.equals("VIDEO") && !validVideo)) {
               System.out.println(
                       "Error: File extension doesn't match selected type.");
               return;
           }

           long fileSize = Files.size(path);

           System.out.println("\nConnecting to receiver...");

           try (Socket socket = new Socket(serverIP, PORT);
                DataOutputStream out = new DataOutputStream(
                        new BufferedOutputStream(
                                socket.getOutputStream()));
                InputStream fileIn = new BufferedInputStream(
                        Files.newInputStream(path))) {

               out.writeUTF(type);
               out.writeUTF(path.getFileName().toString());
               out.writeLong(fileSize);

               byte[] buffer = new byte[8192];
               int bytesRead;
               long totalSent = 0;

               while ((bytesRead = fileIn.read(buffer)) != -1) {
                   out.write(buffer, 0, bytesRead);
                   totalSent += bytesRead;
               }

               out.flush();

               System.out.println("File sent successfully.");
               System.out.println("Type: " + type);
               System.out.println("File: " + path.getFileName());
               System.out.println("Bytes sent: " + totalSent);
               System.out.println("Receiver IP: " + serverIP);
           }

       } catch (ConnectException e) {
           System.out.println(
                   "Connection failed. Start the server and check the IP and port.");
       } catch (IOException e) {
           System.out.println("File transfer error: " + e.getMessage());
       } finally {
           sc.close();
       }
   }
}
