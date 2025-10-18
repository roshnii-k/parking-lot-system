package com.example.parking.service;

import com.example.parking.model.ParkingSpot;
import com.example.parking.model.Ticket;
import com.example.parking.model.Vehicle;
import com.example.parking.model.VehicleType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ParkingLotService {
    private final int capacity;
    private final Map<Integer, ParkingSpot> spotNumberToSpot;
    private final Map<Integer, Ticket> ticketIdToTicket;
    private final Map<String, Integer> licensePlateToTicketId;

    private int nextTicketId;

    public ParkingLotService(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
        this.spotNumberToSpot = new HashMap<>();
        this.ticketIdToTicket = new HashMap<>();
        this.licensePlateToTicketId = new HashMap<>();
        for (int i = 1; i <= capacity; i++) {
            spotNumberToSpot.put(i, new ParkingSpot(i));
        }
        this.nextTicketId = 1;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableSpotCount() {
        int occupied = 0;
        for (ParkingSpot spot : spotNumberToSpot.values()) {
            if (spot.isOccupied()) {
                occupied++;
            }
        }
        return capacity - occupied;
    }

    public synchronized Ticket parkVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "vehicle");
        String licensePlate = vehicle.getLicensePlate();
        if (licensePlateToTicketId.containsKey(licensePlate)) {
            throw new IllegalStateException("Vehicle is already parked: " + licensePlate);
        }
        int spotNumber = findFirstAvailableSpot();
        if (spotNumber == -1) {
            throw new IllegalStateException("Parking lot is full");
        }
        ParkingSpot spot = spotNumberToSpot.get(spotNumber);
        spot.occupy();
        int ticketId = nextTicketId++;
        Ticket ticket = new Ticket(ticketId, licensePlate, vehicle.getVehicleType(), spotNumber, Instant.now());
        ticketIdToTicket.put(ticketId, ticket);
        licensePlateToTicketId.put(licensePlate, ticketId);
        return ticket;
    }

    public synchronized UnparkReceipt unparkByTicketId(int ticketId) {
        Ticket ticket = ticketIdToTicket.get(ticketId);
        if (ticket == null) {
            throw new IllegalStateException("No active ticket with id: " + ticketId);
        }
        return unparkInternal(ticket);
    }

    public synchronized UnparkReceipt unparkByLicensePlate(String licensePlate) {
        if (licensePlate == null) {
            throw new IllegalArgumentException("licensePlate must not be null");
        }
        Integer ticketId = licensePlateToTicketId.get(licensePlate.trim().toUpperCase());
        if (ticketId == null) {
            throw new IllegalStateException("No active ticket for plate: " + licensePlate);
        }
        Ticket ticket = ticketIdToTicket.get(ticketId);
        return unparkInternal(ticket);
    }

    private UnparkReceipt unparkInternal(Ticket ticket) {
        int spotNumber = ticket.getSpotNumber();
        ParkingSpot spot = spotNumberToSpot.get(spotNumber);
        if (spot == null || !spot.isOccupied()) {
            throw new IllegalStateException("Spot state inconsistent for spot: " + spotNumber);
        }
        spot.free();
        ticketIdToTicket.remove(ticket.getTicketId());
        licensePlateToTicketId.remove(ticket.getLicensePlate());
        Instant endTime = Instant.now();
        long totalMinutes = Math.max(1L, Duration.between(ticket.getStartTime(), endTime).toMinutes());
        BigDecimal fee = computeFee(ticket.getVehicleType(), totalMinutes);
        return new UnparkReceipt(ticket.getTicketId(), ticket.getLicensePlate(), spotNumber, ticket.getStartTime(), endTime, totalMinutes, fee);
    }

    public List<Ticket> getActiveTicketsSorted() {
        List<Ticket> list = new ArrayList<>(ticketIdToTicket.values());
        list.sort(Comparator.comparingInt(Ticket::getTicketId));
        return Collections.unmodifiableList(list);
    }

    private int findFirstAvailableSpot() {
        for (int i = 1; i <= capacity; i++) {
            ParkingSpot spot = spotNumberToSpot.get(i);
            if (spot != null && !spot.isOccupied()) {
                return i;
            }
        }
        return -1;
    }

    private BigDecimal computeFee(VehicleType vehicleType, long totalMinutes) {
        BigDecimal ratePerHour = getRatePerHour(vehicleType);
        long billedHours = (totalMinutes + 59) / 60; // round up to next hour
        if (billedHours <= 0) {
            billedHours = 1;
        }
        BigDecimal fee = ratePerHour.multiply(BigDecimal.valueOf(billedHours));
        BigDecimal minimum = new BigDecimal("1.00");
        if (fee.compareTo(minimum) < 0) {
            fee = minimum;
        }
        return fee.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getRatePerHour(VehicleType type) {
        switch (type) {
            case CAR:
                return new BigDecimal("2.00");
            case MOTORBIKE:
                return new BigDecimal("1.00");
            case TRUCK:
                return new BigDecimal("3.50");
            default:
                return new BigDecimal("2.00");
        }
    }
}
