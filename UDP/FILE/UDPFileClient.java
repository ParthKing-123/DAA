package UDP;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPFileClient {

    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 4445;
    private static final int BUFFER_SIZE = 1024;
    private static final int TIMEOUT = 2000;
    private static final int MAX_RETRIES = 5;

    public static void main(String[] args) throws Exception {

        String filePath;
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Enter full path of file to send: ");
            filePath = sc.nextLine().trim();
        }

        File file = new File(filePath);

        if (!file.isFile()) {
            System.out.println("File not found!");
            return;
        }

        try (DatagramSocket socket = new DatagramSocket();
             FileInputStream fis = new FileInputStream(file)) {

            socket.setSoTimeout(TIMEOUT);

            InetAddress serverAddress =
                    InetAddress.getByName(SERVER_IP);

            // Send filename first.
            byte[] nameData =
                    ("FILE:" + file.getName()).getBytes();

            DatagramPacket namePacket = new DatagramPacket(
                    nameData, nameData.length,
                    serverAddress, SERVER_PORT);

            socket.send(namePacket);

            System.out.println("\nSending file: " + file.getName());

            byte[] data = new byte[BUFFER_SIZE];
            int packetNumber = 0;

            while (true) {

                int bytesRead = fis.read(data);

                // Zero-length packet marks end of file.
                if (bytesRead == -1) {
                    sendPacket(socket, serverAddress,
                            packetNumber, new byte[0], 0);
                    waitForAck(socket, packetNumber + 1);
                    break;
                }

                boolean acknowledged = false;

                for (int attempt = 1;
                     attempt <= MAX_RETRIES && !acknowledged;
                     attempt++) {

                    sendPacket(socket, serverAddress,
                            packetNumber, data, bytesRead);

                    System.out.println(
                            "Sent packet: " + packetNumber
                                    + " (attempt " + attempt + ")");

                    try {
                        int ackNumber = receiveAck(socket);

                        if (ackNumber == packetNumber + 1) {
                            acknowledged = true;
                            System.out.println(
                                    "Received ACK: " + ackNumber);
                        }

                    } catch (SocketTimeoutException e) {
                        System.out.println(
                                "ACK timeout. Retransmitting...");
                    }
                }

                if (!acknowledged) {
                    System.out.println(
                            "Transfer failed: maximum retries reached.");
                    return;
                }

                packetNumber++;
            }

            System.out.println("\nFile transfer completed!");
        }
    }

    private static void sendPacket(
            DatagramSocket socket,
            InetAddress address,
            int packetNumber,
            byte[] data,
            int length) throws IOException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeInt(packetNumber);
        dos.writeInt(length);
        dos.write(data, 0, length);

        byte[] packetData = baos.toByteArray();

        DatagramPacket packet = new DatagramPacket(
                packetData, packetData.length,
                address, SERVER_PORT);

        socket.send(packet);
    }

    private static int receiveAck(
            DatagramSocket socket) throws IOException {

        byte[] ackBuffer = new byte[4];

        DatagramPacket ackPacket = new DatagramPacket(
                ackBuffer, ackBuffer.length);

        socket.receive(ackPacket);

        if (ackPacket.getLength() != 4) {
            throw new IOException("Invalid ACK received.");
        }

        DataInputStream dis = new DataInputStream(
                new ByteArrayInputStream(
                        ackPacket.getData(),
                        ackPacket.getOffset(),
                        ackPacket.getLength()));

        return dis.readInt();
    }

    private static void waitForAck(
            DatagramSocket socket,
            int expectedAck) throws IOException {

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {

            try {
                int ack = receiveAck(socket);

                if (ack == expectedAck) {
                    System.out.println("Final ACK received: " + ack);
                    return;
                }

            } catch (SocketTimeoutException e) {
                System.out.println(
                        "Waiting for final ACK: attempt " + attempt);
            }
        }

        throw new SocketTimeoutException(
                "Final ACK not received. Transfer may be incomplete.");
    }
}

