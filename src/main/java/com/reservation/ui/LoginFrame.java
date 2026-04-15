package com.reservation.ui;

import com.reservation.service.AuthService;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {
    private final JTextField loginIdField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Online Reservation System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 320);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        add(card, BorderLayout.CENTER);

        JLabel title = new JLabel("Online Reservation System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBorder(new EmptyBorder(8, 8, 4, 8));
        card.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(new EmptyBorder(10, 25, 10, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Login ID"), gbc);

        gbc.gridx = 1;
        formPanel.add(loginIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Password"), gbc);

        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        JButton loginButton = UiTheme.createPrimaryButton("Login");
        loginButton.addActionListener(e -> login());
        formPanel.add(loginButton, gbc);

        UiTheme.styleInput(loginIdField);
        UiTheme.styleInput(passwordField);

        card.add(formPanel, BorderLayout.CENTER);

        JLabel hint = new JLabel("Default credentials: admin / admin123", SwingConstants.CENTER);
        hint.setForeground(UiTheme.TEXT_SECONDARY);
        hint.setBorder(new EmptyBorder(3, 10, 4, 10));
        card.add(hint, BorderLayout.SOUTH);

        KeyAdapter submitOnEnter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    login();
                }
            }
        };
        loginIdField.addKeyListener(submitOnEnter);
        passwordField.addKeyListener(submitOnEnter);
    }

    private void login() {
        String loginId = loginIdField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (loginId.isBlank() || password.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please enter login ID and password.");
            return;
        }

        boolean valid = authService.login(loginId, password);
        if (!valid) {
            JOptionPane.showMessageDialog(this, "Invalid login ID or password.");
            return;
        }

        new MainFrame(loginId).setVisible(true);
        dispose();
    }
}
