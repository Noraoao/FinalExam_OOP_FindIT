package com.findit.client.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Owned by Member A (Client).
 * Centralizes colors, fonts, and component styling for a consistent student-friendly UI.
 */
public final class UiTheme {

    public static final Color BG_APP = new Color(241, 245, 249);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(30, 58, 138);

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_TEXT = Color.WHITE;
    public static final Color SECONDARY_BG = new Color(226, 232, 240);
    public static final Color SECONDARY_TEXT = new Color(30, 41, 59);

    public static final Color LOST_BG = new Color(254, 226, 226);
    public static final Color LOST_FG = new Color(185, 28, 28);
    public static final Color LOST_BTN = new Color(220, 38, 38);

    public static final Color FOUND_BG = new Color(209, 250, 229);
    public static final Color FOUND_FG = new Color(4, 120, 87);
    public static final Color FOUND_BTN = new Color(5, 150, 105);

    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(71, 85, 105);
    public static final Color BORDER_LIGHT = new Color(203, 213, 225);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD, 11);

    private UiTheme() {
    }

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }
    }

    public static JButton primaryButton(String text) {
        return createButton(text, PRIMARY, PRIMARY_TEXT);
    }

    public static JButton secondaryButton(String text) {
        return createButton(text, SECONDARY_BG, SECONDARY_TEXT);
    }

    public static JButton lostButton(String text) {
        return createButton(text, LOST_BTN, Color.WHITE);
    }

    public static JButton foundButton(String text) {
        return createButton(text, FOUND_BTN, Color.WHITE);
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return btn;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        styleInput(field);
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleInput(field);
        return field;
    }

    public static void styleInput(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setBorder(inputBorder());
    }

    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10));
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(20, 24, 20, 24));
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_DARK);
        return label;
    }
}
