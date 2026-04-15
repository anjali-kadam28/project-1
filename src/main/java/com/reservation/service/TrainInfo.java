package com.reservation.service;

public record TrainInfo(String trainNo, String trainName) {
    @Override
    public String toString() {
        return trainNo;
    }
}
