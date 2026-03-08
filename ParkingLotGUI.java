import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ParkingLotGUI extends JFrame {
    private ParkingLot parkingLot;
    private JTextArea statusArea;
    private JTextField licensePlateField;
    private JTextField ownerNameField;
    private JComboBox<Vehicle.VehicleType> vehicleTypeCombo;
    private JTextField searchField;

    public ParkingLotGUI() {
        parkingLot = new ParkingLot(20, 5, 3);
        initializeGUI();
        updateStatus();
    }

    private void initializeGUI() {
        setTitle("Parking Lot Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel leftPanel = createControlPanel();
        JPanel rightPanel = createStatusPanel();

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        setSize(1000, 700);
        setLocationRelativeTo(null);
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Vehicle Operations"));
        panel.setPreferredSize(new Dimension(300, 0));

        // Park Vehicle Section
        JPanel parkPanel = new JPanel(new GridBagLayout());
        parkPanel.setBorder(BorderFactory.createTitledBorder("Park Vehicle"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        parkPanel.add(new JLabel("License Plate:"), gbc);
        gbc.gridx = 1;
        licensePlateField = new JTextField(15);
        parkPanel.add(licensePlateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        parkPanel.add(new JLabel("Owner Name:"), gbc);
        gbc.gridx = 1;
        ownerNameField = new JTextField(15);
        parkPanel.add(ownerNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        parkPanel.add(new JLabel("Vehicle Type:"), gbc);
        gbc.gridx = 1;
        vehicleTypeCombo = new JComboBox<>(Vehicle.VehicleType.values());
        parkPanel.add(vehicleTypeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton parkButton = new JButton("Park Vehicle");
        parkButton.addActionListener(new ParkVehicleListener());
        parkPanel.add(parkButton, gbc);

        panel.add(parkPanel);

        // Exit Vehicle Section
        JPanel exitPanel = new JPanel(new GridBagLayout());
        exitPanel.setBorder(BorderFactory.createTitledBorder("Exit Vehicle"));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        exitPanel.add(new JLabel("License Plate:"), gbc);
        gbc.gridx = 1;
        JTextField exitLicenseField = new JTextField(15);
        exitPanel.add(exitLicenseField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        JButton exitButton = new JButton("Exit Vehicle");
        exitButton.addActionListener(new ExitVehicleListener(exitLicenseField));
        exitPanel.add(exitButton, gbc);

        panel.add(exitPanel);

        // Search Section
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Vehicle"));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(new JLabel("License Plate:"), gbc);
        gbc.gridx = 1;
        searchField = new JTextField(15);
        searchPanel.add(searchField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        JButton searchButton = new JButton("Search Vehicle");
        searchButton.addActionListener(new SearchVehicleListener());
        searchPanel.add(searchButton, gbc);

        panel.add(searchPanel);

        // Show Spot Details Button
        JButton showDetailsButton = new JButton("Show Spot Details");
        showDetailsButton.addActionListener(e -> showSpotDetails());
        panel.add(showDetailsButton);

        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("System Status"));

        statusArea = new JTextArea(25, 60);
        statusArea.setEditable(false);
        statusArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));

        JScrollPane scrollPane = new JScrollPane(statusArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void updateStatus() {
        StringBuilder status = new StringBuilder();
        status.append(parkingLot.getStatus()).append("\n\n");

        for (Vehicle.VehicleType type : Vehicle.VehicleType.values()) {
            List<ParkingSpot> available = parkingLot.getAvailableSpots(type);
            status.append(String.format("%s spots available: %d\n", type, available.size()));
        }

        status.append("\n=== PARKING LOT GRID ===\n");
        List<ParkingSpot> spots = parkingLot.getAllSpots();
        for (int i = 0; i < spots.size(); i++) {
            ParkingSpot spot = spots.get(i);
            if (i % 5 == 0) status.append("\n");

            if (spot.isOccupied()) {
                Vehicle vehicle = spot.getParkedVehicle();
                String spotInfo = String.format("[%d: %s-%s] ", 
                    spot.getSpotNumber(), 
                    spot.getSpotType().toString().substring(0, 3),
                    vehicle.getLicensePlate());
                status.append(spotInfo);
            } else {
                status.append(String.format("[%d: %s-FREE] ", 
                    spot.getSpotNumber(), 
                    spot.getSpotType().toString().substring(0, 3)));
            }
        }

        status.append("\n\n=== DETAILED SPOT INFORMATION ===\n");
        status.append("Format: [Spot#: SpotType-VehicleLicense]\n");
        status.append("Legend: CAR=Car Spot, MOT=Motorcycle Spot, TRU=Truck Spot\n\n");

        for (ParkingSpot spot : spots) {
            if (spot.isOccupied()) {
                Vehicle vehicle = spot.getParkedVehicle();
                status.append(String.format("Spot %d (%s): %s (%s) - Owner: %s\n",
                    spot.getSpotNumber(),
                    spot.getSpotType(),
                    vehicle.getLicensePlate(),
                    vehicle.getType(),
                    vehicle.getOwnerName()));
            }
        }

        statusArea.setText(status.toString());
    }

    private void showSpotDetails() {
        StringBuilder details = new StringBuilder();
        details.append("=== DETAILED PARKING LOT ANALYSIS ===\n\n");
        
        List<ParkingSpot> spots = parkingLot.getAllSpots();
        
        int motorcyclesInCarSpots = 0;
        int motorcyclesInMotorcycleSpots = 0;
        int motorcyclesInTruckSpots = 0;
        int carsInCarSpots = 0;
        int trucksInTruckSpots = 0;
        
        for (ParkingSpot spot : spots) {
            if (spot.isOccupied()) {
                Vehicle vehicle = spot.getParkedVehicle();
                if (vehicle.getType() == Vehicle.VehicleType.MOTORCYCLE) {
                    if (spot.getSpotType() == Vehicle.VehicleType.CAR) {
                        motorcyclesInCarSpots++;
                    } else if (spot.getSpotType() == Vehicle.VehicleType.MOTORCYCLE) {
                        motorcyclesInMotorcycleSpots++;
                    } else if (spot.getSpotType() == Vehicle.VehicleType.TRUCK) {
                        motorcyclesInTruckSpots++;
                    }
                } else if (vehicle.getType() == Vehicle.VehicleType.CAR) {
                    carsInCarSpots++;
                } else if (vehicle.getType() == Vehicle.VehicleType.TRUCK) {
                    trucksInTruckSpots++;
                }
            }
        }
        
        details.append("VEHICLE DISTRIBUTION:\n");
        details.append(String.format("Cars in Car Spots: %d\n", carsInCarSpots));
        details.append(String.format("Motorcycles in Car Spots: %d\n", motorcyclesInCarSpots));
        details.append(String.format("Motorcycles in Motorcycle Spots: %d\n", motorcyclesInMotorcycleSpots));
        details.append(String.format("Motorcycles in Truck Spots: %d\n", motorcyclesInTruckSpots));
        details.append(String.format("Trucks in Truck Spots: %d\n", trucksInTruckSpots));
        
        details.append("\nMOTORCYCLE PARKING ANALYSIS:\n");
        int totalMotorcycles = motorcyclesInCarSpots + motorcyclesInMotorcycleSpots + motorcyclesInTruckSpots;
        if (totalMotorcycles > 0) {
            details.append(String.format("Total Motorcycles Parked: %d\n", totalMotorcycles));
            details.append(String.format("  - In Car Spots: %d (%.1f%%)\n", 
                motorcyclesInCarSpots, (motorcyclesInCarSpots * 100.0 / totalMotorcycles)));
            details.append(String.format("  - In Motorcycle Spots: %d (%.1f%%)\n", 
                motorcyclesInMotorcycleSpots, (motorcyclesInMotorcycleSpots * 100.0 / totalMotorcycles)));
            details.append(String.format("  - In Truck Spots: %d (%.1f%%)\n", 
                motorcyclesInTruckSpots, (motorcyclesInTruckSpots * 100.0 / totalMotorcycles)));
        } else {
            details.append("No motorcycles currently parked.\n");
        }
        
        JOptionPane.showMessageDialog(this, details.toString(), 
            "Spot Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private class ParkVehicleListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String licensePlate = licensePlateField.getText().trim();
            String ownerName = ownerNameField.getText().trim();
            Vehicle.VehicleType type = (Vehicle.VehicleType) vehicleTypeCombo.getSelectedItem();

            if (licensePlate.isEmpty() || ownerName.isEmpty()) {
                JOptionPane.showMessageDialog(ParkingLotGUI.this,
                    "Please enter both license plate and owner name.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Vehicle vehicle = new Vehicle(licensePlate, type, ownerName);

            if (parkingLot.parkVehicle(vehicle)) {
                JOptionPane.showMessageDialog(ParkingLotGUI.this,
                    "Vehicle parked successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                licensePlateField.setText("");
                ownerNameField.setText("");
                updateStatus();
            } else {
                JOptionPane.showMessageDialog(ParkingLotGUI.this,
                    "Failed to park vehicle. No available spots or vehicle already parked.",
                    "Parking Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class ExitVehicleListener implements ActionListener {
        private JTextField licenseField;

        public ExitVehicleListener(JTextField licenseField) {
            this.licenseField = licenseField;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            String licensePlate = licenseField.getText().trim();

            if (licensePlate.isEmpty()) {
                JOptionPane.showMessageDialog(ParkingLotGUI.this,
                    "Please enter license plate.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Vehicle vehicle = parkingLot.removeVehicle(licensePlate);

            if (vehicle != null) {
                double fee = parkingLot.calculateFee(vehicle);
                String message = String.format(
                    "Vehicle exited successfully!\n\n" +
                    "License Plate: %s\n" +
                    "Owner: %s\n" +
                    "Vehicle Type: %s\n" +
                    "Entry Time: %s\n" +
                    "Parking Duration: %d minutes\n" +
                    "Total Fee: ₹%.2f",
                    vehicle.getLicensePlate(),
                    vehicle.getOwnerName(),
                    vehicle.getType(),
                    vehicle.getFormattedEntryTime(),
                    vehicle.getParkingDurationInMinutes(),
                    fee
                );

                JOptionPane.showMessageDialog(ParkingLotGUI.this, message,
                    "Exit Successful", JOptionPane.INFORMATION_MESSAGE);

                licenseField.setText("");
                updateStatus();
            } else {
                JOptionPane.showMessageDialog(ParkingLotGUI.this,
                    "Vehicle not found in parking lot.", "Exit Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class SearchVehicleListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String licensePlate = searchField.getText().trim();

            if (licensePlate.isEmpty()) {
                JOptionPane.showMessageDialog(ParkingLotGUI.this,
                    "Please enter license plate.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ParkingSpot spot = parkingLot.findVehicleSpot(licensePlate);

            if (spot != null && spot.isOccupied()) {
                Vehicle vehicle = spot.getParkedVehicle();
                double fee = parkingLot.calculateFee(vehicle);
                String message = String.format(
                    "Vehicle Found!\n\n" +
                    "License Plate: %s\n" +
                    "Owner: %s\n" +
                    "Vehicle Type: %s\n" +
                    "Spot Number: %d\n" +
                    "Spot Type: %s\n" +
                    "Entry Time: %s\n" +
                    "Parking Duration: %d minutes\n" +
                    "Current Fee: ₹%.2f",
                    vehicle.getLicensePlate(),
                    vehicle.getOwnerName(),
                    vehicle.getType(),
                    spot.getSpotNumber(),
                    spot.getSpotType(),
                    vehicle.getFormattedEntryTime(),
                    vehicle.getParkingDurationInMinutes(),
                    fee
                );

                JOptionPane.showMessageDialog(ParkingLotGUI.this, message,
                    "Vehicle Found", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(ParkingLotGUI.this,
                    "Vehicle not found in parking lot.", "Search Result", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}