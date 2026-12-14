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
 * Registration screen for creating a new student account via the TCP server.
 */
public class RegisterPanel extends JPanel {

    private final FindItClientService clientService;
    private final Consumer<String> onRegisterSuccess;
    private final Runnable onBackToLogin;

    private final JTextField nameField = UiTheme.textField(24);
    private final JTextField emailField = UiTheme.textField(24);
    private final JPasswordField passwordField = UiTheme.passwordField(24);
    private final JPasswordField confirmPasswordField = UiTheme.passwordField(24);
    private final JButton registerButton = UiTheme.primaryButton("Register");
    private final JButton backButton = UiTheme.secondaryButton("Back to Login");
    private final JLabel statusLabel = new JLabel(" ");

    public RegisterPanel(
            FindItClientService clientService,
            Consumer<String> onRegisterSuccess,
            Runnable onBackToLogin) {
        this.clientService = clientService;
        this.onRegisterSuccess = onRegisterSuccess;
        this.onBackToLogin = onBackToLogin;

        setLayout(new GridBagLayout());
        setBackground(UiTheme.BG_APP);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UiTheme.BG_CARD);
        card.setBorder(UiTheme.cardBorder());
        card.setPreferredSize(new Dimension(440, 520));

        JLabel title = new JLabel("Create FindIT Account");
        title.setFont(UiTheme.FONT_HEADER);
        title.setForeground(UiTheme.BG_HEADER);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Register with your campus email to report or find items");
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
        buttonRow.add(registerButton);
        buttonRow.add(backButton);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(18));
        card.add(wrapField("Full Name", nameField));
        card.add(Box.createVerticalStrut(12));
        card.add(wrapField("Email", emailField));
        card.add(Box.createVerticalStrut(12));
        card.add(wrapField("Password (min. 6 characters)", passwordField));
        card.add(Box.createVerticalStrut(12));
        card.add(wrapField("Confirm Password", confirmPasswordField));
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(buttonRow);

        add(card);

        registerButton.addActionListener(e -> performRegister());
        confirmPasswordField.addActionListener(e -> performRegister());
        backButton.addActionListener(e -> {
            clearForm();
            onBackToLogin.run();
        });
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

    public void clearForm() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        statusLabel.setText(" ");
    }

    private void performRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password and Confirm Password do not match.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true, "Creating account...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return clientService.register(name, email, password);
            }

            @Override
            protected void done() {
                setBusy(false, " ");
                try {
                    User created = get();
                    JOptionPane.showMessageDialog(
                            RegisterPanel.this,
                            "Registration successful for " + created.getName() + "! Please log in.",
                            "Account Created",
                            JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    onRegisterSuccess.accept(created.getEmail());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause != null) ? cause.getMessage() : "Registration failed.";
                    JOptionPane.showMessageDialog(
                            RegisterPanel.this,
                            msg,
                            "Registration Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void setBusy(boolean busy, String status) {
        registerButton.setEnabled(!busy);
        backButton.setEnabled(!busy);
        nameField.setEnabled(!busy);
        emailField.setEnabled(!busy);
        passwordField.setEnabled(!busy);
        confirmPasswordField.setEnabled(!busy);
        statusLabel.setText(status);
    }
}
