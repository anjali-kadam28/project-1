package com.reservation.service;

public record ReservationListItem(
        String pnr,
        String passengerName,
        String trainNo,
        String trainName,
        String classType,
        String journeyDate,
        String source,
        String destination,
        String status,
        String createdBy,
        String createdAt
) {
}
