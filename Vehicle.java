import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Vehicle {
    private String licensePlate;
    private VehicleType type;
    private LocalDateTime entryTime;
    private String ownerName;
    
    public enum VehicleType {
        CAR("Car"),
        MOTORCYCLE("Motorcycle"),
        TRUCK("Truck");
        
        private final String displayName;
        
        VehicleType(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public Vehicle(String licensePlate, VehicleType type, String ownerName) {
        this.licensePlate = licensePlate.toUpperCase();
        this.type = type;
        this.ownerName = ownerName;
        this.entryTime = LocalDateTime.now();
    }
    
    public String getLicensePlate() { return licensePlate; }
    public VehicleType getType() { return type; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public String getOwnerName() { return ownerName; }
    
    public String getFormattedEntryTime() {
        return entryTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public long getParkingDurationInMinutes() {
        return java.time.Duration.between(entryTime, LocalDateTime.now()).toMinutes();
    }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - %s", licensePlate, type, getFormattedEntryTime());
    }
}