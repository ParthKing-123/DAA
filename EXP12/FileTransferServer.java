package EXP12;

import java.io.*;
import java.net.*;
import java.nio.file.*;

public class FileTransferServer {

   private static final int PORT = 5002;
   private static final String SAVE_DIR = "received_files";

   public static void main(String[] args) {
       try {
           Files.createDirectories(Paths.get(SAVE_DIR));

           try (ServerSocket serverSocket = new ServerSocket(PORT)) {
               System.out.println("File Transfer Server started.");
               System.out.println("Listening on port: " + PORT);
               System.out.println("Files will be saved in: " + SAVE_DIR);
               System.out.println("Waiting for sender...");

               while (true) {
                   try (Socket socket = serverSocket.accept();
                        DataInputStream in = new DataInputStream(
                                new BufferedInputStream(
                                        socket.getInputStream()))) {

                       System.out.println("\nConnected to: "
                               + socket.getInetAddress().getHostAddress());

                       String type = in.readUTF().toUpperCase();
                       String fileName = Paths.get(in.readUTF())
                               .getFileName().toString();
                       long fileSize = in.readLong();

                       if (!type.equals("AUDIO") && !type.equals("VIDEO")) {
                           System.out.println("Rejected: Invalid file type.");
                           continue;
                       }

                       if (fileSize < 0) {
                           System.out.println("Rejected: Invalid file size.");
                           continue;
                       }

                       String lowerName = fileName.toLowerCase();

                       boolean validAudio = lowerName.matches(
                               ".*\\.(mp3|wav|aac|m4a|ogg|flac)$");

                       boolean validVideo = lowerName.matches(
                               ".*\\.(mp4|avi|mkv|mov|wmv|webm|mpeg|mpg)$");

                       if ((type.equals("AUDIO") && !validAudio)
                               || (type.equals("VIDEO") && !validVideo)) {
                           System.out.println(
                                   "Rejected: File extension doesn't match type.");
                           continue;
                       }

                       Path destination = Paths.get(SAVE_DIR, fileName);

                       if (Files.exists(destination)) {
                           destination = Paths.get(
                                   SAVE_DIR,
                                   System.currentTimeMillis() + "_" + fileName);
                       }

                       System.out.println("File type: " + type);
                       System.out.println("Receiving: " + fileName);
                       System.out.println("File size: " + fileSize + " bytes");

                       try (OutputStream fileOut = new BufferedOutputStream(
                               Files.newOutputStream(destination))) {

                           byte[] buffer = new byte[8192];
                           long remaining = fileSize;

                           while (remaining > 0) {
                               int bytesToRead = (int) Math.min(
                                       buffer.length, remaining);

                               int bytesRead = in.read(buffer, 0, bytesToRead);

                               if (bytesRead == -1) {
                                   throw new EOFException(
                                           "Connection ended before transfer completed.");
                               }

                               fileOut.write(buffer, 0, bytesRead);
                               remaining -= bytesRead;
                           }
                       } catch (IOException e) {
                           Files.deleteIfExists(destination);
                           throw e;
                       }

                       System.out.println("Transfer completed successfully!");
                       System.out.println("Saved at: "
                               + destination.toAbsolutePath());

                   } catch (IOException e) {
                       System.out.println("Transfer failed: "
                               + e.getMessage());
                   }
               }
           }
       } catch (IOException e) {
           System.out.println("Server error: " + e.getMessage());
       }
   }
}
