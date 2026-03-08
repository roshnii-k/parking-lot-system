import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Main GUI application for the parking lot management system
 */
public class ParkingLotGUI extends JFrame {
    private ParkingLot parkingLot;
    private JPanel parkingGridPanel;
    private JTextArea statusArea;
    private JTextField licensePlateField;
    private JTextField ownerNameField;
    private JComboBox<Vehicle.VehicleType> vehicleTypeCombo;
    private JButton parkButton;
    private JButton exitButton;
    private JButton searchButton;
    private JTextField searchField;
    private JButton saveButton;
    private JButton loadButton;
    private JButton exportButton;
    
    public ParkingLotGUI() {
        // Try to load existing data, otherwise create new parking lot
        parkingLot = ParkingLotDataManager.loadParkingLot();
        
        initializeGUI();
        updateParkingGrid();
        updateStatus();
        
        // Add window close listener to save data
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(ParkingLotGUI.this,
                    "Do you want to save the parking lot data before closing?",
                    "Save Before Exit", JOptionPane.YES_NO_CANCEL_OPTION);
                
                if (option == JOptionPane.YES_OPTION) {
                    ParkingLotDataManager.saveParkingLot(parkingLot);
                    System.exit(0);
                } else if (option == JOptionPane.NO_OPTION) {
                    System.exit(0);
                }
                // If CANCEL, do nothing (keep window open)
            }
        });
    }
    
    private void initializeGUI() {
        setTitle("Parking Lot Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Create main panels
        JPanel leftPanel = createControlPanel();
        JPanel rightPanel = createParkingGridPanel();
        JPanel bottomPanel = createStatusPanel();
        
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new TitledBorder("Vehicle Operations"));
        panel.setPreferredSize(new Dimension(300, 0));
        
        // Park Vehicle Section
        JPanel parkPanel = new JPanel(new GridBagLayout());
        parkPanel.setBorder(new TitledBorder("Park Vehicle"));
        GridBagConstraints gbc = new GridBagConstraints();
        
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // License Plate
        gbc.gridx = 0; gbc.gridy = 0;
        parkPanel.add(new JLabel("License Plate:"), gbc);
        gbc.gridx = 1;
        licensePlateField = new JTextField(15);
        parkPanel.add(licensePlateField, gbc);
        
        // Owner Name
        gbc.gridx = 0; gbc.gridy = 1;
        parkPanel.add(new JLabel("Owner Name:"), gbc);
        gbc.gridx = 1;
        ownerNameField = new JTextField(15);
        parkPanel.add(ownerNameField, gbc);
        
        // Vehicle Type
        gbc.gridx = 0; gbc.gridy = 2;
        parkPanel.add(new JLabel("Vehicle Type:"), gbc);
        gbc.gridx = 1;
        vehicleTypeCombo = new JComboBox<>(Vehicle.VehicleType.values());
        parkPanel.add(vehicleTypeCombo, gbc);
        
        // Park Button
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        parkButton = new JButton("Park Vehicle");
        parkButton.addActionListener(new ParkVehicleListener());
        parkPanel.add(parkButton, gbc);
        
        panel.add(parkPanel);
        
        // Exit Vehicle Section
        JPanel exitPanel = new JPanel(new GridBagLayout());
        exitPanel.setBorder(new TitledBorder("Exit Vehicle"));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        exitPanel.add(new JLabel("License Plate:"), gbc);
        gbc.gridx = 1;
        JTextField exitLicenseField = new JTextField(15);
        exitPanel.add(exitLicenseField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        exitButton = new JButton("Exit Vehicle");
        exitButton.addActionListener(new ExitVehicleListener(exitLicenseField));
        exitPanel.add(exitButton, gbc);
        
        panel.add(exitPanel);
        
        // Search Section
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(new TitledBorder("Search Vehicle"));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(new JLabel("License Plate:"), gbc);
        gbc.gridx = 1;
        searchField = new JTextField(15);
        searchPanel.add(searchField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        searchButton = new JButton("Search Vehicle");
        searchButton.addActionListener(new SearchVehicleListener());
        searchPanel.add(searchButton, gbc);
        
        panel.add(searchPanel);
        
        // Data Management Section
        JPanel dataPanel = new JPanel(new GridBagLayout());
        dataPanel.setBorder(new TitledBorder("Data Management"));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        saveButton = new JButton("Save Data");
        saveButton.addActionListener(e -> {
            ParkingLotDataManager.saveParkingLot(parkingLot);
            JOptionPane.showMessageDialog(ParkingLotGUI.this, 
                "Parking lot data saved successfully!", "Save Complete", JOptionPane.INFORMATION_MESSAGE);
        });
        gbc.gridx = 0; gbc.gridy = 0;
        dataPanel.add(saveButton, gbc);
        
        loadButton = new JButton("Load Data");
        loadButton.addActionListener(e -> {
            parkingLot = ParkingLotDataManager.loadParkingLot();
            updateParkingGrid();
            updateStatus();
            JOptionPane.showMessageDialog(ParkingLotGUI.this, 
                "Parking lot data loaded successfully!", "Load Complete", JOptionPane.INFORMATION_MESSAGE);
        });
        gbc.gridx = 1; gbc.gridy = 0;
        dataPanel.add(loadButton, gbc);
        
        exportButton = new JButton("Export CSV");
        exportButton.addActionListener(e -> {
            String filename = JOptionPane.showInputDialog(ParkingLotGUI.this, 
                "Enter filename for CSV export:", "Export Data", JOptionPane.QUESTION_MESSAGE);
            if (filename != null && !filename.trim().isEmpty()) {
                if (!filename.endsWith(".csv")) {
                    filename += ".csv";
                }
                ParkingLotDataManager.exportToCSV(parkingLot, filename);
                JOptionPane.showMessageDialog(ParkingLotGUI.this, 
                    "Data exported to " + filename, "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        dataPanel.add(exportButton, gbc);
        
        panel.add(dataPanel);
        
        // Refresh Button
        JButton refreshButton = new JButton("Refresh Display");
        refreshButton.addActionListener(e -> {
            updateParkingGrid();
            updateStatus();
        });
        panel.add(refreshButton);
        
        return panel;
    }
    
    private JPanel createParkingGridPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(new TitledBorder("Parking Lot Grid"));
        panel.setLayout(new BorderLayout());
        
        parkingGridPanel = new JPanel();
        parkingGridPanel.setLayout(new GridLayout(0, 5, 5, 5));
        parkingGridPanel.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(parkingGridPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("System Status"));
        
        statusArea = new JTextArea(4, 50);
        statusArea.setEditable(false);
        statusArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(statusArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void updateParkingGrid() {
        parkingGridPanel.removeAll();
        
        List<ParkingSpot> spots = parkingLot.getAllSpots();
        for (ParkingSpot spot : spots) {
            JButton spotButton = new JButton();
            spotButton.setPreferredSize(new Dimension(80, 60));
            spotButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
            
            if (spot.isOccupied()) {
                spotButton.setText("<html><center>" + spot.getSpotNumber() + 
                                 "<br>" + spot.getParkedVehicle().getLicensePlate() + 
                                 "<br>" + spot.getParkedVehicle().getType() + "</center></html>");
                spotButton.setBackground(Color.RED);
                spotButton.setForeground(Color.WHITE);
            } else {
                spotButton.setText("<html><center>" + spot.getSpotNumber() + 
                                 "<br>Available<br>" + spot.getSpotType() + "</center></html>");
                spotButton.setBackground(Color.GREEN);
                spotButton.setForeground(Color.BLACK);
            }
            
            spotButton.setToolTipText(spot.toString());
            parkingGridPanel.add(spotButton);
        }
        
        parkingGridPanel.revalidate();
        parkingGridPanel.repaint();
    }
    
    private void updateStatus() {
        StringBuilder status = new StringBuilder();
        status.append(parkingLot.getStatus()).append("\n\n");
        
        // Show available spots by type
        for (Vehicle.VehicleType type : Vehicle.VehicleType.values()) {
            List<ParkingSpot> available = parkingLot.getAvailableSpots(type);
            status.append(String.format("%s spots available: %d\n", type, available.size()));
        }
        
        statusArea.setText(status.toString());
    }
    
    // Event Listeners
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
                updateParkingGrid();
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
                updateParkingGrid();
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
                    "Entry Time: %s\n" +
                    "Parking Duration: %d minutes\n" +
                    "Current Fee: ₹%.2f",
                    vehicle.getLicensePlate(),
                    vehicle.getOwnerName(),
                    vehicle.getType(),
                    spot.getSpotNumber(),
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