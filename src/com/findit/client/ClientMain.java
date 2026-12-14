package com.findit.client;

import com.findit.client.service.FindItClientService;
import com.findit.client.ui.MainFrame;
import com.findit.client.ui.UiTheme;
import com.findit.common.protocol.Protocol;

import javax.swing.SwingUtilities;
import java.io.IOException;

/**
 * Owned by Member A (Client).
 * Launches the FindIT Java Swing desktop client (or runs a quick --hello check if requested).
 */
public class ClientMain {

    public static void main(String[] args) {
        String host = Protocol.DEFAULT_HOST;
        int port = Protocol.DEFAULT_PORT;
        boolean helloOnly = false;

        for (String arg : args) {
            if ("--hello".equalsIgnoreCase(arg)) {
                helloOnly = true;
            } else if (arg.matches("\\d+")) {
                port = Integer.parseInt(arg);
            } else {
                host = arg;
            }
        }

        if (helloOnly) {
            runHelloCheck(host, port);
            return;
        }

        final String targetHost = host;
        final int targetPort = port;
        SwingUtilities.invokeLater(() -> {
            UiTheme.applyLookAndFeel();
            FindItClientService clientService = new FindItClientService(targetHost, targetPort);
            MainFrame frame = new MainFrame(clientService);
            frame.setVisible(true);
        });
    }

    private static void runHelloCheck(String host, int port) {
        System.out.println("[Client] Connecting to " + host + ":" + port + "...");
        try (FindItClientService service = new FindItClientService(host, port)) {
            System.out.println("[Client] Sending: " + Protocol.CMD_HELLO);
            String response = service.pingHello();
            System.out.println("[Client] Received: " + response);
        } catch (IOException e) {
            System.err.println("[Client] Could not communicate with server: " + e.getMessage());
        }
        System.out.println("[Client] Connection closed.");
    }
}
