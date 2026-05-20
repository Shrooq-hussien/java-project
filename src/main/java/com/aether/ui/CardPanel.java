package com.aether.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * CardPanel.java
 * A specialized ModernPanel designed to look like a card, with rounded corners and an optional shadow.
 * It includes subtle hover effects.
 * Demonstrates Inheritance (extends ModernPanel) and Polymorphism (through MouseListener).
 */
public class CardPanel extends ModernPanel {

    private Color defaultBackgroundColor;
    private Color hoverBackgroundColor;

    public CardPanel(LayoutManager layout, Color bgColor, boolean hasShadow) {
        super(layout, bgColor, hasShadow);
        this.defaultBackgroundColor = bgColor;
        this.hoverBackgroundColor = new Color(Math.min(255, bgColor.getRed() + 10),
                                              Math.min(255, bgColor.getGreen() + 10),
                                              Math.min(255, bgColor.getBlue() + 10));
        initHoverEffect();
    }

    private void initHoverEffect() {
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverBackgroundColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(defaultBackgroundColor);
            }
        });
    }

    // Override setBackground to also update defaultBackgroundColor for consistency
    @Override
    public void setBackground(Color bg) {
        super.setBackground(bg);
        if (defaultBackgroundColor != null) { // Avoid NPE during initial construction
            this.defaultBackgroundColor = bg;
            this.hoverBackgroundColor = new Color(Math.min(255, bg.getRed() + 10),
                                                  Math.min(255, bg.getGreen() + 10),
                                                  Math.min(255, bg.getBlue() + 10));
        }
    }
}
