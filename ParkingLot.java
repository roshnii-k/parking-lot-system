import java.util.*;
import java.time.LocalDateTime;

public class ParkingLot {
    private List<ParkingSpot> spots;
    private Map<String, Integer> vehicleToSpotMap;
    private int totalSpots;
    private int occupiedSpots;
    private int carSpots;
    private int motorcycleSpots;
    private int truckSpots;

    private static final double CAR_RATE = 50.0;        // ₹50 per hour
    private static final double MOTORCYCLE_RATE = 25.0; // ₹25 per hour
    private static final double TRUCK_RATE = 100.0;     // ₹100 per hour

    public ParkingLot(int carSpots, int motorcycleSpots, int truckSpots) {
        this.spots = new ArrayList<>();
        this.vehicleToSpotMap = new HashMap<>();
        this.carSpots = carSpots;
        this.motorcycleSpots = motorcycleSpots;
        this.truckSpots = truckSpots;
        this.totalSpots = carSpots + motorcycleSpots + truckSpots;
        this.occupiedSpots = 0;

        int spotNumber = 1;
        for (int i = 0; i < carSpots; i++) {
            spots.add(new ParkingSpot(spotNumber++, Vehicle.VehicleType.CAR));
        }
        for (int i = 0; i < motorcycleSpots; i++) {
            spots.add(new ParkingSpot(spotNumber++, Vehicle.VehicleType.MOTORCYCLE));
        }
        for (int i = 0; i < truckSpots; i++) {
            spots.add(new ParkingSpot(spotNumber++, Vehicle.VehicleType.TRUCK));
        }
    }

    public boolean parkVehicle(Vehicle vehicle) {
        if (vehicleToSpotMap.containsKey(vehicle.getLicensePlate())) {
            return false;
        }

        if (vehicle.getType() == Vehicle.VehicleType.MOTORCYCLE) {
            // Motorcycles have priority: first try motorcycle spots, then car spots, then truck spots
            return parkMotorcycle(vehicle);
        } else {
            // Cars and trucks can only park in their designated spots
            for (ParkingSpot spot : spots) {
                if (spot.parkVehicle(vehicle)) {
                    vehicleToSpotMap.put(vehicle.getLicensePlate(), spot.getSpotNumber());
                    occupiedSpots++;
                    return true;
                }
            }
        }
        return false;
    }

    private boolean parkMotorcycle(Vehicle motorcycle) {
        // Priority 1: Try motorcycle spots first
        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied() && spot.getSpotType() == Vehicle.VehicleType.MOTORCYCLE) {
                if (spot.parkVehicle(motorcycle)) {
                    vehicleToSpotMap.put(motorcycle.getLicensePlate(), spot.getSpotNumber());
                    occupiedSpots++;
                    return true;
                }
            }
        }

        // Priority 2: If no motorcycle spots available, try car spots
        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied() && spot.getSpotType() == Vehicle.VehicleType.CAR) {
                if (spot.parkVehicle(motorcycle)) {
                    vehicleToSpotMap.put(motorcycle.getLicensePlate(), spot.getSpotNumber());
                    occupiedSpots++;
                    return true;
                }
            }
        }

        // Priority 3: If no car spots available, try truck spots
        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied() && spot.getSpotType() == Vehicle.VehicleType.TRUCK) {
                if (spot.parkVehicle(motorcycle)) {
                    vehicleToSpotMap.put(motorcycle.getLicensePlate(), spot.getSpotNumber());
                    occupiedSpots++;
                    return true;
                }
            }
        }

        return false; // No spots available
    }

    public Vehicle removeVehicle(String licensePlate) {
        Integer spotNumber = vehicleToSpotMap.get(licensePlate.toUpperCase());
        if (spotNumber == null) {
            return null;
        }
        ParkingSpot spot = spots.get(spotNumber - 1);
        Vehicle vehicle = spot.removeVehicle();
        if (vehicle != null) {
            vehicleToSpotMap.remove(licensePlate.toUpperCase());
            occupiedSpots--;
        }
        return vehicle;
    }
    
    public ParkingSpot findVehicleSpot(String licensePlate) {
        Integer spotNumber = vehicleToSpotMap.get(licensePlate.toUpperCase());
        if (spotNumber == null) {
            return null;
        }
        return spots.get(spotNumber - 1);
    }

    public double calculateFee(Vehicle vehicle) {
        long minutes = vehicle.getParkingDurationInMinutes();
        double hours = Math.ceil(minutes / 60.0);

        switch (vehicle.getType()) {
            case CAR: return hours * CAR_RATE;
            case MOTORCYCLE: return hours * MOTORCYCLE_RATE;
            case TRUCK: return hours * TRUCK_RATE;
            default: return 0.0;
        }
    }

    public List<ParkingSpot> getAvailableSpots(Vehicle.VehicleType type) {
        List<ParkingSpot> available = new ArrayList<>();
        
        if (type == Vehicle.VehicleType.MOTORCYCLE) {
            // For motorcycles, only count actual motorcycle spots available
            for (ParkingSpot spot : spots) {
                if (!spot.isOccupied() && spot.getSpotType() == Vehicle.VehicleType.MOTORCYCLE) {
                    available.add(spot);
                }
            }
        } else {
            // For cars and trucks, count their designated spots
            for (ParkingSpot spot : spots) {
                if (!spot.isOccupied() && spot.getSpotType() == type) {
                    available.add(spot);
                }
            }
        }
        return available;
    }

    public List<ParkingSpot> getAllSpots() {
        return new ArrayList<>(spots);
    }

    public int getTotalSpots() { return totalSpots; }
    public int getOccupiedSpots() { return occupiedSpots; }
    public int getAvailableSpots() { return totalSpots - occupiedSpots; }
    public boolean isFull() { return occupiedSpots >= totalSpots; }

    public String getStatus() {
        return String.format("Parking Lot Status: %d/%d spots occupied (%.1f%% full)", 
                           occupiedSpots, totalSpots, (occupiedSpots * 100.0 / totalSpots));
    }

    // New method to get detailed availability information
    public String getDetailedAvailability() {
        StringBuilder sb = new StringBuilder();
        
        int availableCarSpots = 0;
        int availableMotorcycleSpots = 0;
        int availableTruckSpots = 0;
        int motorcyclesInCarSpots = 0;
        int motorcyclesInTruckSpots = 0;
        
        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied()) {
                switch (spot.getSpotType()) {
                    case CAR: availableCarSpots++; break;
                    case MOTORCYCLE: availableMotorcycleSpots++; break;
                    case TRUCK: availableTruckSpots++; break;
                }
            } else {
                Vehicle vehicle = spot.getParkedVehicle();
                if (vehicle.getType() == Vehicle.VehicleType.MOTORCYCLE) {
                    if (spot.getSpotType() == Vehicle.VehicleType.CAR) {
                        motorcyclesInCarSpots++;
                    } else if (spot.getSpotType() == Vehicle.VehicleType.TRUCK) {
                        motorcyclesInTruckSpots++;
                    }
                }
            }
        }
        
        sb.append("DETAILED AVAILABILITY:\n");
        sb.append(String.format("Car Spots: %d available (Motorcycles using: %d)\n", 
            availableCarSpots, motorcyclesInCarSpots));
        sb.append(String.format("Motorcycle Spots: %d available\n", availableMotorcycleSpots));
        sb.append(String.format("Truck Spots: %d available (Motorcycles using: %d)\n", 
            availableTruckSpots, motorcyclesInTruckSpots));
        
        return sb.toString();
    }
}