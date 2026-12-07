import java.net.*;
import java.io.*;

public class ClientTCP {

    public static void main(String[] args) throws Exception {

        Socket s = new Socket("127.0.0.1", 4444);

        DataInputStream din =
                new DataInputStream(s.getInputStream());

        DataOutputStream dout =
                new DataOutputStream(s.getOutputStream());

        System.out.println("Connected to TCP Server!");
        System.out.println("Waiting for server commands...\n");

        while (true) {

            String command = din.readUTF();

            System.out.println("\nReceived from Server: " + command);

            if (command.equalsIgnoreCase("STOP")) {
                System.out.println("Server ended the connection.");
                break;
            }

            String response;

            try {

                String[] parts = command.trim().split("\\s+");

                String operation = parts[0].toUpperCase();

                switch (operation) {

                    case "MSG":
                        response = "Message received: "
                                + command.substring(3).trim();
                        break;

                    case "ADD":
                    case "SUB":
                    case "MUL":
                    case "DIV": {

                        if (parts.length != 3) {
                            throw new IllegalArgumentException(
                                    "Use OPERATION number1 number2");
                        }

                        double a = Double.parseDouble(parts[1]);
                        double b = Double.parseDouble(parts[2]);

                        double result;

                        switch (operation) {
                            case "ADD":
                                result = a + b;
                                break;

                            case "SUB":
                                result = a - b;
                                break;

                            case "MUL":
                                result = a * b;
                                break;

                            default:
                                if (b == 0) {
                                    throw new ArithmeticException(
                                            "Division by zero is undefined.");
                                }
                                result = a / b;
                        }

                        response = "RESULT: " + result;
                        break;
                    }

                    case "SIN":
                    case "COS":
                    case "TAN": {

                        if (parts.length != 2) {
                            throw new IllegalArgumentException(
                                    "Use SIN/COS/TAN angleInDegrees");
                        }

                        double degrees =
                                Double.parseDouble(parts[1]);

                        double radians = Math.toRadians(degrees);

                        double result;

                        switch (operation) {
                            case "SIN":
                                result = Math.sin(radians);
                                break;

                            case "COS":
                                result = Math.cos(radians);
                                break;

                            default:
                                if (Math.abs(
                                        Math.cos(radians)) < 1e-10) {
                                    throw new ArithmeticException(
                                            "TAN is undefined at this angle.");
                                }
                                result = Math.tan(radians);
                        }

                        response = "RESULT: " + result;
                        break;
                    }

                    default:
                        response = "Invalid command. Please try again.";
                }

            } catch (IllegalArgumentException
                     | ArithmeticException e) {

                response = "ERROR: " + e.getMessage();
            }

            System.out.println("Sending response: " + response);

            dout.writeUTF(response);
            dout.flush();
        }

        din.close();
        dout.close();
        s.close();

        System.out.println("Client closed.");
    }
}