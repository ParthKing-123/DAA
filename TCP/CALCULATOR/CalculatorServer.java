package EXP11;

import java.io.*;
import java.net.*;

public class CalculatorServer {

   public static void main(String[] args) {
       final int PORT = 5001;

       try (ServerSocket serverSocket = new ServerSocket(PORT)) {
           System.out.println("Calculator Server started on port " + PORT);
           System.out.println("Waiting for a client...");

           while (true) {
               try (Socket socket = serverSocket.accept();
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));
                    PrintWriter out = new PrintWriter(
                            socket.getOutputStream(), true)) {

                   System.out.println("Client connected: "
                           + socket.getInetAddress().getHostAddress());

                   String request;

                   while ((request = in.readLine()) != null) {
                       System.out.println("Received: " + request);

                       String response = calculate(request);
                       out.println(response);

                       System.out.println("Sent: " + response);
                   }

                   System.out.println("Client disconnected.");

               } catch (IOException e) {
                   System.out.println("Client connection error: "
                           + e.getMessage());
               }
           }

       } catch (IOException e) {
           System.out.println("Server error: " + e.getMessage());
       }
   }

   private static String calculate(String request) {
       try {
           String[] parts = request.split("\\|");

           if (parts[0].equalsIgnoreCase("ARITH")) {
               String operation = parts[1];
               double a = Double.parseDouble(parts[2]);
               double b = Double.parseDouble(parts[3]);
               double result;

               switch (operation.toUpperCase()) {
                   case "ADD":
                       result = a + b;
                       break;

                   case "SUB":
                       result = a - b;
                       break;

                   case "MUL":
                       result = a * b;
                       break;

                   case "DIV":
                       if (b == 0)
                           return "ERROR: Division by zero";
                       result = a / b;
                       break;

                   case "MOD":
                       if (b == 0)
                           return "ERROR: Modulus by zero";
                       result = a % b;
                       break;

                   default:
                       return "ERROR: Invalid arithmetic operation";
               }

               return "RESULT: " + result;
           }

           if (parts[0].equalsIgnoreCase("TRIG")) {
               String operation = parts[1].toUpperCase();
               double degrees = Double.parseDouble(parts[2]);
               double radians = Math.toRadians(degrees);
               double result;

               switch (operation) {
                   case "SIN":
                       result = Math.sin(radians);
                       break;

                   case "COS":
                       result = Math.cos(radians);
                       break;

                   case "TAN":
                       if (Math.abs(Math.cos(radians)) < 1e-10)
                           return "ERROR: Tangent is undefined";
                       result = Math.tan(radians);
                       break;

                   case "CSC":
                       if (Math.abs(Math.sin(radians)) < 1e-10)
                           return "ERROR: Cosecant is undefined";
                       result = 1.0 / Math.sin(radians);
                       break;

                   case "SEC":
                       if (Math.abs(Math.cos(radians)) < 1e-10)
                           return "ERROR: Secant is undefined";
                       result = 1.0 / Math.cos(radians);
                       break;

                   case "COT":
                       if (Math.abs(Math.sin(radians)) < 1e-10)
                           return "ERROR: Cotangent is undefined";
                       result = Math.cos(radians) / Math.sin(radians);
                       break;

                   default:
                       return "ERROR: Invalid trigonometric operation";
               }

               return "RESULT: " + result;
           }

           return "ERROR: Invalid request type";

       } catch (Exception e) {
           return "ERROR: Invalid input";
       }
   }
}
