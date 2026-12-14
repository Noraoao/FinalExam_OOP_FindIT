package com.findit.client.service;

import com.findit.client.net.TcpClient;
import com.findit.common.model.ItemReport;
import com.findit.common.model.User;
import com.findit.common.protocol.Protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Owned by Member A (Client).
 * Translates UI actions into protocol requests over TcpClient and parses server responses.
 */
public class FindItClientService implements AutoCloseable {

    private final String host;
    private final int port;
    private TcpClient tcpClient;
    private User currentUser;

    public FindItClientService(String host, int port) {
        this.host = host;
        this.port = port;
    }

    private synchronized TcpClient getOrConnect() throws IOException {
        if (tcpClient == null || !tcpClient.isConnected()) {
            tcpClient = new TcpClient(host, port);
        }
        return tcpClient;
    }

    public String pingHello() throws IOException {
        return getOrConnect().sendRequest(Protocol.CMD_HELLO);
    }

    public User register(String name, String email, String password) throws IOException {
        String request = Protocol.buildMessage(Protocol.CMD_REGISTER, name, email, password);
        List<String> parts = sendAndExpectOk(request);
        if (parts.size() < 5) {
            throw new IOException("Invalid REGISTER response from server.");
        }
        return new User(
                Integer.parseInt(parts.get(1)),
                parts.get(2),
                parts.get(3),
                parts.get(4));
    }

    public User login(String email, String password) throws IOException {
        String request = Protocol.buildMessage(Protocol.CMD_LOGIN, email, password);
        List<String> parts = sendAndExpectOk(request);
        if (parts.size() < 5) {
            throw new IOException("Invalid LOGIN response from server.");
        }
        User user = new User(
                Integer.parseInt(parts.get(1)),
                parts.get(2),
                parts.get(3),
                parts.get(4));
        this.currentUser = user;
        return user;
    }

    public int reportItem(
            String status,
            String itemName,
            String description,
            String category,
            String location,
            String dateLostOrFound) throws IOException {
        String command = Protocol.STATUS_LOST.equals(status)
                ? Protocol.CMD_REPORT_LOST
                : Protocol.CMD_REPORT_FOUND;

        String request = Protocol.buildMessage(
                command, itemName, description, category, location, dateLostOrFound);
        List<String> parts = sendAndExpectOk(request);
        if (parts.size() < 2) {
            throw new IOException("Invalid report response from server.");
        }
        return Integer.parseInt(parts.get(1));
    }

    public List<ItemReport> getItems(String statusFilter) throws IOException {
        String filter = (statusFilter == null || statusFilter.isBlank())
                ? Protocol.FILTER_ALL
                : statusFilter;
        String request = Protocol.buildMessage(Protocol.CMD_GET_ITEMS, filter);
        return parseItemList(sendAndExpectOk(request));
    }

    public List<ItemReport> searchItems(String keyword, String statusFilter) throws IOException {
        String filter = (statusFilter == null || statusFilter.isBlank())
                ? Protocol.FILTER_ALL
                : statusFilter;
        String request = Protocol.buildMessage(Protocol.CMD_SEARCH_ITEMS, keyword, filter);
        return parseItemList(sendAndExpectOk(request));
    }

    public void logout() {
        currentUser = null;
        try {
            if (tcpClient != null && tcpClient.isConnected()) {
                tcpClient.sendRequest(Protocol.CMD_LOGOUT);
            }
        } catch (IOException ignored) {
            // If server already disconnected, clearing local session is enough
        }
    }

    private List<String> sendAndExpectOk(String request) throws IOException {
        String response = getOrConnect().sendRequest(request);
        List<String> parts = Protocol.parseMessage(response);
        if (parts.isEmpty()) {
            throw new IOException("Empty response from server.");
        }
        String status = parts.get(0);
        if (Protocol.RESP_ERROR.equals(status)) {
            String message = (parts.size() > 1) ? parts.get(1) : "Request failed.";
            throw new ServerResponseException(message);
        }
        if (!Protocol.RESP_OK.equals(status)) {
            throw new IOException("Unexpected response from server: " + response);
        }
        return parts;
    }

    private List<ItemReport> parseItemList(List<String> parts) throws IOException {
        if (parts.size() < 2) {
            throw new IOException("Malformed item list response.");
        }
        int count;
        try {
            count = Integer.parseInt(parts.get(1));
        } catch (NumberFormatException e) {
            throw new IOException("Invalid item count in server response.", e);
        }

        final int fieldsPerItem = 10;
        int expectedSize = 2 + count * fieldsPerItem;
        if (parts.size() < expectedSize) {
            throw new IOException("Incomplete item list received from server.");
        }

        List<ItemReport> items = new ArrayList<>(count);
        int idx = 2;
        for (int i = 0; i < count; i++) {
            items.add(new ItemReport(
                    Integer.parseInt(parts.get(idx++)),
                    Integer.parseInt(parts.get(idx++)),
                    parts.get(idx++),
                    parts.get(idx++),
                    parts.get(idx++),
                    parts.get(idx++),
                    parts.get(idx++),
                    parts.get(idx++),
                    parts.get(idx++),
                    parts.get(idx++)));
        }
        return items;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getEndpointLabel() {
        return host + ":" + port;
    }

    @Override
    public synchronized void close() {
        currentUser = null;
        if (tcpClient != null) {
            tcpClient.close();
            tcpClient = null;
        }
    }

    /**
     * Distinguishes server business/validation errors (ERROR|...) from network failures.
     */
    public static class ServerResponseException extends IOException {
        public ServerResponseException(String message) {
            super(message);
        }
    }
}
