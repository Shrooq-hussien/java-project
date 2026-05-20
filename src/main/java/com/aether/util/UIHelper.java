package com.aether.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * UIHelper.java
 * Provides utility methods for common UI operations, styling, and animations.
 * This class centralizes UI logic to maintain consistency and simplify component creation.
 */
public class UIHelper {

    private UIHelper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Creates a styled JLabel with specified text and font.
     * @param text The text for the label.
     * @param font The font for the label.
     * @param color The color for the label.
     * @return A styled JLabel.
     */
    public static JLabel createStyledLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /**
     * Creates a JPanel with a specified background color and layout.
     * @param background The background color.
     * @param layout The layout manager for the panel.
     * @return A styled JPanel.
     */
    public static JPanel createStyledPanel(Color background, LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(background);
        return panel;
    }

    /**
     * Creates a JButton with specified text and action listener, applying modern styling.
     * This method demonstrates polymorphism by accepting any ActionListener.
     * @param text The text for the button.
     * @param listener The ActionListener for the button.
     * @return A styled JButton.
     */
    public static JButton createModernButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(AppConstants.FONT_BODY);
        button.setForeground(AppConstants.TEXT_LIGHT);
        button.setBackground(AppConstants.ACCENT_BLUE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect (simple color change for now, can be animated)
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(AppConstants.ACCENT_BLUE.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(AppConstants.ACCENT_BLUE);
            }
        });

        if (listener != null) {
            button.addActionListener(listener);
        }
        return button;
    }

    /**
     * Creates a JTextField with modern styling.
     * @param columns The number of columns for the text field.
     * @return A styled JTextField.
     */
    public static JTextField createModernTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(AppConstants.FONT_BODY);
        textField.setForeground(AppConstants.TEXT_LIGHT);
        textField.setBackground(AppConstants.SURFACE_DARK);
        textField.setCaretColor(AppConstants.TEXT_LIGHT);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        return textField;
    }

    /**
     * Creates a JPasswordField with modern styling.
     * @param columns The number of columns for the password field.
     * @return A styled JPasswordField.
     */
    public static JPasswordField createModernPasswordField(int columns) {
        JPasswordField passwordField = new JPasswordField(columns);
        passwordField.setFont(AppConstants.FONT_BODY);
        passwordField.setForeground(AppConstants.TEXT_LIGHT);
        passwordField.setBackground(AppConstants.SURFACE_DARK);
        passwordField.setCaretColor(AppConstants.TEXT_LIGHT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        return passwordField;
    }

    /**
     * Animates a panel to fade in or out.
     * @param panel The panel to animate.
     * @param fadeIn true to fade in, false to fade out.
     * @param duration The duration of the animation in milliseconds.
     * @param onComplete An optional Runnable to execute when the animation completes.
     */
    public static void animatePanelFade(JPanel panel, boolean fadeIn, int duration, Runnable onComplete) {
        Timer timer = new Timer(10, null);
        final float[] alpha = {fadeIn ? 0f : 1f};
        float targetAlpha = fadeIn ? 1f : 0f;
        float alphaStep = (1f / (duration / 10f)) * (fadeIn ? 1 : -1);

        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                alpha[0] += alphaStep;
                if ((fadeIn && alpha[0] > targetAlpha) || (!fadeIn && alpha[0] < targetAlpha)) {
                    alpha[0] = targetAlpha;
                    timer.stop();
                    if (onComplete != null) {
                        onComplete.run();
                    }
                }
                panel.setOpaque(false); // Ensure panel is not opaque for alpha to work
                panel.setBackground(new Color(panel.getBackground().getRed(), panel.getBackground().getGreen(), panel.getBackground().getBlue(), (int) (alpha[0] * 255)));
                panel.repaint();
            }
        });
        timer.start();
    }

    /**
     * Shows a transient notification message.
     * @param parent The parent component for the notification.
     * @param message The message to display.
     * @param type The type of message (e.g., "SUCCESS", "ERROR").
     */
    public static void showNotification(Component parent, String message, String type) {
        // This is a simplified notification. For a real app, you'd create a custom JWindow/JDialog.
        Color bgColor = AppConstants.SURFACE_DARK;
        Color textColor = AppConstants.TEXT_LIGHT;

        if ("SUCCESS".equals(type)) {
            bgColor = AppConstants.SUCCESS_GREEN;
        } else if ("ERROR".equals(type)) {
            bgColor = AppConstants.ERROR_RED;
        }

        JOptionPane pane = new JOptionPane(message, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = pane.createDialog(parent, AppConstants.APP_NAME + " Notification");
        dialog.setModal(false);
        dialog.setAlwaysOnTop(true);

        // Customizing the JOptionPane to match theme
        JPanel panel = (JPanel) pane.getComponent(0);
        panel.setBackground(bgColor);
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JLabel) {
                ((JLabel) comp).setForeground(textColor);
                ((JLabel) comp).setFont(AppConstants.FONT_BODY);
            }
        }

        dialog.setVisible(true);

        // Auto-hide after a few seconds
        Timer timer = new Timer(3000, e -> dialog.dispose());
        timer.setRepeats(false);
        timer.start();
    }
}
