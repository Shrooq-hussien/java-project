package com.aether.ui;

import com.aether.util.AppConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * ModernButton.java
 * A custom JButton that extends the default JButton to provide a modern, styled look.
 * Demonstrates Inheritance (extends JButton) and Encapsulation (styling details are hidden).
 */
public class ModernButton extends JButton {

    private Color backgroundColor = AppConstants.ACCENT_BLUE;
    private Color foregroundColor = AppConstants.TEXT_LIGHT;
    private Color hoverColor = AppConstants.ACCENT_BLUE.brighter();
    private int borderRadius = AppConstants.BORDER_RADIUS;

    public ModernButton(String text) {
        super(text);
        initStyle();
    }

    public ModernButton(String text, Color bgColor, Color fgColor, Color hColor) {
        super(text);
        this.backgroundColor = bgColor;
        this.foregroundColor = fgColor;
        this.hoverColor = hColor;
        initStyle();
    }

    private void initStyle() {
        setFont(AppConstants.FONT_BODY);
        setForeground(foregroundColor);
        setBackground(backgroundColor);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false); // We will paint the background ourselves
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); // Padding

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(backgroundColor);
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                setBackground(hoverColor.darker());
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                setBackground(getMousePosition() != null ? hoverColor : backgroundColor);
                repaint();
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

        super.paintComponent(g2); // Paint the text and icon
        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        // Do not paint default border
    }

    // --- Getters and Setters for custom properties ---
    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public Color getForegroundColor() {
        return foregroundColor;
    }

    public void setForegroundColor(Color foregroundColor) {
        this.foregroundColor = foregroundColor;
        repaint();
    }

    public Color getHoverColor() {
        return hoverColor;
    }

    public void setHoverColor(Color hoverColor) {
        this.hoverColor = hoverColor;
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
