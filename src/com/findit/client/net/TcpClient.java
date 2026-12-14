package com.findit.client.net;

import com.findit.common.protocol.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Owned by Member A (Client).
 * Manages the client's TCP socket connection and UTF-8 newline-delimited messaging.
 */
public class TcpClient implements AutoCloseable {

    private static final int CONNECT_TIMEOUT_MS = 5000;

    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;

    public TcpClient(String host, int port) throws IOException {
        this.host = host;
        this.port = port;
        connect();
    }

    private void connect() throws IOException {
        Socket newSocket = new Socket();
        try {
            newSocket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            this.socket = newSocket;
            this.reader = new BufferedReader(
                    new InputStreamReader(newSocket.getInputStream(), Protocol.CHARSET));
            this.writer = new PrintWriter(
                    new OutputStreamWriter(newSocket.getOutputStream(), Protocol.CHARSET), true);
        } catch (IOException e) {
            closeQuietly(newSocket);
            close();
            throw e;
        }
    }

    /**
     * Thread-safe request/response exchange over the TCP connection.
     */
    public synchronized String sendRequest(String message) throws IOException {
        if (!isConnected()) {
            throw new IOException("Not connected to the server.");
        }

        writer.println(message);
        if (writer.checkError()) {
            close();
            throw new IOException("Failed to send message to the server.");
        }

        String response;
        try {
            response = reader.readLine();
        } catch (IOException e) {
            close();
            throw new IOException("Lost connection to the server: " + e.getMessage(), e);
        }

        if (response == null) {
            close();
            throw new IOException("Server closed the connection unexpectedly.");
        }
        return response;
    }

    public synchronized boolean isConnected() {
        return socket != null && !socket.isClosed() && socket.isConnected();
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    @Override
    public synchronized void close() {
        closeQuietly(reader);
        closeQuietly(writer);
        closeQuietly(socket);
        reader = null;
        writer = null;
        socket = null;
    }

    private void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ignored) {
                // Ignore cleanup errors during shutdown
            }
        }
    }
}
