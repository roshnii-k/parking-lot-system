package com.example.parking.model;

import java.time.Instant;
import java.util.Objects;

public final class Ticket {
    private final int ticketId;
    private final String licensePlate;
    private final VehicleType vehicleType;
    private final int spotNumber;
    private final Instant startTime;

    public Ticket(int ticketId, String licensePlate, VehicleType vehicleType, int spotNumber, Instant startTime) {
        this.ticketId = ticketId;
        this.licensePlate = Objects.requireNonNull(licensePlate, "licensePlate");
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicleType");
        this.spotNumber = spotNumber;
        this.startTime = Objects.requireNonNull(startTime, "startTime");
    }

    public int getTicketId() {
        return ticketId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    public Instant getStartTime() {
        return startTime;
    }
}
