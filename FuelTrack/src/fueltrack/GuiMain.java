package fueltrack;

import fueltrack.gui.FuelGui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the graphical version. Run this class to open the FuelTrack window.
 * (Main.java still starts the console version.)
 *
 * LOOK HERE IF: the window does not open at all.
 */
public class GuiMain {
    public static void main(String[] args) {
        try {
            // Use the look of the user's operating system (Windows, macOS, Linux).
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Not important: Java's default look is used instead.
        }

        // Swing windows must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> new FuelGui().setVisible(true));
    }
}
