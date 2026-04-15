package com.reservation.ui;

import com.reservation.service.ReservationListItem;
import com.reservation.service.ReservationService;
import com.reservation.service.ReservationStats;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final ReservationService reservationService;
    private final JLabel totalValueLabel = createValueLabel();
    private final JLabel activeValueLabel = createValueLabel();
    private final JLabel cancelledValueLabel = createValueLabel();
    private final JLabel todayValueLabel = createValueLabel();
    private final DefaultTableModel recentTableModel = new DefaultTableModel(
            new String[]{"PNR", "Passenger", "Train", "Journey Date", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public DashboardPanel(ReservationService reservationService) {
        this.reservationService = reservationService;
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setBackground(UiTheme.BACKGROUND);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 12, 12));
        statsGrid.setBackground(UiTheme.BACKGROUND);
        statsGrid.add(createStatCard("Total Reservations", totalValueLabel, UiTheme.PRIMARY));
        statsGrid.add(createStatCard("Active Bookings", activeValueLabel, UiTheme.SUCCESS));
        statsGrid.add(createStatCard("Cancelled", cancelledValueLabel, UiTheme.DANGER));
        statsGrid.add(createStatCard("Bookings Today", todayValueLabel, new Color(196, 126, 12)));

        add(statsGrid, BorderLayout.NORTH);

        JPanel tableCard = UiTheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(8, 8));
        JLabel title = new JLabel("Recent Reservations");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(UiTheme.TEXT_PRIMARY);
        tableCard.add(title, BorderLayout.NORTH);

        JTable recentTable = new JTable(recentTableModel);
        recentTable.setRowHeight(24);
        recentTable.getTableHeader().setReorderingAllowed(false);
        tableCard.add(new JScrollPane(recentTable), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        ReservationStats stats = reservationService.getStats();
        totalValueLabel.setText(String.valueOf(stats.totalReservations()));
        activeValueLabel.setText(String.valueOf(stats.activeReservations()));
        cancelledValueLabel.setText(String.valueOf(stats.cancelledReservations()));
        todayValueLabel.setText(String.valueOf(stats.todayBookings()));

        recentTableModel.setRowCount(0);
        List<ReservationListItem> items = reservationService.listReservations("", "ALL", 8);
        for (ReservationListItem item : items) {
            recentTableModel.addRow(new Object[]{
                    item.pnr(),
                    item.passengerName(),
                    item.trainNo() + " - " + item.trainName(),
                    item.journeyDate(),
                    item.status()
            });
        }
    }

    private JPanel createStatCard(String titleText, JLabel valueLabel, Color accent) {
        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(8, 8));

        JLabel titleLabel = new JLabel(titleText);
        titleLabel.setForeground(UiTheme.TEXT_SECONDARY);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
        valueLabel.setForeground(UiTheme.TEXT_PRIMARY);

        JPanel accentStrip = new JPanel();
        accentStrip.setBackground(accent);
        accentStrip.setOpaque(true);
        accentStrip.setPreferredSize(new java.awt.Dimension(8, 10));

        card.add(accentStrip, BorderLayout.WEST);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel createValueLabel() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 26));
        return label;
    }
}
