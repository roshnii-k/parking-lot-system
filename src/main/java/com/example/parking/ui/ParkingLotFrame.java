package com.example.parking.ui;

import com.example.parking.model.Ticket;
import com.example.parking.model.Vehicle;
import com.example.parking.model.VehicleType;
import com.example.parking.service.ParkingLotService;
import com.example.parking.service.UnparkReceipt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ParkingLotFrame extends JFrame {
    private final ParkingLotService service;

    private final JTextField capacityField;
    private final JButton resetButton;

    private final JTextField licenseField;
    private final JComboBox<VehicleType> typeCombo;
    private final JButton parkButton;

    private final JTextField unparkLicenseField;
    private final JTextField unparkTicketField;
    private final JButton unparkByPlateButton;
    private final JButton unparkByTicketButton;

    private final JLabel statusLabel;

    private final DefaultTableModel ticketsModel;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ParkingLotFrame() {
        super("Parking Lot System");
        this.service = new ParkingLotService(10);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Top panel: capacity and reset
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Capacity:"));
        capacityField = new JTextField(String.valueOf(service.getCapacity()), 5);
        capacityField.setEditable(false);
        topPanel.add(capacityField);
        resetButton = new JButton("Reset Lot");
        topPanel.add(resetButton);

        // Middle panel: park controls
        JPanel parkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        parkPanel.setBorder(BorderFactory.createTitledBorder("Park Vehicle"));
        parkPanel.add(new JLabel("Plate:"));
        licenseField = new JTextField(10);
        parkPanel.add(licenseField);
        parkPanel.add(new JLabel("Type:"));
        typeCombo = new JComboBox<>(VehicleType.values());
        parkPanel.add(typeCombo);
        parkButton = new JButton("Park");
        parkPanel.add(parkButton);

        // Middle panel: unpark controls
        JPanel unparkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        unparkPanel.setBorder(BorderFactory.createTitledBorder("Unpark Vehicle"));
        unparkPanel.add(new JLabel("By Plate:"));
        unparkLicenseField = new JTextField(10);
        unparkPanel.add(unparkLicenseField);
        unparkByPlateButton = new JButton("Unpark by Plate");
        unparkPanel.add(unparkByPlateButton);
        unparkPanel.add(new JLabel("or Ticket ID:"));
        unparkTicketField = new JTextField(6);
        unparkPanel.add(unparkTicketField);
        unparkByTicketButton = new JButton("Unpark by Ticket");
        unparkPanel.add(unparkByTicketButton);

        // Table of active tickets
        String[] columns = {"Ticket ID", "Plate", "Type", "Spot", "Start Time"};
        ticketsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable ticketsTable = new JTable(ticketsModel);
        JScrollPane tableScroll = new JScrollPane(ticketsTable);

        // Status bar
        statusLabel = new JLabel("Ready.");

        // Layout
        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        centerPanel.add(parkPanel);
        centerPanel.add(unparkPanel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(centerPanel, BorderLayout.CENTER);
        getContentPane().add(tableScroll, BorderLayout.EAST);
        getContentPane().add(statusLabel, BorderLayout.SOUTH);

        // Wire events
        resetButton.addActionListener(e -> onReset());
        parkButton.addActionListener(e -> onPark());
        unparkByPlateButton.addActionListener(e -> onUnparkByPlate());
        unparkByTicketButton.addActionListener(e -> onUnparkByTicket());

        refreshTicketsTable();
    }

    private void onReset() {
        // Simple reset: new service with the same capacity
        int capacity = service.getCapacity();
        ParkingLotFrame newFrame = new ParkingLotFrame();
        newFrame.setVisible(true);
        dispose();
    }

    private void onPark() {
        String plate = licenseField.getText().trim();
        VehicleType type = (VehicleType) typeCombo.getSelectedItem();
        if (plate.isEmpty()) {
            showError("Enter license plate");
            return;
        }
        try {
            Ticket ticket = service.parkVehicle(new Vehicle(plate, type));
            showInfo("Parked: ticket " + ticket.getTicketId() + ", spot " + ticket.getSpotNumber());
            licenseField.setText("");
            refreshTicketsTable();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onUnparkByPlate() {
        String plate = unparkLicenseField.getText().trim();
        if (plate.isEmpty()) {
            showError("Enter license plate");
            return;
        }
        try {
            UnparkReceipt receipt = service.unparkByLicensePlate(plate);
            showReceipt(receipt);
            unparkLicenseField.setText("");
            refreshTicketsTable();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onUnparkByTicket() {
        String idText = unparkTicketField.getText().trim();
        if (idText.isEmpty()) {
            showError("Enter ticket id");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            UnparkReceipt receipt = service.unparkByTicketId(id);
            showReceipt(receipt);
            unparkTicketField.setText("");
            refreshTicketsTable();
        } catch (NumberFormatException nfe) {
            showError("Invalid ticket id");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshTicketsTable() {
        ticketsModel.setRowCount(0);
        for (Ticket t : service.getActiveTicketsSorted()) {
            ticketsModel.addRow(new Object[]{
                    t.getTicketId(),
                    t.getLicensePlate(),
                    t.getVehicleType(),
                    t.getSpotNumber(),
                    TIME_FORMATTER.format(t.getStartTime().atZone(ZoneId.systemDefault()))
            });
        }
        statusLabel.setText("Available: " + service.getAvailableSpotCount() + "/" + service.getCapacity());
    }

    private void showReceipt(UnparkReceipt receipt) {
        BigDecimal fee = receipt.getFee();
        String message = "Ticket: " + receipt.getTicketId() +
                "\nPlate: " + receipt.getLicensePlate() +
                "\nSpot: " + receipt.getSpotNumber() +
                "\nStart: " + TIME_FORMATTER.format(receipt.getStartTime().atZone(ZoneId.systemDefault())) +
                "\nEnd: " + TIME_FORMATTER.format(receipt.getEndTime().atZone(ZoneId.systemDefault())) +
                "\nMinutes: " + receipt.getTotalMinutes() +
                "\nFee: $" + fee.setScale(2);
        JOptionPane.showMessageDialog(this, message, "Unpark Receipt", JOptionPane.INFORMATION_MESSAGE);
        statusLabel.setText("Collected $" + fee);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Error: " + msg);
    }

    private void showInfo(String msg) {
        statusLabel.setText(msg);
    }
}
