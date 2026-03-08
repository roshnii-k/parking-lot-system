
import java.io.*;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Handles data persistence for the parking lot system
 */
public class ParkingLotDataManager {

    private static final String DATA_FILE = "parking_lot_data.txt";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    // Toggle to true to attempt database persistence (requires JDBC driver and configured db.properties)
    private static final boolean USE_DATABASE = false;

    public static void saveParkingLot(ParkingLot parkingLot) {
        if (USE_DATABASE) {
            saveToDatabase(parkingLot);
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            // Save parking lot configuration
            writer.println("PARKING_LOT_CONFIG");
            writer.println(parkingLot.getTotalSpots());
            writer.println(parkingLot.getOccupiedSpots());

            // Save all spots and their vehicles
            List<ParkingSpot> spots = parkingLot.getAllSpots();
            for (ParkingSpot spot : spots) {
                writer.println("SPOT");
                writer.println(spot.getSpotNumber());
                writer.println(spot.getSpotType().name());
                writer.println(spot.isOccupied());

                if (spot.isOccupied()) {
                    Vehicle vehicle = spot.getParkedVehicle();
                    writer.println("VEHICLE");
                    writer.println(vehicle.getLicensePlate());
                    writer.println(vehicle.getType().name());
                    writer.println(vehicle.getOwnerName());
                    writer.println(vehicle.getEntryTime().format(DATE_FORMATTER));
                }
            }

            writer.println("END");
        } catch (IOException e) {
            System.err.println("Error saving parking lot data: " + e.getMessage());
        }
    }

    public static ParkingLot loadParkingLot() {
        if (USE_DATABASE) {
            ParkingLot pl = loadFromDatabase();
            if (pl != null) {
                return pl;
            }
            // else fall back to file
        }
        File dataFile = new File(DATA_FILE);
        if (!dataFile.exists()) {
            // Return default parking lot if no data file exists
            return new ParkingLot(20, 5, 3);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
            String line = reader.readLine();
            if (!"PARKING_LOT_CONFIG".equals(line)) {
                return new ParkingLot(20, 5, 3);
            }

            int totalSpots = Integer.parseInt(reader.readLine());
            int occupiedSpots = Integer.parseInt(reader.readLine());

            // Create parking lot with default configuration for now
            // In a real application, you'd want to save/load the exact configuration
            ParkingLot parkingLot = new ParkingLot(20, 5, 3);

            // Load spots and vehicles
            while ((line = reader.readLine()) != null && !"END".equals(line)) {
                if ("SPOT".equals(line)) {
                    int spotNumber = Integer.parseInt(reader.readLine());
                    String spotTypeStr = reader.readLine();
                    Vehicle.VehicleType spotType = parseVehicleType(spotTypeStr);
                    boolean isOccupied = Boolean.parseBoolean(reader.readLine());

                    if (isOccupied) {
                        String vehicleLine = reader.readLine();
                        if ("VEHICLE".equals(vehicleLine)) {
                            String licensePlate = reader.readLine();
                            String vehicleTypeStr = reader.readLine();
                            Vehicle.VehicleType vehicleType = parseVehicleType(vehicleTypeStr);
                            String ownerName = reader.readLine();
                            String entryTimeStr = reader.readLine();

                            // Create vehicle with saved entry time
                            Vehicle vehicle = new Vehicle(licensePlate, vehicleType, ownerName);
                            // Note: In a real application, you'd need to set the entry time

                            // Find the corresponding spot and park the vehicle
                            List<ParkingSpot> spots = parkingLot.getAllSpots();
                            for (ParkingSpot spot : spots) {
                                if (spot.getSpotNumber() == spotNumber) {
                                    spot.parkVehicle(vehicle);
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            return parkingLot;

        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading parking lot data: " + e.getMessage());
            return new ParkingLot(20, 5, 3);
        }
    }

    // --- Database persistence helpers (basic example) ---
    private static void saveToDatabase(ParkingLot parkingLot) {
        // This method demonstrates a more structured schema with multiple related tables.
        // It creates/refreshes 5 tables: levels, sections, spots, owners, vehicles.
        try (Connection conn = DBConnection.getConnection()) {
            try (Statement st = conn.createStatement()) {
                // Enable foreign key enforcement (SQLite)
                st.executeUpdate("PRAGMA foreign_keys = ON");

                // Create tables if not exist
                st.executeUpdate("CREATE TABLE IF NOT EXISTS levels (level_id INTEGER PRIMARY KEY, name TEXT)");
                st.executeUpdate("CREATE TABLE IF NOT EXISTS sections (section_id INTEGER PRIMARY KEY, level_id INTEGER, name TEXT, FOREIGN KEY(level_id) REFERENCES levels(level_id))");
                st.executeUpdate("CREATE TABLE IF NOT EXISTS spots (spot_number INTEGER PRIMARY KEY, section_id INTEGER, spot_type TEXT, occupied INTEGER, FOREIGN KEY(section_id) REFERENCES sections(section_id))");
                st.executeUpdate("CREATE TABLE IF NOT EXISTS owners (owner_id INTEGER PRIMARY KEY AUTOINCREMENT, owner_name TEXT, contact TEXT)");
                st.executeUpdate("CREATE TABLE IF NOT EXISTS vehicles (license_plate TEXT PRIMARY KEY, spot_number INTEGER, type TEXT, owner_id INTEGER, entry_time TEXT, FOREIGN KEY(spot_number) REFERENCES spots(spot_number), FOREIGN KEY(owner_id) REFERENCES owners(owner_id))");

                // Clear existing data (in foreign-key safe order)
                st.executeUpdate("DELETE FROM vehicles");
                st.executeUpdate("DELETE FROM spots");
                st.executeUpdate("DELETE FROM sections");
                st.executeUpdate("DELETE FROM levels");
                st.executeUpdate("DELETE FROM owners");

                // Insert a default level and section; real apps could manage multiple
                st.executeUpdate("INSERT INTO levels(level_id, name) VALUES(1, 'Main Level')");
                st.executeUpdate("INSERT INTO sections(section_id, level_id, name) VALUES(1, 1, 'A')");
            }

            String insertSpotSql = "INSERT INTO spots(spot_number, section_id, spot_type, occupied) VALUES(?,?,?,?)";
            String insertOwnerSql = "INSERT INTO owners(owner_name, contact) VALUES(?,?)";
            String insertVehicleSql = "INSERT INTO vehicles(license_plate, spot_number, type, owner_id, entry_time) VALUES(?,?,?,?,?)";

            try (PreparedStatement psSpot = conn.prepareStatement(insertSpotSql); PreparedStatement psOwner = conn.prepareStatement(insertOwnerSql, Statement.RETURN_GENERATED_KEYS); PreparedStatement psVehicle = conn.prepareStatement(insertVehicleSql)) {
                // Keep a simple cache of owner name -> owner_id so we can reuse owners
                Map<String, Integer> ownerCache = new HashMap<>();

                for (ParkingSpot spot : parkingLot.getAllSpots()) {
                    psSpot.setInt(1, spot.getSpotNumber());
                    psSpot.setInt(2, 1); // section_id
                    psSpot.setString(3, spot.getSpotType().name());
                    psSpot.setInt(4, spot.isOccupied() ? 1 : 0);
                    psSpot.executeUpdate();

                    if (spot.isOccupied()) {
                        Vehicle v = spot.getParkedVehicle();
                        String ownerName = v.getOwnerName();
                        Integer ownerId = ownerCache.get(ownerName);
                        if (ownerId == null) {
                            psOwner.setString(1, ownerName);
                            psOwner.setString(2, "");
                            psOwner.executeUpdate();
                            try (ResultSet gk = psOwner.getGeneratedKeys()) {
                                if (gk.next()) {
                                    ownerId = gk.getInt(1);
                                }
                            }
                            if (ownerId == null) {
                                ownerId = -1;
                            }
                            ownerCache.put(ownerName, ownerId);
                        }

                        psVehicle.setString(1, v.getLicensePlate());
                        psVehicle.setInt(2, spot.getSpotNumber());
                        psVehicle.setString(3, v.getType().name());
                        psVehicle.setInt(4, ownerId);
                        psVehicle.setString(5, v.getFormattedEntryTime());
                        psVehicle.executeUpdate();
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error saving to database: " + e.getMessage());
        }
    }

    private static ParkingLot loadFromDatabase() {
        try (Connection conn = DBConnection.getConnection()) {
            // If spots table doesn't exist or is empty, return null to allow fallback
            try (Statement st = conn.createStatement()) {
                ResultSet rs = st.executeQuery("SELECT COUNT(*) as cnt FROM sqlite_master WHERE type='table' AND name='spots'");
                boolean hasSpotsTable = false;
                if (rs.next()) {
                    hasSpotsTable = rs.getInt("cnt") > 0;
                }
                if (!hasSpotsTable) {
                    return null;
                }
            }

            // Load spots
            Map<Integer, ParkingSpot> spotMap = new HashMap<>();
            try (Statement st = conn.createStatement()) {
                ResultSet rs = st.executeQuery("SELECT spot_number, spot_type, occupied FROM spots ORDER BY spot_number");
                while (rs.next()) {
                    int num = rs.getInt("spot_number");
                    Vehicle.VehicleType type = Vehicle.VehicleType.valueOf(rs.getString("spot_type"));
                    ParkingSpot spot = new ParkingSpot(num, type);
                    boolean occ = rs.getInt("occupied") != 0;
                    if (occ) {
                        // vehicle will be set later
                    }
                    spotMap.put(num, spot);
                }
            }

            if (spotMap.isEmpty()) {
                return null;
            }

            // Create ParkingLot with counts derived from spot types (best-effort)
            int carCount = 0, motoCount = 0, truckCount = 0;
            for (ParkingSpot s : spotMap.values()) {
                switch (s.getSpotType()) {
                    case CAR:
                        carCount++;
                        break;
                    case MOTORCYCLE:
                        motoCount++;
                        break;
                    case TRUCK:
                        truckCount++;
                        break;
                }
            }

            ParkingLot parkingLot = new ParkingLot(carCount, motoCount, truckCount);

            // Clear default spots and rebuild using spotMap to preserve spot numbers
            // Replace internal spots list by mapping spot number -> spot
            List<ParkingSpot> slots = parkingLot.getAllSpots();
            // Ensure the list size matches total; if not, try to adapt
            // We'll set vehicles by spot_number

            // Load vehicles (and their owners) and park in corresponding spots
            try (Statement st = conn.createStatement()) {
                ResultSet rs = st.executeQuery("SELECT v.license_plate, v.spot_number, v.type, o.owner_name, v.entry_time "
                        + "FROM vehicles v LEFT JOIN owners o ON v.owner_id = o.owner_id");
                while (rs.next()) {
                    String plate = rs.getString("license_plate");
                    int spotNum = rs.getInt("spot_number");
                    String vtypeStr = rs.getString("type");
                    Vehicle.VehicleType vtype = parseVehicleType(vtypeStr);
                    String owner = rs.getString("owner_name");
                    if (owner == null) {
                        owner = "";
                    }
                    String entry = rs.getString("entry_time");

                    Vehicle v = new Vehicle(plate, vtype, owner);
                    // entry time can't be set via constructor; project doesn't expose setter, so we keep current time

                    if (spotNum - 1 >= 0 && spotNum - 1 < slots.size()) {
                        ParkingSpot target = slots.get(spotNum - 1);
                        target.parkVehicle(v);
                    }
                }
            }

            return parkingLot;
        } catch (Exception e) {
            System.err.println("Error loading from database: " + e.getMessage());
            return null;
        }
    }

    // Accept either enum name (e.g. CAR) or display string (e.g. Car)
    private static Vehicle.VehicleType parseVehicleType(String s) {
        if (s == null) {
            return Vehicle.VehicleType.CAR; // default

                }s = s.trim();
        // Try exact name match first
        try {
            return Vehicle.VehicleType.valueOf(s);
        } catch (IllegalArgumentException ignore) {
        }

        // Try matching by display string (toString)
        for (Vehicle.VehicleType vt : Vehicle.VehicleType.values()) {
            if (vt.toString().equalsIgnoreCase(s) || vt.name().equalsIgnoreCase(s)) {
                return vt;
            }
        }

        // Fallback
        return Vehicle.VehicleType.CAR;
    }

    public static void exportToCSV(ParkingLot parkingLot, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("Spot Number,Spot Type,Occupied,License Plate,Vehicle Type,Owner Name,Entry Time,Fee (₹)");

            List<ParkingSpot> spots = parkingLot.getAllSpots();
            for (ParkingSpot spot : spots) {
                writer.print(spot.getSpotNumber() + ",");
                writer.print(spot.getSpotType() + ",");
                writer.print(spot.isOccupied() + ",");

                if (spot.isOccupied()) {
                    Vehicle vehicle = spot.getParkedVehicle();
                    double fee = parkingLot.calculateFee(vehicle);
                    writer.print(vehicle.getLicensePlate() + ",");
                    writer.print(vehicle.getType() + ",");
                    writer.print(vehicle.getOwnerName() + ",");
                    writer.print(vehicle.getFormattedEntryTime() + ",");
                    writer.print(String.format("%.2f", fee));
                } else {
                    writer.print(",,,,");
                }
                writer.println();
            }
        } catch (IOException e) {
            System.err.println("Error exporting to CSV: " + e.getMessage());
        }
    }
}
