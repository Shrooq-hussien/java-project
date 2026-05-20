package com.aether.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Node.java
 * Represents a single piece of knowledge or an idea in Aether.
 * Encapsulates its content, metadata, tags, and links to other nodes.
 * Implements Serializable for file persistence.
 */
public class Node implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id; // Unique identifier for the node
    private String title; // Title of the node
    private String content; // Main content/text of the node
    private LocalDateTime creationDate; // When the node was created
    private LocalDateTime lastModifiedDate; // When the node was last modified
    private List<String> tags; // List of tags associated with the node
    private List<String> linkedNodeIds; // IDs of other nodes linked to this one
    private String userId; // The ID of the user who owns this node

    public Node(String title, String content, String userId) {
        this.id = UUID.randomUUID().toString(); // Generate a unique ID
        this.title = title;
        this.content = content;
        this.creationDate = LocalDateTime.now();
        this.lastModifiedDate = LocalDateTime.now();
        this.tags = new ArrayList<>();
        this.linkedNodeIds = new ArrayList<>();
        this.userId = userId;
    }

    // --- Getters ---
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public LocalDateTime getLastModifiedDate() {
        return lastModifiedDate;
    }

    public List<String> getTags() {
        return new ArrayList<>(tags); // Return a copy to prevent external modification
    }

    public List<String> getLinkedNodeIds() {
        return new ArrayList<>(linkedNodeIds); // Return a copy
    }

    public String getUserId() {
        return userId;
    }

    // --- Setters ---
    public void setTitle(String title) {
        this.title = title;
        this.lastModifiedDate = LocalDateTime.now();
    }

    public void setContent(String content) {
        this.content = content;
        this.lastModifiedDate = LocalDateTime.now();
    }

    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty() && !tags.contains(tag.trim())) {
            this.tags.add(tag.trim());
            this.lastModifiedDate = LocalDateTime.now();
        }
    }

    public void removeTag(String tag) {
        if (tags.remove(tag)) {
            this.lastModifiedDate = LocalDateTime.now();
        }
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
        this.lastModifiedDate = LocalDateTime.now();
    }

    public void addLinkedNode(String nodeId) {
        if (nodeId != null && !nodeId.trim().isEmpty() && !linkedNodeIds.contains(nodeId.trim())) {
            this.linkedNodeIds.add(nodeId.trim());
            this.lastModifiedDate = LocalDateTime.now();
        }
    }

    public void removeLinkedNode(String nodeId) {
        if (linkedNodeIds.remove(nodeId)) {
            this.lastModifiedDate = LocalDateTime.now();
        }
    }

    public void setLinkedNodeIds(List<String> linkedNodeIds) {
        this.linkedNodeIds = new ArrayList<>(linkedNodeIds);
        this.lastModifiedDate = LocalDateTime.now();
    }

    // --- Object methods for comparison and debugging ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Node node = (Node) o;
        return Objects.equals(id, node.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Node{" +
               "id='" + id + "'" +
               ", title='" + title + "'" +
               ", creationDate=" + creationDate +
               ", lastModifiedDate=" + lastModifiedDate +
               ", tags=" + tags +
               ", linkedNodeIds=" + linkedNodeIds +
               ", userId='" + userId + "'" +
               "}";
    }
}
