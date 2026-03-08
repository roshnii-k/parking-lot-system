/**
 * Represents a single parking spot in the parking lot
 */
public class ParkingSpot {
    private int spotNumber;
    private boolean isOccupied;
    private Vehicle parkedVehicle;
    private Vehicle.VehicleType spotType;
    
    public ParkingSpot(int spotNumber, Vehicle.VehicleType spotType) {
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.isOccupied = false;
        this.parkedVehicle = null;
    }
    
    public boolean parkVehicle(Vehicle vehicle) {
        if (isOccupied || !isCompatibleVehicleType(vehicle)) {
            return false;
        }
        
        this.parkedVehicle = vehicle;
        this.isOccupied = true;
        return true;
    }
    
    public Vehicle removeVehicle() {
        if (!isOccupied) {
            return null;
        }
        
        Vehicle vehicle = this.parkedVehicle;
        this.parkedVehicle = null;
        this.isOccupied = false;
        return vehicle;
    }
    
    private boolean isCompatibleVehicleType(Vehicle vehicle) {
        // Cars can park in car spots, motorcycles in any spot, trucks in truck spots
        return spotType == Vehicle.VehicleType.CAR && vehicle.getType() == Vehicle.VehicleType.CAR ||
               spotType == Vehicle.VehicleType.TRUCK && vehicle.getType() == Vehicle.VehicleType.TRUCK ||
               vehicle.getType() == Vehicle.VehicleType.MOTORCYCLE;
    }
    
    // Getters
    public int getSpotNumber() { return spotNumber; }
    public boolean isOccupied() { return isOccupied; }
    public Vehicle getParkedVehicle() { return parkedVehicle; }
    public Vehicle.VehicleType getSpotType() { return spotType; }
    
    public String getStatus() {
        if (isOccupied) {
            return String.format("Spot %d: %s", spotNumber, parkedVehicle.getLicensePlate());
        } else {
            return String.format("Spot %d: Available (%s)", spotNumber, spotType);
        }
    }
    
    @Override
    public String toString() {
        return getStatus();
    }
}