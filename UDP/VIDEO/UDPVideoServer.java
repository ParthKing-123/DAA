package UDP;

import java.io.*;
import java.net.*;

public class UDPVideoServer {

    private static final int PORT = 4445;
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) throws Exception {

        DatagramSocket socket =
                new DatagramSocket(PORT);

        System.out.println("==============================");
        System.out.println("       UDP VIDEO SERVER");
        System.out.println("==============================");
        System.out.println("Waiting for video...\n");

        byte[] buffer =
                new byte[BUFFER_SIZE + 100];

        DatagramPacket packet =
                new DatagramPacket(
                        buffer,
                        buffer.length
                );

        // Receive filename
        socket.receive(packet);

        InetAddress clientAddress =
                packet.getAddress();

        int clientPort =
                packet.getPort();

        String filename =
                new String(
                        packet.getData(),
                        0,
                        packet.getLength()
                );

        if (!filename.startsWith("VIDEO:")) {

            System.out.println(
                    "Invalid video request."
            );

            socket.close();
            return;
        }

        filename =
                filename.substring(6);

        // Prevent arbitrary paths
        filename =
                new File(filename).getName();

        File outputFile =
                new File("received_" + filename);

        System.out.println(
                "Receiving video: " + filename
        );

        int expectedPacket = 0;
        long receivedBytes = 0;

        FileOutputStream fos =
                new FileOutputStream(outputFile);

        while (true) {

            buffer =
                    new byte[BUFFER_SIZE + 8];

            packet =
                    new DatagramPacket(
                            buffer,
                            buffer.length
                    );

            socket.receive(packet);

            // Accept packets only from current client
            if (!packet.getAddress()
                    .equals(clientAddress)
                    || packet.getPort()
                    != clientPort) {

                continue;
            }

            DataInputStream dis =
                    new DataInputStream(
                            new ByteArrayInputStream(
                                    packet.getData(),
                                    packet.getOffset(),
                                    packet.getLength()
                            )
                    );

            int packetNumber =
                    dis.readInt();

            int dataLength =
                    dis.readInt();

            if (dataLength < 0
                    || dataLength > BUFFER_SIZE
                    || packet.getLength()
                    != 8 + dataLength) {

                continue;
            }

            // Correct packet
            if (packetNumber == expectedPacket) {

                // End of video
                if (dataLength == 0) {

                    sendAck(
                            socket,
                            clientAddress,
                            clientPort,
                            expectedPacket
                    );

                    break;
                }

                fos.write(
                        packet.getData(),
                        packet.getOffset() + 8,
                        dataLength
                );

                receivedBytes += dataLength;

                System.out.println(
                        "Received packet: "
                        + packetNumber
                );

                expectedPacket++;

            }

            // Duplicate packet
            else if (packetNumber < expectedPacket) {

                System.out.println(
                        "Duplicate packet: "
                        + packetNumber
                );
            }

            // Out-of-order packet
            else {

                System.out.println(
                        "Out-of-order packet discarded: "
                        + packetNumber
                );
            }

            // ACK next expected packet
            sendAck(
                    socket,
                    clientAddress,
                    clientPort,
                    expectedPacket
            );
        }

        fos.close();

        System.out.println(
                "\nVideo received successfully!"
        );

        System.out.println(
                "Saved as: "
                + outputFile.getAbsolutePath()
        );

        System.out.println(
                "Total bytes received: "
                + receivedBytes
        );

        socket.close();
    }

    static void sendAck(
            DatagramSocket socket,
            InetAddress address,
            int port,
            int nextExpected)
            throws IOException {

        ByteArrayOutputStream baos =
                new ByteArrayOutputStream();

        DataOutputStream dos =
                new DataOutputStream(baos);

        dos.writeInt(nextExpected);

        byte[] ackData =
                baos.toByteArray();

        DatagramPacket ack =
                new DatagramPacket(
                        ackData,
                        ackData.length,
                        address,
                        port
                );

        socket.send(ack);

        System.out.println(
                "ACK sent: " + nextExpected
        );
    }
}