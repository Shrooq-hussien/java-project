package com.aether.service;

import com.aether.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AuthService.java
 * Handles user authentication logic, including registration, login, and password hashing.
 * Demonstrates encapsulation by managing user data internally and providing controlled access.
 */
public class AuthService {
    private Map<String, User> users; // Stores users by userId
    private DataPersistenceService persistenceService;
    private User currentUser; // Currently logged-in user

    public AuthService(DataPersistenceService persistenceService) {
        this.persistenceService = persistenceService;
        this.users = new HashMap<>();
        loadUsers();
    }

    /**
     * Loads user data from persistence.
     */
    private void loadUsers() {
        try {
            users = persistenceService.loadUsers();
            if (users == null) {
                users = new HashMap<>();
            }
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
            users = new HashMap<>(); // Initialize empty if loading fails
        }
    }

    /**
     * Saves user data to persistence.
     */
    private void saveUsers() {
        try {
            persistenceService.saveUsers(users);
        } catch (Exception e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    /**
     * Registers a new user.
     * @param username The desired username.
     * @param password The desired password.
     * @return The newly registered User object if successful, null otherwise.
     * @throws IllegalArgumentException if username or password is invalid or username already exists.
     */
    public User register(String username, String password) throws IllegalArgumentException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (isUsernameTaken(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        String userId = UUID.randomUUID().toString();
        String hashedPassword = hashPassword(password);
        User newUser = new User(username, hashedPassword, userId);
        users.put(userId, newUser);
        saveUsers();
        return newUser;
    }

    /**
     * Authenticates a user.
     * @param username The username to authenticate.
     * @param password The password to authenticate.
     * @return The authenticated User object if successful, null otherwise.
     */
    public User login(String username, String password) {
        for (User user : users.values()) {
            if (user.getUsername().equals(username) && verifyPassword(password, user.getPasswordHash())) {
                currentUser = user;
                return user;
            }
        }
        return null; // Login failed
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        currentUser = null;
    }

    /**
     * Gets the currently logged-in user.
     * @return The current User, or null if no user is logged in.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Checks if a username is already taken.
     * @param username The username to check.
     * @return true if the username exists, false otherwise.
     */
    private boolean isUsernameTaken(String username) {
        return users.values().stream().anyMatch(user -> user.getUsername().equals(username));
    }

    /**
     * Hashes a plain text password using SHA-256.
     * @param password The plain text password.
     * @return The hashed password string.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append("0");
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found.", e);
        }
    }

    /**
     * Verifies a plain text password against a hashed password.
     * @param plainPassword The plain text password.
     * @param hashedPassword The hashed password to compare against.
     * @return true if passwords match, false otherwise.
     */
    private boolean verifyPassword(String plainPassword, String hashedPassword) {
        return hashPassword(plainPassword).equals(hashedPassword);
    }

    /**
     * Returns the internal map of users. Used for persistence.
     * @return A map of user IDs to User objects.
     */
    public Map<String, User> getUsers() {
        return users;
    }
}
