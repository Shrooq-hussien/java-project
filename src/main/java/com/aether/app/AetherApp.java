package com.aether.app;

import javax.swing.*;

/**
 * AetherApp.java
 * Main entry point for the Aether desktop application.
 * This class is responsible for creating and displaying the MainFrame.
 */
public class AetherApp {
    public static void main(String[] args) {
        // Ensure Swing UI updates are done on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
