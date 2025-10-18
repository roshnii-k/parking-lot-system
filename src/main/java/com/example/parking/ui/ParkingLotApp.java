package com.example.parking.ui;

import javax.swing.SwingUtilities;

public final class ParkingLotApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ParkingLotFrame frame = new ParkingLotFrame();
            frame.setVisible(true);
        });
    }
}
