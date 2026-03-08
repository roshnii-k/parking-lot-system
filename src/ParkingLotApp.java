import javax.swing.*;
import java.awt.*;

/**
 * Main application class to run the Parking Lot Management System
 */
public class ParkingLotApp {
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create and display the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                ParkingLotGUI gui = new ParkingLotGUI();
                gui.setVisible(true);
                
                // Center the window on screen
                gui.setLocationRelativeTo(null);
                
                // Show welcome message
                JOptionPane.showMessageDialog(gui,
                    "Welcome to the Parking Lot Management System!\n\n" +
                    "Features:\n" +
                    "• Park vehicles (Cars, Motorcycles, Trucks)\n" +
                    "• Exit vehicles with fee calculation\n" +
                    "• Search for parked vehicles\n" +
                    "• Real-time parking lot status\n" +
                    "• Visual grid display of all spots\n\n" +
                    "Pricing (per hour):\n" +
                    "• Cars: ₹50\n" +
                    "• Motorcycles: ₹25\n" +
                    "• Trucks: ₹100\n\n" +
                    "The parking lot has 20 car spots, 5 motorcycle spots, and 3 truck spots.",
                    "Welcome", JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Error starting the application: " + e.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}