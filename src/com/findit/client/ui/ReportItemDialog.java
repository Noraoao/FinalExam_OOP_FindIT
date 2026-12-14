package com.findit.client.ui;

import com.findit.client.service.FindItClientService;
import com.findit.common.protocol.Protocol;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.concurrent.ExecutionException;

/**
 * Owned by Member A (Client).
 * Reusable modal form for reporting either a LOST or FOUND item.
 */
public class ReportItemDialog extends JDialog {

    private static final String[] CATEGORIES = {
            "Electronics",
            "ID / Cards",
            "Keys",
            "Bags / Wallets",
            "Books / Stationery",
            "Clothing",
            "Accessories",
            "Other"
    };

    private final FindItClientService clientService;
    private final String status;
    private final Runnable onSubmitSuccess;
    private final Runnable onConnectionLost;

    private final JTextField itemNameField = UiTheme.textField(28);
    private final JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
    private final JTextField locationField = UiTheme.textField(28);
    private final JTextField dateField = UiTheme.textField(28);
    private final JTextArea descriptionArea = new JTextArea(4, 28);
    private final JButton submitButton;
    private final JButton cancelButton = UiTheme.secondaryButton("Cancel");

    public ReportItemDialog(
            JFrame owner,
            FindItClientService clientService,
            String status,
            Runnable onSubmitSuccess,
            Runnable onConnectionLost) {
        super(owner,
                Protocol.STATUS_LOST.equals(status) ? "Report Lost Item" : "Report Found Item",
                true);
        this.clientService = clientService;
        this.status = status;
        this.onSubmitSuccess = onSubmitSuccess;
        this.onConnectionLost = onConnectionLost;

        this.submitButton = Protocol.STATUS_LOST.equals(status)
                ? UiTheme.lostButton("Submit Lost Report")
                : UiTheme.foundButton("Submit Found Report");

        initUi();
    }

    private void initUi() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG_CARD);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UiTheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 14, 24));

        JLabel header = new JLabel(Protocol.STATUS_LOST.equals(status)
                ? "Report a Lost Item"
                : "Report a Found Item");
        header.setFont(UiTheme.FONT_HEADER);
        header.setForeground(Protocol.STATUS_LOST.equals(status) ? UiTheme.LOST_FG : UiTheme.FOUND_FG);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        categoryBox.setEditable(true);
        categoryBox.setFont(UiTheme.FONT_BODY);
        categoryBox.setBackground(java.awt.Color.WHITE);

        dateField.setText(LocalDate.now().toString());

        descriptionArea.setFont(UiTheme.FONT_BODY);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT, 1));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setPreferredSize(new Dimension(380, 96));

        form.add(header);
        form.add(Box.createVerticalStrut(14));
        form.add(wrapComponent("Item Name", itemNameField));
        form.add(Box.createVerticalStrut(10));
        form.add(wrapComponent("Category", categoryBox));
        form.add(Box.createVerticalStrut(10));
        form.add(wrapComponent("Location", locationField));
        form.add(Box.createVerticalStrut(10));
        form.add(wrapComponent("Date (YYYY-MM-DD)", dateField));
        form.add(Box.createVerticalStrut(10));

        JLabel descLabel = UiTheme.fieldLabel("Description");
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(descLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(descScroll);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.BG_APP);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER_LIGHT));
        footer.add(cancelButton);
        footer.add(submitButton);

        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> submitReport());
        cancelButton.addActionListener(e -> dispose());

        pack();
        setMinimumSize(new Dimension(460, 500));
        setLocationRelativeTo(getOwner());
    }

    private JPanel wrapComponent(String labelText, Component input) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(UiTheme.BG_CARD);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        panel.add(UiTheme.fieldLabel(labelText), BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    private void submitReport() {
        String itemName = itemNameField.getText().trim();
        Object selectedCat = categoryBox.getSelectedItem();
        String category = (selectedCat == null) ? "" : selectedCat.toString().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (itemName.isEmpty() || category.isEmpty() || location.isEmpty()
                || date.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all report fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        setBusy(true);

        SwingWorker<Integer, Void> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return clientService.reportItem(status, itemName, description, category, location, date);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    int itemId = get();
                    JOptionPane.showMessageDialog(
                            ReportItemDialog.this,
                            "Report #" + itemId + " (" + status + ") submitted successfully!",
                            "Report Submitted",
                            JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    onSubmitSuccess.run();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause != null) ? cause.getMessage() : "Failed to submit report.";
                    JOptionPane.showMessageDialog(
                            ReportItemDialog.this,
                            msg,
                            "Submit Error",
                            JOptionPane.ERROR_MESSAGE);
                    if (cause != null && !(cause instanceof FindItClientService.ServerResponseException)) {
                        dispose();
                        onConnectionLost.run();
                    }
                }
            }
        };
        worker.execute();
    }

    private void setBusy(boolean busy) {
        submitButton.setEnabled(!busy);
        cancelButton.setEnabled(!busy);
        itemNameField.setEnabled(!busy);
        categoryBox.setEnabled(!busy);
        locationField.setEnabled(!busy);
        dateField.setEnabled(!busy);
        descriptionArea.setEnabled(!busy);
    }
}
