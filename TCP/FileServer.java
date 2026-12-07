import java.io.*;
import java.net.*;

public class FileServer {
    public static void main(String[] args) {
        int port = 5001;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("File Server started...");
            System.out.println("Waiting for client...");

            try (Socket socket = serverSocket.accept();
                 DataInputStream input = new DataInputStream(
                     socket.getInputStream())) {

                System.out.println("Client connected!");

                String fileName = input.readUTF();
                long fileSize = input.readLong();

                try (FileOutputStream fileOutput =
                         new FileOutputStream("received_" + fileName)) {

                    byte[] buffer = new byte[4096];
                    long remaining = fileSize;

                    while (remaining > 0) {
                        int count = input.read(
                            buffer, 0,
                            (int) Math.min(buffer.length, remaining));

                        if (count == -1) {
                            throw new EOFException("File transfer interrupted");
                        }

                        fileOutput.write(buffer, 0, count);
                        remaining -= count;
                    }
                }

                System.out.println("File received successfully!");
                System.out.println("Saved as: received_" + fileName);
                System.out.println("File size: " + fileSize + " bytes");
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
