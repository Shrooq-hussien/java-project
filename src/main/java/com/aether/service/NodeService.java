package com.aether.service;

import com.aether.model.Node;
import com.aether.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * NodeService.java
 * Manages CRUD operations and business logic related to Nodes.
 * Demonstrates encapsulation by managing the collection of nodes and providing methods
 * for interaction, and uses ArrayLists internally.
 */
public class NodeService {
    private Map<String, Node> nodes; // Stores nodes by their ID
    private User currentUser; // The currently logged-in user

    public NodeService() {
        this.nodes = new ConcurrentHashMap<>(); // Thread-safe map for potential future concurrency
    }

    /**
     * Sets the current user for this service instance.
     * This is crucial for multi-user data separation.
     * @param user The currently logged-in user.
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Adds a new node.
     * @param title The title of the node.
     * @param content The content of the node.
     * @return The created Node object.
     * @throws IllegalStateException if no user is logged in.
     */
    public Node createNode(String title, String content) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Node newNode = new Node(title, content, currentUser.getUserId());
        nodes.put(newNode.getId(), newNode);
        return newNode;
    }

    /**
     * Retrieves a node by its ID.
     * @param nodeId The ID of the node.
     * @return The Node object, or null if not found or not owned by current user.
     */
    public Node getNodeById(String nodeId) {
        Node node = nodes.get(nodeId);
        if (node != null && node.getUserId().equals(currentUser.getUserId())) {
            return node;
        }
        return null;
    }

    /**
     * Updates an existing node.
     * @param node The node object with updated fields.
     * @return true if the node was updated, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean updateNode(Node node) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        if (node != null && nodes.containsKey(node.getId()) && node.getUserId().equals(currentUser.getUserId())) {
            nodes.put(node.getId(), node); // Replace the old node with the updated one
            return true;
        }
        return false;
    }

    /**
     * Deletes a node by its ID.
     * @param nodeId The ID of the node to delete.
     * @return true if the node was deleted, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean deleteNode(String nodeId) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Node node = nodes.get(nodeId);
        if (node != null && node.getUserId().equals(currentUser.getUserId())) {
            nodes.remove(nodeId);
            cleanupReferencesToNode(nodeId);
            return true;
        }
        return false;
    }

    /**
     * Removes deleted node IDs from other nodes' link lists.
     */
    private void cleanupReferencesToNode(String deletedNodeId) {
        for (Node other : nodes.values()) {
            if (other.getLinkedNodeIds().contains(deletedNodeId)) {
                other.removeLinkedNode(deletedNodeId);
            }
        }
    }

    /**
     * Retrieves all nodes owned by the current user.
     * @return A list of all nodes.
     * @throws IllegalStateException if no user is logged in.
     */
    public List<Node> getAllNodes() {
        if (currentUser == null) {
            return Collections.emptyList();
        }
        return nodes.values().stream()
                .filter(node -> node.getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
    }

    /**
     * Searches for nodes based on a query string (title or content) and tags.
     * @param query The search query string (case-insensitive).
     * @param tags A list of tags to filter by (nodes must have ALL specified tags).
     * @return A list of matching nodes.
     * @throws IllegalStateException if no user is logged in.
     */
    public List<Node> searchNodes(String query, List<String> tags) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        String lowerCaseQuery = query != null ? query.toLowerCase() : "";
        List<String> lowerCaseTags = tags != null ? tags.stream().map(String::toLowerCase).collect(Collectors.toList()) : new ArrayList<>();

        return nodes.values().stream()
                .filter(node -> node.getUserId().equals(currentUser.getUserId()))
                .filter(node -> {
                    boolean matchesQuery = lowerCaseQuery.isEmpty() ||
                                           node.getTitle().toLowerCase().contains(lowerCaseQuery) ||
                                           node.getContent().toLowerCase().contains(lowerCaseQuery);

                    boolean matchesTags = lowerCaseTags.isEmpty() ||
                                          node.getTags().stream()
                                              .map(String::toLowerCase)
                                              .collect(Collectors.toList())
                                              .containsAll(lowerCaseTags);
                    return matchesQuery && matchesTags;
                })
                .collect(Collectors.toList());
    }

    /**
     * Links two nodes together.
     * @param sourceNodeId The ID of the source node.
     * @param targetNodeId The ID of the target node.
     * @return true if linking was successful, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean linkNodes(String sourceNodeId, String targetNodeId) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Node sourceNode = getNodeById(sourceNodeId);
        Node targetNode = getNodeById(targetNodeId);

        if (sourceNode != null && targetNode != null && !sourceNode.getId().equals(targetNode.getId())) {
            sourceNode.addLinkedNode(targetNode.getId());
            targetNode.addLinkedNode(sourceNode.getId()); // Bidirectional link
            updateNode(sourceNode);
            updateNode(targetNode);
            return true;
        }
        return false;
    }

    /**
     * Unlinks two nodes.
     * @param sourceNodeId The ID of the source node.
     * @param targetNodeId The ID of the target node.
     * @return true if unlinking was successful, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean unlinkNodes(String sourceNodeId, String targetNodeId) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Node sourceNode = getNodeById(sourceNodeId);
        Node targetNode = getNodeById(targetNodeId);

        if (sourceNode != null && targetNode != null) {
            sourceNode.removeLinkedNode(targetNode.getId());
            targetNode.removeLinkedNode(sourceNode.getId());
            updateNode(sourceNode);
            updateNode(targetNode);
            return true;
        }
        return false;
    }

    /**
     * Sets the internal map of nodes. Used primarily for loading data from persistence.
     * @param nodes The map of nodes to set.
     */
    public void setNodes(Map<String, Node> nodes) {
        this.nodes = new ConcurrentHashMap<>(nodes);
    }
}
