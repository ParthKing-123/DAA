package EXP16;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class DNSLookup {

   public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);

       System.out.println("===== DNS LOOKUP PROGRAM =====");
       System.out.println("1. Domain Name to IP Address");
       System.out.println("2. IP Address to Hostname");
       System.out.print("Enter your choice: ");

       int choice;

       try {
           choice = Integer.parseInt(sc.nextLine().trim());

           switch (choice) {
               case 1:
                   System.out.print("Enter domain name (e.g., google.com): ");
                   String domain = sc.nextLine().trim();

                   InetAddress[] addresses =
                           InetAddress.getAllByName(domain);

                   System.out.println("\nIP address(es) of " + domain + ":");

                   for (InetAddress address : addresses) {
                       System.out.println(address.getHostAddress());
                   }
                   break;

               case 2:
                   System.out.print("Enter IP address: ");
                   String ip = sc.nextLine().trim();

                   // Validate that the input is an IPv4 or IPv6 literal.
                   if (!isIPAddress(ip)) {
                       System.out.println("Invalid IP address format.");
                       break;
                   }

                   InetAddress address = InetAddress.getByName(ip);
                   String hostname = address.getCanonicalHostName();

                   System.out.println("\nIP Address: " + ip);

                   if (hostname.equals(ip)) {
                       System.out.println(
                               "No reverse DNS hostname found.");
                   } else {
                       System.out.println("Hostname: " + hostname);
                   }
                   break;

               default:
                   System.out.println("Invalid choice.");
           }

       } catch (UnknownHostException e) {
           System.out.println(
                   "DNS lookup failed. Check the input or network connection.");
       } catch (Exception e) {
           System.out.println("Error: " + e.getMessage());
       } finally {
           sc.close();
       }
   }

   private static boolean isIPAddress(String ip) {
       // IPv4 validation
       if (ip.matches(
               "^(\\d{1,3}\\.){3}\\d{1,3}$")) {
           String[] parts = ip.split("\\.");

           for (String part : parts) {
               int value = Integer.parseInt(part);
               if (value > 255) {
                   return false;
               }
           }
           return true;
       }

       // Basic IPv6 literal validation, including compressed forms.
       return ip.matches(
               "(?i)^[0-9a-f:]+$") && ip.contains(":")
               && ip.matches("(?i)^[0-9a-f]{0,4}(:[0-9a-f]{0,4}){2,7}$");
   }
}
