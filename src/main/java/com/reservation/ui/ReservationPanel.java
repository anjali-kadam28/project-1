package com.reservation.ui;

import com.reservation.service.ReservationService;
import com.reservation.service.TrainInfo;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class ReservationPanel extends JPanel {
    private final ReservationService reservationService;
    private final String loggedInUser;
    private final Runnable onDataChanged;

    private final JTextField passengerNameField = new JTextField(20);
    private final JSpinner ageSpinner = new JSpinner();
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JComboBox<TrainInfo> trainBox = new JComboBox<>();
    private final JTextField trainNameField = new JTextField(20);
    private final JComboBox<String> classTypeBox = new JComboBox<>(new String[]{
            "Sleeper", "AC 3 Tier", "AC 2 Tier", "AC First Class"
    });
    private final JSpinner journeyDateSpinner = new JSpinner();
    private final JComboBox<String> sourceBox = new JComboBox<>();
    private final JComboBox<String> destinationBox = new JComboBox<>();
    private final JLabel fareValueLabel = new JLabel("INR 0", SwingConstants.LEFT);

    public ReservationPanel(ReservationService reservationService, String loggedInUser, Runnable onDataChanged) {
        this.reservationService = reservationService;
        this.loggedInUser = loggedInUser;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setBackground(UiTheme.BACKGROUND);

        JPanel container = UiTheme.createCardPanel();
        container.setLayout(new BorderLayout(10, 10));
        add(container, BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("New Reservation");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel subtitle = new JLabel("Enter passenger and travel details to confirm booking");
        subtitle.setForeground(UiTheme.TEXT_SECONDARY);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        container.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        container.add(form, BorderLayout.CENTER);

        configureInputs();
        attachListeners();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, "Passenger Name", passengerNameField);
        addField(form, gbc, 1, "Age", ageSpinner);
        addField(form, gbc, 2, "Gender", genderBox);
        addField(form, gbc, 3, "Train Number", trainBox);
        addField(form, gbc, 4, "Train Name", trainNameField);
        addField(form, gbc, 5, "Class Type", classTypeBox);
        addField(form, gbc, 6, "Date of Journey", journeyDateSpinner);
        addField(form, gbc, 7, "From (Place)", sourceBox);
        addField(form, gbc, 8, "To (Destination)", destinationBox);

        fareValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        fareValueLabel.setForeground(UiTheme.PRIMARY_DARK);
        addField(form, gbc, 9, "Estimated Fare", fareValueLabel);

        JPanel buttonRow = new JPanel();
        buttonRow.setOpaque(false);
        JButton reserveButton = UiTheme.createPrimaryButton("Insert Reservation");
        reserveButton.addActionListener(e -> reserveTicket());
        JButton resetButton = UiTheme.createSecondaryButton("Reset");
        resetButton.addActionListener(e -> clearForm());
        buttonRow.add(reserveButton);
        buttonRow.add(resetButton);

        gbc.gridx = 1;
        gbc.gridy = 10;
        gbc.weightx = 0;
        form.add(buttonRow, gbc);
    }

    private void configureInputs() {
        UiTheme.styleInput(passengerNameField);
        UiTheme.styleInput(trainNameField);

        ageSpinner.setModel(new javax.swing.SpinnerNumberModel(25, 1, 120, 1));
        ageSpinner.setEditor(new JSpinner.NumberEditor(ageSpinner, "0"));
        UiTheme.styleInput(ageSpinner);

        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), new Date(), null, java.util.Calendar.DAY_OF_MONTH);
        journeyDateSpinner.setModel(dateModel);
        journeyDateSpinner.setEditor(new JSpinner.DateEditor(journeyDateSpinner, "yyyy-MM-dd"));
        UiTheme.styleInput(journeyDateSpinner);

        trainNameField.setEditable(false);

        List<TrainInfo> trains = reservationService.getAllTrains();
        trainBox.setModel(new DefaultComboBoxModel<>(trains.toArray(new TrainInfo[0])));
        trainBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TrainInfo train) {
                    setText(train.trainNo() + " - " + train.trainName());
                } else {
                    setText("");
                }
                return this;
            }
        });

        List<String> stations = reservationService.getStations();
        sourceBox.setModel(new DefaultComboBoxModel<>(stations.toArray(new String[0])));
        destinationBox.setModel(new DefaultComboBoxModel<>(stations.toArray(new String[0])));
        if (stations.size() > 1) {
            destinationBox.setSelectedIndex(1);
        }

        updateTrainName();
        updateFarePreview();
    }

    private void attachListeners() {
        trainBox.addActionListener(e -> updateTrainName());
        classTypeBox.addActionListener(e -> updateFarePreview());
        sourceBox.addActionListener(e -> updateFarePreview());
        destinationBox.addActionListener(e -> updateFarePreview());
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(input, gbc);
    }

    private void updateTrainName() {
        TrainInfo train = (TrainInfo) trainBox.getSelectedItem();
        trainNameField.setText(train == null ? "" : train.trainName());
    }

    private void updateFarePreview() {
        String classType = String.valueOf(classTypeBox.getSelectedItem());
        String source = String.valueOf(sourceBox.getSelectedItem());
        String destination = String.valueOf(destinationBox.getSelectedItem());

        double fare = reservationService.estimateFare(classType, source, destination);
        fareValueLabel.setText("INR " + (int) fare);
    }

    private void reserveTicket() {
        String passengerName = passengerNameField.getText().trim();
        int age = (int) ageSpinner.getValue();
        String gender = String.valueOf(genderBox.getSelectedItem());
        TrainInfo train = (TrainInfo) trainBox.getSelectedItem();
        String classType = String.valueOf(classTypeBox.getSelectedItem());
        String source = String.valueOf(sourceBox.getSelectedItem());
        String destination = String.valueOf(destinationBox.getSelectedItem());
        LocalDate journeyDate = toLocalDate((Date) journeyDateSpinner.getValue());

        if (passengerName.isBlank()) {
            JOptionPane.showMessageDialog(this, "Passenger name is required.");
            return;
        }
        if (train == null) {
            JOptionPane.showMessageDialog(this, "Please select a train.");
            return;
        }
        if (source.equalsIgnoreCase(destination)) {
            JOptionPane.showMessageDialog(this, "From and destination cannot be same.");
            return;
        }
        if (journeyDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Journey date cannot be in the past.");
            return;
        }

        try {
            String pnr = reservationService.createReservation(
                    passengerName,
                    age,
                    gender,
                    classType,
                    journeyDate,
                    source,
                    destination,
                    train.trainNo(),
                    loggedInUser
            );

            JTextArea ticketArea = new JTextArea();
            ticketArea.setEditable(false);
            ticketArea.setFont(new Font("Consolas", Font.PLAIN, 13));
            ticketArea.setText(
                    "Booking Confirmed\n"
                            + "----------------------------\n"
                            + "PNR: " + pnr + "\n"
                            + "Passenger: " + passengerName + "\n"
                            + "Train: " + train.trainNo() + " - " + train.trainName() + "\n"
                            + "Class: " + classType + "\n"
                            + "Journey Date: " + journeyDate + "\n"
                            + "Route: " + source + " -> " + destination + "\n"
                            + "Estimated Fare: INR " + (int) reservationService.estimateFare(classType, source, destination) + "\n"
            );

            JOptionPane.showMessageDialog(this, ticketArea, "Reservation Successful", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Failed to reserve ticket. " + ex.getMessage());
        }
    }

    private LocalDate toLocalDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void clearForm() {
        passengerNameField.setText("");
        ageSpinner.setValue(25);
        genderBox.setSelectedIndex(0);
        trainBox.setSelectedIndex(0);
        classTypeBox.setSelectedIndex(0);
        journeyDateSpinner.setValue(new Date());
        sourceBox.setSelectedIndex(0);
        destinationBox.setSelectedIndex(Math.min(1, destinationBox.getItemCount() - 1));
        updateTrainName();
        updateFarePreview();
    }
}
