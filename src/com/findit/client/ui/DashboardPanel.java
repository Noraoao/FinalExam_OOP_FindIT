package com.findit.client.ui;

import com.findit.client.service.FindItClientService;
import com.findit.common.model.ItemReport;
import com.findit.common.model.User;
import com.findit.common.protocol.Protocol;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Owned by Member A (Client).
 * Main Dashboard containing welcome header, navigation menu, search bar, and Items Feed.
 */
public class DashboardPanel extends JPanel {

    private final FindItClientService clientService;
    private final Runnable onLogout;

    private final JLabel welcomeLabel = new JLabel("Welcome!");
    private final JButton navAllButton = UiTheme.secondaryButton("All Items");
    private final JButton navLostButton = UiTheme.secondaryButton("Lost Items");
    private final JButton navFoundButton = UiTheme.secondaryButton("Found Items");
    private final JButton reportLostButton = UiTheme.lostButton("+ Report Lost");
    private final JButton reportFoundButton = UiTheme.foundButton("+ Report Found");
    private final JButton logoutButton = UiTheme.secondaryButton("Logout");

    private final JTextField searchField = UiTheme.textField(24);
    private final JButton searchButton = UiTheme.primaryButton("Search");
    private final JButton refreshButton = UiTheme.secondaryButton("Refresh");

    private final FeedListPanel feedPanel = new FeedListPanel();
    private final JLabel statusBarLabel = new JLabel("Ready");

    private String activeFilter = Protocol.FILTER_ALL;
    private String activeKeyword = "";

    public DashboardPanel(FindItClientService clientService, Runnable onLogout) {
        this.clientService = clientService;
        this.onLogout = onLogout;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG_APP);

        add(buildTopArea(), BorderLayout.NORTH);
        add(buildFeedScrollPane(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        wireEvents();
        updateFilterButtonStyles();
    }

    private JPanel buildTopArea() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        // 1. Header Bar
        JPanel headerBar = new JPanel(new BorderLayout(16, 0));
        headerBar.setBackground(UiTheme.BG_HEADER);
        headerBar.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        JLabel appTitle = new JLabel("FindIT");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appTitle.setForeground(Color.WHITE);
        JLabel appSub = new JLabel("Campus Lost & Found");
        appSub.setFont(UiTheme.FONT_SUBTITLE);
        appSub.setForeground(new Color(191, 219, 254));
        brandBox.add(appTitle);
        brandBox.add(appSub);

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userBox.setOpaque(false);
        welcomeLabel.setFont(UiTheme.FONT_BODY);
        welcomeLabel.setForeground(Color.WHITE);
        userBox.add(welcomeLabel);
        userBox.add(logoutButton);

        headerBar.add(brandBox, BorderLayout.WEST);
        headerBar.add(userBox, BorderLayout.EAST);

        // 2. Navigation & Report Actions Bar
        JPanel navBar = new JPanel(new BorderLayout(12, 8));
        navBar.setBackground(UiTheme.BG_CARD);
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)));

        JPanel navLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navLeft.setOpaque(false);
        navLeft.add(navAllButton);
        navLeft.add(navLostButton);
        navLeft.add(navFoundButton);

        JPanel navRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navRight.setOpaque(false);
        navRight.add(reportLostButton);
        navRight.add(reportFoundButton);

        navBar.add(navLeft, BorderLayout.WEST);
        navBar.add(navRight, BorderLayout.EAST);

        // 3. Search Bar
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(UiTheme.BG_APP);
        searchBar.setBorder(BorderFactory.createEmptyBorder(14, 24, 10, 24));

        JLabel searchLabel = UiTheme.fieldLabel("Search Items:");
        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(refreshButton);

        searchBar.add(searchLabel, BorderLayout.WEST);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchButtons, BorderLayout.EAST);

        top.add(headerBar);
        top.add(navBar);
        top.add(searchBar);
        return top;
    }

    private JScrollPane buildFeedScrollPane() {
        feedPanel.setLayout(new BoxLayout(feedPanel, BoxLayout.Y_AXIS));
        feedPanel.setBackground(UiTheme.BG_APP);
        feedPanel.setBorder(BorderFactory.createEmptyBorder(4, 24, 18, 24));

        JScrollPane scrollPane = new JScrollPane(feedPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(UiTheme.BG_APP);
        return scrollPane;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiTheme.BG_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(6, 24, 6, 24)));
        statusBarLabel.setFont(UiTheme.FONT_SUBTITLE);
        statusBarLabel.setForeground(UiTheme.TEXT_MUTED);
        bar.add(statusBarLabel, BorderLayout.WEST);
        return bar;
    }

    private void wireEvents() {
        navAllButton.addActionListener(e -> switchFilter(Protocol.FILTER_ALL));
        navLostButton.addActionListener(e -> switchFilter(Protocol.STATUS_LOST));
        navFoundButton.addActionListener(e -> switchFilter(Protocol.STATUS_FOUND));

        reportLostButton.addActionListener(e -> openReportDialog(Protocol.STATUS_LOST));
        reportFoundButton.addActionListener(e -> openReportDialog(Protocol.STATUS_FOUND));

        searchButton.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            activeKeyword = "";
            loadItems();
        });

        logoutButton.addActionListener(e -> performLogout());
    }

    public void onUserLoggedIn(User user) {
        welcomeLabel.setText("Welcome, " + user.getName());
        activeFilter = Protocol.FILTER_ALL;
        activeKeyword = "";
        searchField.setText("");
        updateFilterButtonStyles();
        loadItems();
    }

    private void switchFilter(String filter) {
        this.activeFilter = filter;
        updateFilterButtonStyles();
        loadItems();
    }

    private void updateFilterButtonStyles() {
        styleNavButton(navAllButton, Protocol.FILTER_ALL.equals(activeFilter));
        styleNavButton(navLostButton, Protocol.STATUS_LOST.equals(activeFilter));
        styleNavButton(navFoundButton, Protocol.STATUS_FOUND.equals(activeFilter));
    }

    private void styleNavButton(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(UiTheme.PRIMARY);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(UiTheme.SECONDARY_BG);
            btn.setForeground(UiTheme.SECONDARY_TEXT);
        }
    }

    private void performSearch() {
        activeKeyword = searchField.getText().trim();
        loadItems();
    }

    private void openReportDialog(String status) {
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        ReportItemDialog dialog = new ReportItemDialog(
                owner,
                clientService,
                status,
                this::loadItems,
                this::handleServerDisconnected);
        dialog.setVisible(true);
    }

    public void loadItems() {
        setControlsEnabled(false);
        statusBarLabel.setText("Loading items from " + clientService.getEndpointLabel() + "...");

        final String filterSnapshot = activeFilter;
        final String keywordSnapshot = activeKeyword;

        SwingWorker<List<ItemReport>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<ItemReport> doInBackground() throws Exception {
                if (keywordSnapshot.isEmpty()) {
                    return clientService.getItems(filterSnapshot);
                }
                return clientService.searchItems(keywordSnapshot, filterSnapshot);
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    List<ItemReport> items = get();
                    renderItems(items, keywordSnapshot);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause != null) ? cause.getMessage() : "Failed to load items.";
                    statusBarLabel.setText("Error: " + msg);
                    JOptionPane.showMessageDialog(
                            DashboardPanel.this,
                            msg,
                            "Server Error",
                            JOptionPane.ERROR_MESSAGE);
                    if (cause != null && !(cause instanceof FindItClientService.ServerResponseException)) {
                        handleServerDisconnected();
                    }
                }
            }
        };
        worker.execute();
    }

    private void renderItems(List<ItemReport> items, String keyword) {
        feedPanel.removeAll();

        if (items.isEmpty()) {
            JPanel emptyCard = new JPanel(new BorderLayout());
            emptyCard.setBackground(UiTheme.BG_CARD);
            emptyCard.setBorder(UiTheme.cardBorder());
            emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

            String message = keyword.isEmpty()
                    ? "No items have been reported yet. Use '+ Report Lost' or '+ Report Found' to post the first one!"
                    : "No items matched your search \"" + keyword + "\". Try another keyword or click Refresh.";
            JLabel emptyLabel = new JLabel(message, SwingConstants.CENTER);
            emptyLabel.setFont(UiTheme.FONT_BODY);
            emptyLabel.setForeground(UiTheme.TEXT_MUTED);
            emptyCard.add(emptyLabel, BorderLayout.CENTER);
            feedPanel.add(emptyCard);
            statusBarLabel.setText("Connected to " + clientService.getEndpointLabel() + " — 0 items");
        } else {
            for (ItemReport item : items) {
                feedPanel.add(createItemCard(item));
                feedPanel.add(Box.createVerticalStrut(12));
            }
            statusBarLabel.setText("Connected to " + clientService.getEndpointLabel()
                    + " — Showing " + items.size() + " item(s)");
        }

        feedPanel.revalidate();
        feedPanel.repaint();
    }

    private JPanel createItemCard(ItemReport item) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UiTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        card.setAlignmentX(LEFT_ALIGNMENT);

        // Top row: Item Name + Status Badge
        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);

        JLabel titleLabel = new JLabel(item.getItemName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(UiTheme.TEXT_DARK);

        boolean isLost = Protocol.STATUS_LOST.equals(item.getStatus());
        JLabel statusBadge = new JLabel(item.getStatus());
        statusBadge.setFont(UiTheme.FONT_BADGE);
        statusBadge.setOpaque(true);
        statusBadge.setBackground(isLost ? UiTheme.LOST_BG : UiTheme.FOUND_BG);
        statusBadge.setForeground(isLost ? UiTheme.LOST_FG : UiTheme.FOUND_FG);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        topRow.add(titleLabel, BorderLayout.CENTER);
        topRow.add(statusBadge, BorderLayout.EAST);

        // Center: Wrapped description
        JTextArea descArea = new JTextArea(item.getDescription());
        descArea.setFont(UiTheme.FONT_BODY);
        descArea.setForeground(UiTheme.TEXT_DARK);
        descArea.setOpaque(false);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(null);

        // Bottom: Metadata row
        JLabel metaLabel = new JLabel(
                "Category: " + item.getCategory()
                        + "   •   Location: " + item.getLocation()
                        + "   •   Date: " + item.getDateLostOrFound()
                        + "   •   Reported by: " + item.getReporterName());
        metaLabel.setFont(UiTheme.FONT_SUBTITLE);
        metaLabel.setForeground(UiTheme.TEXT_MUTED);

        card.add(topRow, BorderLayout.NORTH);
        card.add(descArea, BorderLayout.CENTER);
        card.add(metaLabel, BorderLayout.SOUTH);

        Dimension pref = card.getPreferredSize();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(pref.height + 10, 110)));
        return card;
    }

    private void performLogout() {
        setControlsEnabled(false);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                clientService.logout();
                return null;
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                onLogout.run();
            }
        };
        worker.execute();
    }

    private void handleServerDisconnected() {
        clientService.close();
        onLogout.run();
    }

    private void setControlsEnabled(boolean enabled) {
        navAllButton.setEnabled(enabled);
        navLostButton.setEnabled(enabled);
        navFoundButton.setEnabled(enabled);
        reportLostButton.setEnabled(enabled);
        reportFoundButton.setEnabled(enabled);
        searchButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
        logoutButton.setEnabled(enabled);
    }

    /**
     * Tracks the JScrollPane viewport width so item cards wrap cleanly on window resize.
     */
    private static class FeedListPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
