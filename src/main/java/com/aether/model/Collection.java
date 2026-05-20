package com.aether.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Collection.java
 * Represents a curated group of Nodes in Aether.
 * Encapsulates its name, description, and the IDs of Nodes it contains.
 * Implements Serializable for file persistence.
 */
public class Collection implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id; // Unique identifier for the collection
    private String name; // Name of the collection
    private String description; // Description of the collection
    private LocalDateTime creationDate; // When the collection was created
    private LocalDateTime lastModifiedDate; // When the collection was last modified
    private List<String> nodeIds; // IDs of nodes belonging to this collection
    private String userId; // The ID of the user who owns this collection

    public Collection(String name, String description, String userId) {
        this.id = UUID.randomUUID().toString(); // Generate a unique ID
        this.name = name;
        this.description = description;
        this.creationDate = LocalDateTime.now();
        this.lastModifiedDate = LocalDateTime.now();
        this.nodeIds = new ArrayList<>();
        this.userId = userId;
    }

    // --- Getters ---
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public LocalDateTime getLastModifiedDate() {
        return lastModifiedDate;
    }

    public List<String> getNodeIds() {
        return new ArrayList<>(nodeIds); // Return a copy to prevent external modification
    }

    public String getUserId() {
        return userId;
    }

    // --- Setters ---
    public void setName(String name) {
        this.name = name;
        this.lastModifiedDate = LocalDateTime.now();
    }

    public void setDescription(String description) {
        this.description = description;
        this.lastModifiedDate = LocalDateTime.now();
    }

    public void addNode(String nodeId) {
        if (nodeId != null && !nodeId.trim().isEmpty() && !nodeIds.contains(nodeId.trim())) {
            this.nodeIds.add(nodeId.trim());
            this.lastModifiedDate = LocalDateTime.now();
        }
    }

    public void removeNode(String nodeId) {
        if (nodeIds.remove(nodeId)) {
            this.lastModifiedDate = LocalDateTime.now();
        }
    }

    public void setNodeIds(List<String> nodeIds) {
        this.nodeIds = new ArrayList<>(nodeIds);
        this.lastModifiedDate = LocalDateTime.now();
    }

    // --- Object methods for comparison and debugging ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Collection that = (Collection) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Collection{" +
               "id='" + id + "'" +
               ", name='" + name + "'" +
               ", description='" + description + "'" +
               ", creationDate=" + creationDate +
               ", lastModifiedDate=" + lastModifiedDate +
               ", nodeIds=" + nodeIds +
               ", userId='" + userId + "'" +
               "}";
    }
}
