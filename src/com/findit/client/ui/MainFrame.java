package com.findit.client.ui;

import com.findit.client.service.FindItClientService;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Owned by Member A (Client).
 * Top-level desktop application window switching between Login, Register, and Dashboard views.
 */
public class MainFrame extends JFrame {

    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";
    private static final String CARD_DASHBOARD = "DASHBOARD";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootContainer = new JPanel(cardLayout);

    private final LoginPanel loginPanel;
    private final RegisterPanel registerPanel;
    private final DashboardPanel dashboardPanel;

    public MainFrame(FindItClientService clientService) {
        super("FindIT — Campus Lost & Found System");

        this.dashboardPanel = new DashboardPanel(
                clientService,
                this::showLogin);

        this.loginPanel = new LoginPanel(
                clientService,
                user -> {
                    dashboardPanel.onUserLoggedIn(user);
                    cardLayout.show(rootContainer, CARD_DASHBOARD);
                },
                this::showRegister);

        this.registerPanel = new RegisterPanel(
                clientService,
                registeredEmail -> {
                    loginPanel.prefillEmail(registeredEmail);
                    cardLayout.show(rootContainer, CARD_LOGIN);
                },
                this::showLogin);

        rootContainer.add(loginPanel, CARD_LOGIN);
        rootContainer.add(registerPanel, CARD_REGISTER);
        rootContainer.add(dashboardPanel, CARD_DASHBOARD);

        setContentPane(rootContainer);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1040, 680);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                clientService.close();
            }
        });

        showLogin();
    }

    private void showLogin() {
        loginPanel.resetForm();
        cardLayout.show(rootContainer, CARD_LOGIN);
    }

    private void showRegister() {
        registerPanel.clearForm();
        cardLayout.show(rootContainer, CARD_REGISTER);
    }
}
