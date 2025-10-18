package com.example.parking.service;

import java.math.BigDecimal;
import java.time.Instant;

public final class UnparkReceipt {
    private final int ticketId;
    private final String licensePlate;
    private final int spotNumber;
    private final Instant startTime;
    private final Instant endTime;
    private final long totalMinutes;
    private final BigDecimal fee;

    public UnparkReceipt(int ticketId,
                         String licensePlate,
                         int spotNumber,
                         Instant startTime,
                         Instant endTime,
                         long totalMinutes,
                         BigDecimal fee) {
        this.ticketId = ticketId;
        this.licensePlate = licensePlate;
        this.spotNumber = spotNumber;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalMinutes = totalMinutes;
        this.fee = fee;
    }

    public int getTicketId() {
        return ticketId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public long getTotalMinutes() {
        return totalMinutes;
    }

    public BigDecimal getFee() {
        return fee;
    }
}
