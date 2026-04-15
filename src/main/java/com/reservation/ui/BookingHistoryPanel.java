package com.reservation.ui;

import com.reservation.service.ReservationListItem;
import com.reservation.service.ReservationService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

public class BookingHistoryPanel extends JPanel {
    private final ReservationService reservationService;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"ALL", "BOOKED", "CANCELLED"});
    private final JLabel countLabel = new JLabel("0 records");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                    "PNR", "Passenger", "Train No", "Train Name",
                    "Class", "Journey Date", "From", "To", "Status", "Created By"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public BookingHistoryPanel(ReservationService reservationService) {
        this.reservationService = reservationService;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setBackground(UiTheme.BACKGROUND);

        JPanel topCard = UiTheme.createCardPanel();
        topCard.setLayout(new BorderLayout(8, 8));

        JLabel title = new JLabel("Booking History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        topCard.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        controls.setOpaque(false);

        searchField.setToolTipText("Search by PNR, passenger, train number, or train name");
        UiTheme.styleInput(searchField);
        controls.add(new JLabel("Search"));
        controls.add(searchField);

        controls.add(new JLabel("Status"));
        controls.add(statusFilter);

        JButton filterButton = UiTheme.createPrimaryButton("Apply");
        filterButton.addActionListener(e -> refreshData());
        controls.add(filterButton);

        JButton clearButton = UiTheme.createSecondaryButton("Clear");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedItem("ALL");
            refreshData();
        });
        controls.add(clearButton);

        topCard.add(controls, BorderLayout.CENTER);
        add(topCard, BorderLayout.NORTH);

        JPanel tableCard = UiTheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(8, 8));
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setOpaque(false);
        countLabel.setForeground(UiTheme.TEXT_SECONDARY);
        bottomBar.add(countLabel);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        String searchTerm = searchField.getText().trim();
        String status = String.valueOf(statusFilter.getSelectedItem());

        List<ReservationListItem> rows = reservationService.listReservations(searchTerm, status, 500);
        tableModel.setRowCount(0);
        for (ReservationListItem row : rows) {
            tableModel.addRow(new Object[]{
                    row.pnr(),
                    row.passengerName(),
                    row.trainNo(),
                    row.trainName(),
                    row.classType(),
                    row.journeyDate(),
                    row.source(),
                    row.destination(),
                    row.status(),
                    row.createdBy()
            });
        }
        countLabel.setText(rows.size() + " records");
    }
}
