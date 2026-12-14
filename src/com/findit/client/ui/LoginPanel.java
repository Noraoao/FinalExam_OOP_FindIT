package com.findit.client.ui;

import com.findit.client.service.FindItClientService;
import com.findit.common.model.User;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Owned by Member A (Client).
 * Login screen allowing students to sign in or navigate to account registration.
 */
public class LoginPanel extends JPanel {

    private final FindItClientService clientService;
    private final Consumer<User> onLoginSuccess;
    private final Runnable onNavigateRegister;

    private final JTextField emailField = UiTheme.textField(24);
    private final JPasswordField passwordField = UiTheme.passwordField(24);
    private final JButton loginButton = UiTheme.primaryButton("Login");
    private final JButton registerButton = UiTheme.secondaryButton("Register");
    private final JLabel statusLabel = new JLabel(" ");

    public LoginPanel(
            FindItClientService clientService,
            Consumer<User> onLoginSuccess,
            Runnable onNavigateRegister) {
        this.clientService = clientService;
        this.onLoginSuccess = onLoginSuccess;
        this.onNavigateRegister = onNavigateRegister;

        setLayout(new GridBagLayout());
        setBackground(UiTheme.BG_APP);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UiTheme.BG_CARD);
        card.setBorder(UiTheme.cardBorder());
        card.setPreferredSize(new Dimension(420, 390));

        JLabel title = new JLabel("FindIT");
        title.setFont(UiTheme.FONT_TITLE);
        title.setForeground(UiTheme.BG_HEADER);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Campus Lost & Found System — Sign in to continue");
        subtitle.setFont(UiTheme.FONT_SUBTITLE);
        subtitle.setForeground(UiTheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        statusLabel.setFont(UiTheme.FONT_SUBTITLE);
        statusLabel.setForeground(UiTheme.TEXT_MUTED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonRow.setBackground(UiTheme.BG_CARD);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        buttonRow.add(loginButton);
        buttonRow.add(registerButton);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(22));

        card.add(wrapField("Email", emailField));
        card.add(Box.createVerticalStrut(14));
        card.add(wrapField("Password", passwordField));
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(buttonRow);

        add(card);

        loginButton.addActionListener(e -> performLogin());
        passwordField.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> onNavigateRegister.run());
    }

    private JPanel wrapField(String labelText, JTextField field) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setBackground(UiTheme.BG_CARD);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        wrapper.add(UiTheme.fieldLabel(labelText), BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        return wrapper;
    }

    public void prefillEmail(String email) {
        emailField.setText(email);
        passwordField.setText("");
        passwordField.requestFocusInWindow();
    }

    public void resetForm() {
        passwordField.setText("");
        statusLabel.setText("Server: " + clientService.getEndpointLabel());
    }

    private void performLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both your email and password.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true, "Connecting to server...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return clientService.login(email, password);
            }

            @Override
            protected void done() {
                setBusy(false, " ");
                try {
                    User user = get();
                    passwordField.setText("");
                    onLoginSuccess.accept(user);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause != null) ? cause.getMessage() : "Unable to log in.";
                    JOptionPane.showMessageDialog(
                            LoginPanel.this,
                            msg,
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void setBusy(boolean busy, String status) {
        loginButton.setEnabled(!busy);
        registerButton.setEnabled(!busy);
        emailField.setEnabled(!busy);
        passwordField.setEnabled(!busy);
        statusLabel.setText(status);
    }
}
