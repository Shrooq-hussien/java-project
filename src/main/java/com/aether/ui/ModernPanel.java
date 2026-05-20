package com.aether.ui;

import com.aether.util.AppConstants;

import javax.swing.*;
import java.awt.*;

/**
 * ModernPanel.java
 * A custom JPanel that provides a modern, styled look with rounded corners and optional shadows.
 * Demonstrates Inheritance (extends JPanel) and Encapsulation (styling details are hidden).
 */
public class ModernPanel extends JPanel {

    private int borderRadius = AppConstants.BORDER_RADIUS;
    private Color backgroundColor = AppConstants.SURFACE_DARK;
    private boolean hasShadow = false;

    public ModernPanel() {
        this(new FlowLayout());
    }

    public ModernPanel(LayoutManager layout) {
        super(layout);
        initStyle();
    }

    public ModernPanel(LayoutManager layout, Color bgColor, boolean shadow) {
        super(layout);
        this.backgroundColor = bgColor;
        this.hasShadow = shadow;
        initStyle();
    }

    private void initStyle() {
        setOpaque(false); // Crucial for custom painting and shadows
        setBackground(backgroundColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Optional: Draw shadow first if enabled
        if (hasShadow) {
            g2.setColor(new Color(0, 0, 0, 50)); // Semi-transparent black for shadow
            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, borderRadius, borderRadius); // Offset for shadow effect
        }

        // Draw the panel background with rounded corners
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), borderRadius, borderRadius);

        g2.dispose();
        super.paintComponent(g); // Paint children components
    }

    @Override
    protected void paintBorder(Graphics g) {
        // Do not paint default border
    }

    // --- Getters and Setters for custom properties ---
    public int getBorderRadius() {
        return borderRadius;
    }

    public void setBorderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        repaint();
    }

    public boolean hasShadow() {
        return hasShadow;
    }

    public void setHasShadow(boolean hasShadow) {
        this.hasShadow = hasShadow;
        repaint();
    }

    // Override setBackground to ensure it updates the internal color and repaints
    @Override
    public void setBackground(Color bg) {
        this.backgroundColor = bg;
        super.setBackground(bg);
        repaint();
    }
}
