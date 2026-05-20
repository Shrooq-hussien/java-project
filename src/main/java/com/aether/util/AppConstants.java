package com.aether.util;

import java.awt.Color;
import java.awt.Font;

/**
 * AppConstants.java
 * This class holds all application-wide constants such as colors, fonts, and file paths.
 * Using a constants class promotes consistency and makes it easy to modify the application's look and feel.
 */
public class AppConstants {

    // --- Color Palette ---
    public static final Color BACKGROUND_DARK = Color.decode("#1E1E1E");
    public static final Color SURFACE_DARK = Color.decode("#2D2D2D");
    public static final Color ACCENT_BLUE = Color.decode("#007ACC");
    public static final Color TEXT_LIGHT = Color.decode("#E0E0E0");
    public static final Color TEXT_MUTED = Color.decode("#808080");
    public static final Color BORDER_GRAY = Color.decode("#444444");
    public static final Color SUCCESS_GREEN = Color.decode("#4CAF50");
    public static final Color ERROR_RED = Color.decode("#F44336");
    public static final Color TRANSPARENT = new Color(0, 0, 0, 0); // For transparent backgrounds

    // --- Fonts ---
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    // --- File Paths ---
    public static final String DATA_FILE_PATH = "aether_data.ser"; // File for serialized data
    public static final String USERS_FILE_PATH = "aether_users.ser"; // File for user data

    // --- UI Dimensions ---
    public static final int BORDER_RADIUS = 10; // For rounded corners
    public static final int PADDING_LARGE = 20;
    public static final int PADDING_MEDIUM = 15;
    public static final int PADDING_SMALL = 10;

    // --- Other Constants ---
    public static final String APP_NAME = "Aether";
    public static final String APP_VERSION = "1.0.0";

    private AppConstants() {
        // Private constructor to prevent instantiation
    }
}
