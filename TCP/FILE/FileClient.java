package TCP;

import java.io.*;
import java.net.*;

public class FileClient {
    public static void main(String[] args) {
        String fileName = "sample.txt";
        String serverAddress = "localhost";
        int port = 5001;

        File file = new File(fileName);

        if (!file.isFile()) {
            System.out.println("File not found: " + fileName);
            return;
        }

        try (Socket socket = new Socket(serverAddress, port);
             DataOutputStream output = new DataOutputStream(
                 socket.getOutputStream());
             FileInputStream fileInput = new FileInputStream(file)) {

            output.writeUTF(file.getName());
            output.writeLong(file.length());

            byte[] buffer = new byte[4096];
            int count;

            while ((count = fileInput.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }

            output.flush();
            System.out.println("File sent successfully!");

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
