package digt3203.lamport.process;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

/**
 * Producer in the Producer-Consumer pattern.
 *
 * Opens a ServerSocket on this process's configured port and continuously accepts
 * incoming connections. For each connection it reads one serialized message line
 * and places the raw string into the shared incomingQueue for the MessageProcessor
 * (consumer) to handle. The socket is then closed.
 *
 * This thread never blocks on clock updates or disk I/O, keeping the socket
 * listener maximally responsive.
 */
public class Receiver extends Thread {

    private final String               processId;
    private final int                  port;
    private final BlockingQueue<String> incomingQueue;
    private volatile ServerSocket      serverSocket;

    public Receiver(String processId, int port, BlockingQueue<String> incomingQueue) {
        super("Receiver-" + processId);
        setDaemon(false);
        this.processId     = processId;
        this.port          = port;
        this.incomingQueue = incomingQueue;
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[" + processId + "] Receiver listening on port " + port);

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Socket client = serverSocket.accept();
                    try (BufferedReader reader =
                             new BufferedReader(new InputStreamReader(client.getInputStream()))) {
                        String line = reader.readLine();
                        if (line != null && !line.isBlank()) {
                            incomingQueue.put(line);
                        }
                    }
                } catch (IOException e) {
                    if (serverSocket.isClosed()) break;
                    System.err.println("[" + processId + "] Receiver accept error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[" + processId + "] Receiver failed to bind port " + port + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Closes the ServerSocket to unblock the accept() loop during shutdown. */
    public void shutdown() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("[" + processId + "] Error closing ServerSocket: " + e.getMessage());
        }
    }
}
