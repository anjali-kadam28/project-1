# Online Reservation System (Java + Swing + SQLite)

This project implements an online reservation system with:

- `Login Form`: only valid users can access the system.
- `Reservation Form`: captures passenger and journey details, auto-fills train details, estimates fare, and inserts reservation.
- `Cancellation Form`: takes PNR, displays reservation details, estimates refund, and cancels ticket on confirmation.
- `Dashboard`: shows totals, active/cancelled counts, today bookings, and recent reservations.
- `Booking History`: search and filter reservations by status.

## Tech Stack

- Java 17
- Maven
- Swing (desktop UI)
- SQLite (central database in `reservation_system.db`)

## Default Login

- Login ID: `admin`
- Password: `admin123`

## Run

```bash
mvn clean compile
mvn exec:java
```

## Database

On first run, the app creates:

- `users` table
- `trains` table (with sample trains)
- `reservations` table

The database file is created at project root:

- `reservation_system.db`
