package com.aether.app;

import com.aether.service.AuthService;
import com.aether.ui.ModernButton;
import com.aether.ui.ModernPanel;
import com.aether.ui.ModernPasswordField;
import com.aether.ui.ModernTextField;
import com.aether.util.AppConstants;
import com.aether.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * AuthPanel.java
 * This panel handles user login and registration. It interacts with the AuthService.
 * Demonstrates event-driven programming and uses custom UI components.
 */
public class AuthPanel extends ModernPanel {

    private MainFrame parentFrame;
    private AuthService authService;

    private ModernTextField usernameField;
    private ModernPasswordField passwordField;
    private ModernButton loginButton;
    private ModernButton registerButton;
    private JLabel messageLabel;

    public AuthPanel(MainFrame parentFrame, AuthService authService) {
        super(new GridBagLayout(), AppConstants.BACKGROUND_DARK, false);
        this.parentFrame = parentFrame;
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        // Set preferred size for better layout management
        setPreferredSize(new Dimension(400, 300));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = UIHelper.createStyledLabel(AppConstants.APP_NAME + " - Welcome", AppConstants.FONT_TITLE, AppConstants.TEXT_LIGHT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(titleLabel, gbc);

        // Username Label
        JLabel usernameLabel = UIHelper.createStyledLabel("Username:", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(usernameLabel, gbc);

        // Username Field
        usernameField = new ModernTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(usernameField, gbc);

        // Password Label
        JLabel passwordLabel = UIHelper.createStyledLabel("Password:", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT);
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(passwordLabel, gbc);

        // Password Field
        passwordField = new ModernPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(passwordField, gbc);

        // Message Label
        messageLabel = UIHelper.createStyledLabel("", AppConstants.FONT_SMALL, AppConstants.ERROR_RED);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(messageLabel, gbc);

        // Login Button
        loginButton = new ModernButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(loginButton, gbc);

        // Register Button
        registerButton = new ModernButton("Register", AppConstants.SURFACE_DARK, AppConstants.TEXT_LIGHT, AppConstants.BORDER_GRAY);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.WEST;
        add(registerButton, gbc);

        // Add action listeners
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRegister();
            }
        });
    }

    private void performLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (authService.login(username, password) != null) {
            messageLabel.setText("");
            UIHelper.showNotification(this, "Login successful!", "SUCCESS");
            parentFrame.showDashboard(); // Transition to dashboard
        } else {
            messageLabel.setForeground(AppConstants.ERROR_RED);
            messageLabel.setText("Invalid username or password.");
            UIHelper.showNotification(this, "Login failed.", "ERROR");
        }
    }

    private void performRegister() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            authService.register(username, password);
            messageLabel.setForeground(AppConstants.SUCCESS_GREEN);
            messageLabel.setText("Registration successful! Please log in.");
            UIHelper.showNotification(this, "Registration successful!", "SUCCESS");
        } catch (IllegalArgumentException e) {
            messageLabel.setForeground(AppConstants.ERROR_RED);
            messageLabel.setText(e.getMessage());
            UIHelper.showNotification(this, e.getMessage(), "ERROR");
        }
    }

    /**
     * Clears input fields and messages when the panel is shown.
     */
    public void resetFields() {
        usernameField.setText("");
        passwordField.setText("");
        messageLabel.setText("");
    }
}
