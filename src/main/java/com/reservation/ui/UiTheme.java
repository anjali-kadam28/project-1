package com.reservation.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Font;

public final class UiTheme {
    public static final Color BACKGROUND = new Color(239, 244, 249);
    public static final Color CARD_BACKGROUND = new Color(255, 255, 255);
    public static final Color PRIMARY = new Color(11, 95, 189);
    public static final Color PRIMARY_DARK = new Color(6, 68, 138);
    public static final Color BORDER = new Color(213, 224, 236);
    public static final Color TEXT_PRIMARY = new Color(18, 31, 45);
    public static final Color TEXT_SECONDARY = new Color(89, 106, 124);
    public static final Color SUCCESS = new Color(34, 139, 84);
    public static final Color DANGER = new Color(196, 50, 65);

    private UiTheme() {
    }

    public static void applyGlobalTheme() {
        Font baseFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font boldFont = new Font("Segoe UI", Font.BOLD, 14);

        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Button.background", new Color(248, 251, 255));
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Button.font", boldFont);
        UIManager.put("TextField.font", baseFont);
        UIManager.put("ComboBox.font", baseFont);
        UIManager.put("Table.font", baseFont);
        UIManager.put("TableHeader.font", boldFont);
        UIManager.put("TabbedPane.font", boldFont);
        UIManager.put("OptionPane.messageFont", baseFont);
        UIManager.put("OptionPane.buttonFont", boldFont);
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(createCardBorder(12));
        return panel;
    }

    public static Border createCardBorder(int padding) {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(padding, padding, padding, padding)
        );
    }

    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        stylePrimaryButton(button);
        return button;
    }

    public static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        styleSecondaryButton(button);
        return button;
    }

    public static void stylePrimaryButton(JButton button) {
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_DARK, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        button.setFocusPainted(false);
    }

    public static void styleSecondaryButton(JButton button) {
        button.setBackground(new Color(248, 251, 255));
        button.setForeground(TEXT_PRIMARY);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        button.setFocusPainted(false);
    }

    public static void styleInput(JComponent component) {
        component.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
    }
}
