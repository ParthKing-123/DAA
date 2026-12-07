package UDP;

import java.io.*;
import java.net.*;

public class UDPFileServer {

    private static final int PORT = 4445;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) throws Exception {

        try (DatagramSocket socket = new DatagramSocket(PORT)) {

            System.out.println("==================================");
            System.out.println("       UDP FILE SERVER");
            System.out.println("==================================");
            System.out.println("Waiting for file...\n");

            byte[] buffer = new byte[BUFFER_SIZE + 100];
            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            InetAddress clientAddress = packet.getAddress();
            int clientPort = packet.getPort();

            String filename = new String(
                    packet.getData(), 0, packet.getLength());

            if (!filename.startsWith("FILE:")) {
                System.out.println("Invalid file request.");
                return;
            }

            filename = filename.substring(5);

            // Avoid writing to an arbitrary path supplied by the client.
            filename = new File(filename).getName();

            File outputFile = new File("received_" + filename);

            System.out.println("Receiving file: " + filename);

            int expectedPacket = 0;
            int receivedBytes = 0;

            try (FileOutputStream fos =
                         new FileOutputStream(outputFile)) {

                while (true) {

                    buffer = new byte[BUFFER_SIZE + 8];
                    packet = new DatagramPacket(
                            buffer, buffer.length);

                    socket.receive(packet);

                    // Only accept packets from the active client.
                    if (!packet.getAddress().equals(clientAddress)
                            || packet.getPort() != clientPort) {
                        continue;
                    }

                    DataInputStream dis = new DataInputStream(
                            new ByteArrayInputStream(
                                    packet.getData(),
                                    packet.getOffset(),
                                    packet.getLength()));

                    int packetNumber = dis.readInt();
                    int dataLength = dis.readInt();

                    if (dataLength < 0
                            || dataLength > BUFFER_SIZE
                            || packet.getLength() != 8 + dataLength) {
                        continue;
                    }

                    if (packetNumber == expectedPacket) {

                        if (dataLength == 0) {
                            sendAck(socket, clientAddress,
                                    clientPort, expectedPacket);
                            break;
                        }

                        fos.write(packet.getData(),
                                packet.getOffset() + 8,
                                dataLength);

                        receivedBytes += dataLength;
                        System.out.println(
                                "Received packet: " + packetNumber);

                        expectedPacket++;

                    } else if (packetNumber < expectedPacket) {

                        System.out.println(
                                "Duplicate packet: " + packetNumber);

                    } else {

                        System.out.println(
                                "Out-of-order packet discarded: "
                                        + packetNumber);
                    }

                    // ACK the next expected packet number.
                    sendAck(socket, clientAddress,
                            clientPort, expectedPacket);
                }
            }

            System.out.println("\nFile received successfully!");
            System.out.println("Saved as: "
                    + outputFile.getAbsolutePath());
            System.out.println("Total bytes received: "
                    + receivedBytes);
        }
    }

    private static void sendAck(
            DatagramSocket socket,
            InetAddress address,
            int port,
            int nextExpected) throws IOException {

        byte[] ackData = new byte[4];

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(baos);
        output.writeInt(nextExpected);
        ackData = baos.toByteArray();

        DatagramPacket ack = new DatagramPacket(
                ackData, ackData.length, address, port);

        socket.send(ack);
        System.out.println("ACK sent: " + nextExpected);
    }
}
