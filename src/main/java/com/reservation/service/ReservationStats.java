package com.reservation.service;

public record ReservationStats(
        int totalReservations,
        int activeReservations,
        int cancelledReservations,
        int todayBookings
) {
}
