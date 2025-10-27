package pharmacy;

import pharmacy.ui.LoginFrame;
import javax.swing.SwingUtilities;

/**
 * Main class to run the Pharmacy Management System.
 *
 * MINI PROJECT
 * PHARMACY MANAGEMENT SYSTEM
 * Member 1 - Arundati Nair (16014024045)
 * Member 2 - Archi Mishra (16014024041)
 * Batch - A3
 */
public class PharmacyApp {

    public static void main(String[] args) {
        // Run the GUI on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Create and show the login frame
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }
}