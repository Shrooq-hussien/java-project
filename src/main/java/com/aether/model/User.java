package com.aether.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * User.java
 * Represents a user in the Aether application. Encapsulates user credentials.
 * Implements Serializable for file persistence.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L; // For serialization version control

    private String username;
    private String passwordHash; // Store password as a hash, not plain text
    private String userId; // Unique identifier for the user

    public User(String username, String passwordHash, String userId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.userId = userId;
    }

    // --- Getters ---
    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getUserId() {
        return userId;
    }

    // --- Setters (if needed, though for User, direct modification might be limited) ---
    public void setUsername(String username) {
        this.username = username;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // --- Object methods for comparison and debugging ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(username, user.username) &&
               Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, userId);
    }

    @Override
    public String toString() {
        return "User{" +
               "username='" + username + "'" +
               ", userId='" + userId + "'}";
    }
}
