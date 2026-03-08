import java.util.*;
import java.time.LocalDateTime;

/**
 * Manages the parking lot with spots and vehicles
 */
public class ParkingLot {
    private List<ParkingSpot> spots;
    private Map<String, Integer> vehicleToSpotMap; // license plate -> spot number
    private int totalSpots;
    private int occupiedSpots;
    
    // Pricing constants (per hour in Indian Rupees)
    private static final double CAR_RATE = 50.0;        // ₹50 per hour
    private static final double MOTORCYCLE_RATE = 25.0; // ₹25 per hour
    private static final double TRUCK_RATE = 100.0;     // ₹100 per hour
    
    public ParkingLot(int carSpots, int motorcycleSpots, int truckSpots) {
        this.spots = new ArrayList<>();
        this.vehicleToSpotMap = new HashMap<>();
        this.totalSpots = carSpots + motorcycleSpots + truckSpots;
        this.occupiedSpots = 0;
        
        // Create parking spots
        int spotNumber = 1;
        
        // Add car spots
        for (int i = 0; i < carSpots; i++) {
            spots.add(new ParkingSpot(spotNumber++, Vehicle.VehicleType.CAR));
        }
        
        // Add motorcycle spots
        for (int i = 0; i < motorcycleSpots; i++) {
            spots.add(new ParkingSpot(spotNumber++, Vehicle.VehicleType.MOTORCYCLE));
        }
        
        // Add truck spots
        for (int i = 0; i < truckSpots; i++) {
            spots.add(new ParkingSpot(spotNumber++, Vehicle.VehicleType.TRUCK));
        }
    }
    
    public boolean parkVehicle(Vehicle vehicle) {
        // Check if vehicle is already parked
        if (vehicleToSpotMap.containsKey(vehicle.getLicensePlate())) {
            return false;
        }
        // First pass: prefer spots whose spotType exactly matches vehicle type
        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied() && spot.getSpotType() == vehicle.getType()) {
                if (spot.parkVehicle(vehicle)) {
                    vehicleToSpotMap.put(vehicle.getLicensePlate(), spot.getSpotNumber());
                    occupiedSpots++;
                    return true;
                }
            }
        }

        // Second pass: fallback to any compatible spot (e.g., motorcycles can occupy car spots)
        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied()) {
                if (spot.parkVehicle(vehicle)) {
                    vehicleToSpotMap.put(vehicle.getLicensePlate(), spot.getSpotNumber());
                    occupiedSpots++;
                    return true;
                }
            }
        }
        
        return false; // No available spots
    }
    
    public Vehicle removeVehicle(String licensePlate) {
        Integer spotNumber = vehicleToSpotMap.get(licensePlate.toUpperCase());
        if (spotNumber == null) {
            return null; // Vehicle not found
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
        double hours = Math.ceil(minutes / 60.0); // Round up to next hour
        
        switch (vehicle.getType()) {
            case CAR: return hours * CAR_RATE;
            case MOTORCYCLE: return hours * MOTORCYCLE_RATE;
            case TRUCK: return hours * TRUCK_RATE;
            default: return 0.0;
        }
    }
    
    public List<ParkingSpot> getAvailableSpots(Vehicle.VehicleType type) {
        List<ParkingSpot> available = new ArrayList<>();
        for (ParkingSpot spot : spots) {
            // Only count spots dedicated to the requested type. Motorcycles will still be allowed
            // to park in other spot types by `ParkingSpot.isCompatibleVehicleType`, but available
            // counts shown per type reflect only dedicated spots.
            if (!spot.isOccupied() && spot.getSpotType() == type) {
                available.add(spot);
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
}