package com.aether.ui;

import com.aether.util.AppConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * ModernTextField.java
 * A custom JTextField that extends the default JTextField to provide a modern, styled look.
 * Demonstrates Inheritance (extends JTextField) and Encapsulation (styling details are hidden).
 */
public class ModernTextField extends JTextField {

    private Color borderColor = AppConstants.BORDER_GRAY;
    private Color focusBorderColor = AppConstants.ACCENT_BLUE;
    private int borderRadius = AppConstants.BORDER_RADIUS / 2; // Slightly less rounded than buttons

    public ModernTextField(int columns) {
        super(columns);
        initStyle();
    }

    public ModernTextField(String text, int columns) {
        super(text, columns);
        initStyle();
    }

    private void initStyle() {
        setFont(AppConstants.FONT_BODY);
        setForeground(AppConstants.TEXT_LIGHT);
        setBackground(AppConstants.SURFACE_DARK);
        setCaretColor(AppConstants.TEXT_LIGHT);
        setOpaque(false); // Ensure custom painting works
        setBorder(new EmptyBorder(5, 10, 5, 10)); // Internal padding

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint(); // Repaint to show focus border
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint(); // Repaint to hide focus border
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Paint background with rounded corners
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), borderRadius, borderRadius);

        super.paintComponent(g2); // Paint the text
        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (hasFocus()) {
            g2.setColor(focusBorderColor);
        } else {
            g2.setColor(borderColor);
        }
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, borderRadius, borderRadius);

        g2.dispose();
    }

    // --- Getters and Setters for custom properties ---
    public Color getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public Color getFocusBorderColor() {
        return focusBorderColor;
    }

    public void setFocusBorderColor(Color focusBorderColor) {
        this.focusBorderColor = focusBorderColor;
        repaint();
    }

    public int getBorderRadius() {
        return borderRadius;
    }

    public void setBorderRadius(int borderRadius) {
        this.borderRadius = borderRadius;
        repaint();
    }
}
