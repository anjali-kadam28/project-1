package com.reservation.service;

public record ReservationRecord(
        String pnr,
        String passengerName,
        int age,
        String gender,
        String classType,
        String journeyDate,
        String source,
        String destination,
        String trainNo,
        String trainName,
        String status
) {
}
