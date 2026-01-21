package ma.ensias.salles.client;

import ma.ensias.salles.ui.AdminDashboard;

import javax.swing.*;

/**
 * Main entry point for the client application.
 * Launches the AdminDashboard which provides both user and admin functionality.
 */
public class MainClient {
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel
        }

        // Launch the dashboard
        SwingUtilities.invokeLater(() -> {
            AdminDashboard dashboard = new AdminDashboard();
            dashboard.setVisible(true);
        });
    }
}
