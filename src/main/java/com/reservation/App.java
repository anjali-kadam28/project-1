package com.reservation;

import com.reservation.db.DatabaseManager;
import com.reservation.ui.LoginFrame;
import com.reservation.ui.UiTheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        setLookAndFeel();
        UiTheme.applyGlobalTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Continue with default look and feel.
        }
    }
}
