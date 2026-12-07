package UDP;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class UDPVideoClient {

    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 4445;
    private static final int BUFFER_SIZE = 1024;
    private static final int TIMEOUT = 2000;
    private static final int MAX_RETRIES = 5;

    public static void main(String[] args) throws Exception {

                String filePath;
                try (Scanner sc = new Scanner(System.in)) {
                        System.out.print("Enter video file path: ");
                        filePath = sc.nextLine().trim();
                }

        File file = new File(filePath);

        if (!file.isFile()) {
            System.out.println("Video file not found!");
            return;
        }

        DatagramSocket socket = new DatagramSocket();
        socket.setSoTimeout(TIMEOUT);

        InetAddress serverAddress =
                InetAddress.getByName(SERVER_IP);

        FileInputStream fis = new FileInputStream(file);

        // Send video filename
        byte[] nameData =
                ("VIDEO:" + file.getName()).getBytes();

        DatagramPacket namePacket =
                new DatagramPacket(
                        nameData,
                        nameData.length,
                        serverAddress,
                        SERVER_PORT);

        socket.send(namePacket);

        System.out.println("Sending video: " + file.getName());

        byte[] data = new byte[BUFFER_SIZE];
        int packetNumber = 0;

        while (true) {

            int bytesRead = fis.read(data);

            // End of video
            if (bytesRead == -1) {

                sendPacket(
                        socket,
                        serverAddress,
                        packetNumber,
                        new byte[0],
                        0
                );

                waitForAck(socket, packetNumber + 1);

                break;
            }

            boolean acknowledged = false;

            for (int attempt = 1;
                 attempt <= MAX_RETRIES && !acknowledged;
                 attempt++) {

                sendPacket(
                        socket,
                        serverAddress,
                        packetNumber,
                        data,
                        bytesRead
                );

                System.out.println(
                        "Sent packet: " + packetNumber +
                        " Attempt: " + attempt
                );

                try {

                    int ackNumber = receiveAck(socket);

                    if (ackNumber == packetNumber + 1) {

                        acknowledged = true;

                        System.out.println(
                                "ACK received: " + ackNumber
                        );
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println(
                            "ACK timeout. Retransmitting..."
                    );
                }
            }

            if (!acknowledged) {

                System.out.println(
                        "Transfer failed!"
                );

                fis.close();
                socket.close();
                return;
            }

            packetNumber++;
        }

        fis.close();

        System.out.println(
                "\nVideo transfer completed successfully!"
        );

        socket.close();
    }

    static void sendPacket(
            DatagramSocket socket,
            InetAddress address,
            int packetNumber,
            byte[] data,
            int length) throws IOException {

        ByteArrayOutputStream baos =
                new ByteArrayOutputStream();

        DataOutputStream dos =
                new DataOutputStream(baos);

        dos.writeInt(packetNumber);
        dos.writeInt(length);

        dos.write(data, 0, length);

        byte[] packetData =
                baos.toByteArray();

        DatagramPacket packet =
                new DatagramPacket(
                        packetData,
                        packetData.length,
                        address,
                        SERVER_PORT
                );

        socket.send(packet);
    }

    static int receiveAck(
            DatagramSocket socket) throws IOException {

        byte[] ackBuffer = new byte[4];

        DatagramPacket ackPacket =
                new DatagramPacket(
                        ackBuffer,
                        ackBuffer.length
                );

        socket.receive(ackPacket);

        DataInputStream dis =
                new DataInputStream(
                        new ByteArrayInputStream(
                                ackPacket.getData(),
                                ackPacket.getOffset(),
                                ackPacket.getLength()
                        )
                );

        return dis.readInt();
    }

    static void waitForAck(
            DatagramSocket socket,
            int expectedAck) throws IOException {

        for (int attempt = 1;
             attempt <= MAX_RETRIES;
             attempt++) {

            try {

                int ack = receiveAck(socket);

                if (ack == expectedAck) {

                    System.out.println(
                            "Final ACK received: " + ack
                    );

                    return;
                }

            } catch (SocketTimeoutException e) {

                System.out.println(
                        "Waiting for final ACK..."
                );
            }
        }

        throw new SocketTimeoutException(
                "Final ACK not received."
        );
    }
}