package com.reservation.service;

import com.reservation.db.DatabaseManager;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReservationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final List<String> STATIONS = List.of(
            "New Delhi",
            "Mumbai Central",
            "Ahmedabad",
            "Jaipur",
            "Lucknow",
            "Bhopal",
            "Nagpur",
            "Kolkata",
            "Chennai",
            "Bengaluru",
            "Hyderabad"
    );
    private static final Map<String, Integer> STATION_ZONE = new LinkedHashMap<>();
    private static final Map<String, Integer> CLASS_BASE_FARE = new LinkedHashMap<>();
    private static final Map<String, Double> CLASS_MULTIPLIER = new LinkedHashMap<>();

    static {
        STATION_ZONE.put("New Delhi", 1);
        STATION_ZONE.put("Jaipur", 2);
        STATION_ZONE.put("Lucknow", 2);
        STATION_ZONE.put("Bhopal", 3);
        STATION_ZONE.put("Ahmedabad", 3);
        STATION_ZONE.put("Nagpur", 4);
        STATION_ZONE.put("Mumbai Central", 4);
        STATION_ZONE.put("Hyderabad", 5);
        STATION_ZONE.put("Bengaluru", 6);
        STATION_ZONE.put("Chennai", 6);
        STATION_ZONE.put("Kolkata", 6);

        CLASS_BASE_FARE.put("Sleeper", 280);
        CLASS_BASE_FARE.put("AC 3 Tier", 640);
        CLASS_BASE_FARE.put("AC 2 Tier", 980);
        CLASS_BASE_FARE.put("AC First Class", 1650);

        CLASS_MULTIPLIER.put("Sleeper", 1.0);
        CLASS_MULTIPLIER.put("AC 3 Tier", 1.15);
        CLASS_MULTIPLIER.put("AC 2 Tier", 1.25);
        CLASS_MULTIPLIER.put("AC First Class", 1.40);
    }

    public String getTrainName(String trainNo) {
        String sql = "SELECT train_name FROM trains WHERE train_no = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trainNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("train_name");
                }
                return "";
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch train name", e);
        }
    }

    public String createReservation(
            String passengerName,
            int age,
            String gender,
            String classType,
            LocalDate journeyDate,
            String source,
            String destination,
            String trainNo,
            String createdBy
    ) {
        String trainName = getTrainName(trainNo);
        if (trainName.isBlank()) {
            throw new IllegalArgumentException("Invalid train number.");
        }
        if (source.equalsIgnoreCase(destination)) {
            throw new IllegalArgumentException("Source and destination cannot be same.");
        }
        if (journeyDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Journey date cannot be in the past.");
        }

        String pnr = generateUniquePnr();
        String sql = """
                INSERT INTO reservations(
                    pnr, passenger_name, age, gender, class_type, journey_date,
                    source, destination, train_no, train_name, created_by, status, created_at
                )
                VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'BOOKED', ?)
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            ps.setString(2, passengerName);
            ps.setInt(3, age);
            ps.setString(4, gender);
            ps.setString(5, classType);
            ps.setString(6, journeyDate.toString());
            ps.setString(7, source);
            ps.setString(8, destination);
            ps.setString(9, trainNo);
            ps.setString(10, trainName);
            ps.setString(11, createdBy);
            ps.setString(12, LocalDateTime.now().toString());
            ps.executeUpdate();
            return pnr;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create reservation", e);
        }
    }

    public ReservationRecord findByPnr(String pnr) {
        String sql = """
                SELECT pnr, passenger_name, age, gender, class_type, journey_date, source, destination,
                       train_no, train_name, status
                FROM reservations
                WHERE pnr = ?
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new ReservationRecord(
                        rs.getString("pnr"),
                        rs.getString("passenger_name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("class_type"),
                        rs.getString("journey_date"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("train_no"),
                        rs.getString("train_name"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find reservation", e);
        }
    }

    public List<TrainInfo> getAllTrains() {
        String sql = "SELECT train_no, train_name FROM trains ORDER BY train_no";
        List<TrainInfo> trains = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trains.add(new TrainInfo(rs.getString("train_no"), rs.getString("train_name")));
            }
            return trains;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch trains", e);
        }
    }

    public List<String> getStations() {
        return STATIONS;
    }

    public ReservationStats getStats() {
        String sql = """
                SELECT
                    COUNT(*) AS total,
                    SUM(CASE WHEN status = 'BOOKED' THEN 1 ELSE 0 END) AS booked,
                    SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled,
                    SUM(CASE WHEN substr(created_at, 1, 10) = ? THEN 1 ELSE 0 END) AS today_count
                FROM reservations
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new ReservationStats(0, 0, 0, 0);
                }
                return new ReservationStats(
                        rs.getInt("total"),
                        rs.getInt("booked"),
                        rs.getInt("cancelled"),
                        rs.getInt("today_count")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch dashboard stats", e);
        }
    }

    public List<ReservationListItem> listReservations(String searchTerm, String statusFilter, int limit) {
        StringBuilder sql = new StringBuilder("""
                SELECT pnr, passenger_name, train_no, train_name, class_type, journey_date,
                       source, destination, status, created_by, created_at
                FROM reservations
                WHERE 1=1
                """);

        List<String> params = new ArrayList<>();
        if (searchTerm != null && !searchTerm.isBlank()) {
            sql.append("""
                     AND (
                         lower(pnr) LIKE ?
                         OR lower(passenger_name) LIKE ?
                         OR lower(train_no) LIKE ?
                         OR lower(train_name) LIKE ?
                     )
                    """);
            String term = "%" + searchTerm.trim().toLowerCase() + "%";
            params.add(term);
            params.add(term);
            params.add(term);
            params.add(term);
        }

        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND status = ?");
            params.add(statusFilter.toUpperCase());
        }

        sql.append(" ORDER BY created_at DESC LIMIT ?");

        List<ReservationListItem> rows = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            for (String param : params) {
                ps.setString(index++, param);
            }
            ps.setInt(index, Math.max(1, limit));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ReservationListItem(
                            rs.getString("pnr"),
                            rs.getString("passenger_name"),
                            rs.getString("train_no"),
                            rs.getString("train_name"),
                            rs.getString("class_type"),
                            rs.getString("journey_date"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getString("status"),
                            rs.getString("created_by"),
                            rs.getString("created_at")
                    ));
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch reservations list", e);
        }
    }

    public double estimateFare(String classType, String source, String destination) {
        if (classType == null || source == null || destination == null) {
            return 0;
        }
        Integer sourceZone = STATION_ZONE.get(source);
        Integer destinationZone = STATION_ZONE.get(destination);
        if (sourceZone == null || destinationZone == null || source.equalsIgnoreCase(destination)) {
            return 0;
        }

        int zoneGap = Math.abs(sourceZone - destinationZone);
        int approximateDistance = 120 + (zoneGap * 220);
        int baseFare = CLASS_BASE_FARE.getOrDefault(classType, 300);
        double classMultiplier = CLASS_MULTIPLIER.getOrDefault(classType, 1.0);

        double fare = (baseFare + (approximateDistance * 1.35)) * classMultiplier;
        return Math.round(fare);
    }

    public double estimateRefund(ReservationRecord reservation) {
        if (reservation == null || "CANCELLED".equalsIgnoreCase(reservation.status())) {
            return 0;
        }

        double fare = estimateFare(
                reservation.classType(),
                reservation.source(),
                reservation.destination()
        );
        long daysBeforeJourney = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(reservation.journeyDate()));

        double cancellationChargeRate;
        if (daysBeforeJourney >= 30) {
            cancellationChargeRate = 0.10;
        } else if (daysBeforeJourney >= 7) {
            cancellationChargeRate = 0.25;
        } else if (daysBeforeJourney >= 1) {
            cancellationChargeRate = 0.40;
        } else {
            cancellationChargeRate = 0.60;
        }

        double refund = fare * (1 - cancellationChargeRate);
        return Math.max(0, Math.round(refund));
    }

    public boolean cancelReservation(String pnr) {
        String sql = """
                UPDATE reservations
                SET status = 'CANCELLED', cancelled_at = ?
                WHERE pnr = ? AND status <> 'CANCELLED'
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setString(2, pnr);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to cancel reservation", e);
        }
    }

    private String generateUniquePnr() {
        for (int attempt = 0; attempt < 8; attempt++) {
            String timestamp = DateTimeFormatter.ofPattern("yyMMddHHmm").format(LocalDateTime.now());
            int randomSuffix = 1000 + RANDOM.nextInt(9000);
            String pnr = timestamp + randomSuffix;
            if (!pnrExists(pnr)) {
                return pnr;
            }
        }
        throw new RuntimeException("Unable to generate unique PNR. Please retry.");
    }

    private boolean pnrExists(String pnr) {
        String sql = "SELECT 1 FROM reservations WHERE pnr = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pnr);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check PNR uniqueness", e);
        }
    }
}
