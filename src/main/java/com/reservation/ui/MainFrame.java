package com.reservation.ui;

import com.reservation.service.ReservationService;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {
    public MainFrame(String loggedInUser) {
        setTitle("Online Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        JPanel header = UiTheme.createCardPanel();
        header.setLayout(new BorderLayout(10, 10));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("Indian Rail Reservation Console");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UiTheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        String dateText = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        JLabel userLabel = new JLabel("User: " + loggedInUser + "   |   Date: " + dateText, SwingConstants.RIGHT);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(UiTheme.TEXT_SECONDARY);
        header.add(userLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        ReservationService reservationService = new ReservationService();
        DashboardPanel dashboardPanel = new DashboardPanel(reservationService);
        BookingHistoryPanel bookingHistoryPanel = new BookingHistoryPanel(reservationService);

        Runnable refreshAll = () -> {
            dashboardPanel.refreshData();
            bookingHistoryPanel.refreshData();
        };

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Reservation Form", new ReservationPanel(reservationService, loggedInUser, refreshAll));
        tabs.addTab("Cancellation Form", new CancellationPanel(reservationService, refreshAll));
        tabs.addTab("Booking History", bookingHistoryPanel);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == dashboardPanel) {
                dashboardPanel.refreshData();
            } else if (tabs.getSelectedComponent() == bookingHistoryPanel) {
                bookingHistoryPanel.refreshData();
            }
        });

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(10, 10, 10, 10));
        content.setOpaque(false);
        content.add(tabs, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        refreshAll.run();
    }
}
