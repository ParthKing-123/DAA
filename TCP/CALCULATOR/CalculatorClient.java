package EXP11;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class CalculatorClient {

   public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);

       // Use the server computer's IP address for a different computer.
       // For testing on the same computer, use 127.0.0.1.
       System.out.print("Enter server IP address (127.0.0.1 for local): ");
       String serverIP = sc.nextLine().trim();

       try (Socket socket = new Socket(serverIP, 5001);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true)) {

           System.out.println("\nConnected to Calculator Server!");

           while (true) {
               System.out.println("\n===== TCP CALCULATOR =====");
               System.out.println("1. Arithmetic Calculator");
               System.out.println("2. Trigonometry Calculator");
               System.out.println("3. Exit");
               System.out.print("Enter your choice: ");

               int choice = Integer.parseInt(sc.nextLine().trim());

               if (choice == 3) {
                   System.out.println("Closing client...");
                   break;
               }

               String request;

               if (choice == 1) {
                   System.out.println("\nArithmetic Operations");
                   System.out.println("ADD, SUB, MUL, DIV, MOD");
                   System.out.print("Enter operation: ");
                   String op = sc.nextLine().trim();

                   System.out.print("Enter first number: ");
                   double a = Double.parseDouble(sc.nextLine().trim());

                   System.out.print("Enter second number: ");
                   double b = Double.parseDouble(sc.nextLine().trim());

                   request = "ARITH|" + op + "|" + a + "|" + b;

               } else if (choice == 2) {
                   System.out.println("\nTrigonometric Operations");
                   System.out.println("SIN, COS, TAN, CSC, SEC, COT");
                   System.out.print("Enter operation: ");
                   String op = sc.nextLine().trim();

                   System.out.print("Enter angle in degrees: ");
                   double angle =
                           Double.parseDouble(sc.nextLine().trim());

                   request = "TRIG|" + op + "|" + angle;

               } else {
                   System.out.println("Invalid menu choice.");
                   continue;
               }

               // Send the request to the server.
               out.println(request);

               // Receive the result from the server.
               String response = in.readLine();

               System.out.println("Server response: " + response);
           }

       } catch (NumberFormatException e) {
           System.out.println("Please enter valid numeric inputs.");
       } catch (ConnectException e) {
           System.out.println(
                   "Cannot connect. Start the server and check its IP and port.");
       } catch (IOException e) {
           System.out.println("Communication error: " + e.getMessage());
       } finally {
           sc.close();
       }
   }
}
