import java.net.*;
import java.io.*;

public class ServerTCP {

    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(4444);

        System.out.println("TCP Server started...");
        System.out.println("Waiting for client connection...");

        Socket s = ss.accept();

        System.out.println("Client connected successfully!\n");

        DataInputStream din =
                new DataInputStream(s.getInputStream());

        DataOutputStream dout =
                new DataOutputStream(s.getOutputStream());

        BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in));

        while (true) {

            System.out.println("\n===== TCP SERVER MENU =====");
            System.out.println("Normal message: MSG Hello Client");
            System.out.println("Arithmetic: ADD 10 5");
            System.out.println("Arithmetic: SUB 10 5");
            System.out.println("Arithmetic: MUL 10 5");
            System.out.println("Arithmetic: DIV 10 5");
            System.out.println("Trigonometry: SIN 30");
            System.out.println("Trigonometry: COS 60");
            System.out.println("Trigonometry: TAN 45");
            System.out.println("Type STOP to exit");
            System.out.print("\nEnter command: ");

            String command = br.readLine();

            if (command == null) {
                break;
            }

            command = command.trim();

            dout.writeUTF(command);
            dout.flush();

            if (command.equalsIgnoreCase("STOP")) {
                System.out.println("Closing connection...");
                break;
            }

            // Receive the response or calculation result
            String response = din.readUTF();

            System.out.println("Client response: " + response);
        }

        din.close();
        dout.close();
        s.close();
        ss.close();

        System.out.println("Server closed.");
    }
}