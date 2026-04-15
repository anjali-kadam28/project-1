package com.reservation.ui;

import com.reservation.service.ReservationRecord;
import com.reservation.service.ReservationService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class CancellationPanel extends JPanel {
    private final ReservationService reservationService;
    private final Runnable onDataChanged;

    private final JTextField pnrField = new JTextField(18);
    private final JLabel passengerValue = createValueLabel();
    private final JLabel trainValue = createValueLabel();
    private final JLabel routeValue = createValueLabel();
    private final JLabel dateValue = createValueLabel();
    private final JLabel classValue = createValueLabel();
    private final JLabel statusValue = createValueLabel();
    private final JLabel fareValue = createValueLabel();
    private final JLabel refundValue = createValueLabel();
    private final JButton cancelButton = UiTheme.createPrimaryButton("OK - Confirm Cancellation");

    private ReservationRecord loadedReservation;

    public CancellationPanel(ReservationService reservationService, Runnable onDataChanged) {
        this.reservationService = reservationService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setBackground(UiTheme.BACKGROUND);

        JPanel searchCard = UiTheme.createCardPanel();
        searchCard.setLayout(new BorderLayout(8, 8));
        JLabel title = new JLabel("Cancellation Form");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        searchCard.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        controls.add(new JLabel("PNR Number"));
        UiTheme.styleInput(pnrField);
        controls.add(pnrField);

        JButton searchButton = UiTheme.createPrimaryButton("Search");
        searchButton.addActionListener(e -> searchByPnr());
        controls.add(searchButton);

        JButton clearButton = UiTheme.createSecondaryButton("Clear");
        clearButton.addActionListener(e -> clearDetails());
        controls.add(clearButton);

        searchCard.add(controls, BorderLayout.CENTER);
        add(searchCard, BorderLayout.NORTH);

        JPanel detailsCard = UiTheme.createCardPanel();
        detailsCard.setLayout(new GridLayout(8, 2, 10, 10));
        detailsCard.add(new JLabel("Passenger"));
        detailsCard.add(passengerValue);
        detailsCard.add(new JLabel("Train"));
        detailsCard.add(trainValue);
        detailsCard.add(new JLabel("Route"));
        detailsCard.add(routeValue);
        detailsCard.add(new JLabel("Journey Date"));
        detailsCard.add(dateValue);
        detailsCard.add(new JLabel("Class"));
        detailsCard.add(classValue);
        detailsCard.add(new JLabel("Current Status"));
        detailsCard.add(statusValue);
        detailsCard.add(new JLabel("Estimated Fare"));
        detailsCard.add(fareValue);
        detailsCard.add(new JLabel("Estimated Refund"));
        detailsCard.add(refundValue);
        add(detailsCard, BorderLayout.CENTER);

        cancelButton.setEnabled(false);
        cancelButton.addActionListener(e -> cancelLoadedReservation());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(cancelButton);
        add(footer, BorderLayout.SOUTH);
    }

    private void searchByPnr() {
        String pnr = pnrField.getText().trim();
        if (pnr.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please enter a PNR number.");
            return;
        }

        try {
            loadedReservation = reservationService.findByPnr(pnr);
            if (loadedReservation == null) {
                JOptionPane.showMessageDialog(this, "No reservation found for PNR: " + pnr);
                clearDetailValues();
                cancelButton.setEnabled(false);
                return;
            }

            populateDetails(loadedReservation);
            cancelButton.setEnabled(!"CANCELLED".equalsIgnoreCase(loadedReservation.status()));
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Failed to fetch reservation. " + ex.getMessage());
        }
    }

    private void populateDetails(ReservationRecord record) {
        passengerValue.setText(record.passengerName() + " (" + record.gender() + ", " + record.age() + ")");
        trainValue.setText(record.trainNo() + " - " + record.trainName());
        routeValue.setText(record.source() + " -> " + record.destination());
        dateValue.setText(record.journeyDate());
        classValue.setText(record.classType());
        statusValue.setText(record.status());

        int fare = (int) reservationService.estimateFare(record.classType(), record.source(), record.destination());
        int refund = (int) reservationService.estimateRefund(record);
        fareValue.setText("INR " + fare);
        refundValue.setText("INR " + refund);
    }

    private void cancelLoadedReservation() {
        if (loadedReservation == null) {
            JOptionPane.showMessageDialog(this, "Search reservation first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel ticket for PNR " + loadedReservation.pnr() + "?",
                "Confirm Cancellation",
                JOptionPane.OK_CANCEL_OPTION
        );
        if (confirm != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            boolean cancelled = reservationService.cancelReservation(loadedReservation.pnr());
            if (!cancelled) {
                JOptionPane.showMessageDialog(this, "Reservation is already cancelled or not found.");
                return;
            }

            loadedReservation = reservationService.findByPnr(loadedReservation.pnr());
            populateDetails(loadedReservation);
            cancelButton.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Ticket cancelled successfully.");
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Failed to cancel reservation. " + ex.getMessage());
        }
    }

    private void clearDetails() {
        pnrField.setText("");
        loadedReservation = null;
        clearDetailValues();
        cancelButton.setEnabled(false);
    }

    private void clearDetailValues() {
        passengerValue.setText("-");
        trainValue.setText("-");
        routeValue.setText("-");
        dateValue.setText("-");
        classValue.setText("-");
        statusValue.setText("-");
        fareValue.setText("-");
        refundValue.setText("-");
    }

    private JLabel createValueLabel() {
        JLabel label = new JLabel("-");
        label.setForeground(UiTheme.TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }
}
