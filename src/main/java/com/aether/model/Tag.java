package com.aether.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Tag.java
 * Represents a tag for categorizing Nodes. While currently a simple String, this class
 * allows for future expansion (e.g., adding a description, color, or usage count).
 * Implements Serializable for file persistence.
 */
public class Tag implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String userId; // The ID of the user who owns this tag

    public Tag(String name, String userId) {
        this.name = name;
        this.userId = userId;
    }

    // --- Getters ---
    public String getName() {
        return name;
    }

    public String getUserId() {
        return userId;
    }

    // --- Setters ---
    public void setName(String name) {
        this.name = name;
    }

    // --- Object methods for comparison and debugging ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return Objects.equals(name, tag.name) && Objects.equals(userId, tag.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, userId);
    }

    @Override
    public String toString() {
        return "Tag{" +
               "name='" + name + "'" +
               ", userId='" + userId + "'" +
               "}";
    }
}
