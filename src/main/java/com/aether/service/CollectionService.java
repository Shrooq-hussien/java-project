package com.aether.service;

import com.aether.model.Collection;
import com.aether.model.User;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * CollectionService.java
 * Manages CRUD operations and business logic related to Collections.
 * Demonstrates encapsulation by managing the collection of collections and providing methods
 * for interaction, and uses ArrayLists internally.
 */
public class CollectionService {
    private Map<String, Collection> collections; // Stores collections by their ID
    private User currentUser; // The currently logged-in user

    public CollectionService() {
        this.collections = new ConcurrentHashMap<>();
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
     * Creates a new collection.
     * @param name The name of the collection.
     * @param description The description of the collection.
     * @return The created Collection object.
     * @throws IllegalStateException if no user is logged in.
     */
    public Collection createCollection(String name, String description) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Collection newCollection = new Collection(name, description, currentUser.getUserId());
        collections.put(newCollection.getId(), newCollection);
        return newCollection;
    }

    /**
     * Retrieves a collection by its ID.
     * @param collectionId The ID of the collection.
     * @return The Collection object, or null if not found or not owned by current user.
     */
    public Collection getCollectionById(String collectionId) {
        Collection collection = collections.get(collectionId);
        if (collection != null && collection.getUserId().equals(currentUser.getUserId())) {
            return collection;
        }
        return null;
    }

    /**
     * Updates an existing collection.
     * @param collection The collection object with updated fields.
     * @return true if the collection was updated, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean updateCollection(Collection collection) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        if (collection != null && collections.containsKey(collection.getId()) && collection.getUserId().equals(currentUser.getUserId())) {
            collections.put(collection.getId(), collection);
            return true;
        }
        return false;
    }

    /**
     * Deletes a collection by its ID.
     * @param collectionId The ID of the collection to delete.
     * @return true if the collection was deleted, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean deleteCollection(String collectionId) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Collection collection = collections.get(collectionId);
        if (collection != null && collection.getUserId().equals(currentUser.getUserId())) {
            collections.remove(collectionId);
            return true;
        }
        return false;
    }

    /**
     * Retrieves all collections owned by the current user.
     * @return A list of all collections.
     * @throws IllegalStateException if no user is logged in.
     */
    public List<Collection> getAllCollections() {
        if (currentUser == null) {
            return Collections.emptyList();
        }
        return collections.values().stream()
                .filter(collection -> collection.getUserId().equals(currentUser.getUserId()))
                .collect(Collectors.toList());
    }

    /**
     * Searches for collections based on a query string (name or description).
     * @param query The search query string (case-insensitive).
     * @return A list of matching collections.
     * @throws IllegalStateException if no user is logged in.
     */
    public List<Collection> searchCollections(String query) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        String lowerCaseQuery = query != null ? query.toLowerCase() : "";

        return collections.values().stream()
                .filter(collection -> collection.getUserId().equals(currentUser.getUserId()))
                .filter(collection -> lowerCaseQuery.isEmpty() ||
                                       collection.getName().toLowerCase().contains(lowerCaseQuery) ||
                                       collection.getDescription().toLowerCase().contains(lowerCaseQuery))
                .collect(Collectors.toList());
    }

    /**
     * Adds a node to a collection.
     * @param collectionId The ID of the collection.
     * @param nodeId The ID of the node to add.
     * @return true if the node was added, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean addNodeToCollection(String collectionId, String nodeId) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Collection collection = getCollectionById(collectionId);
        if (collection != null) {
            collection.addNode(nodeId);
            return updateCollection(collection);
        }
        return false;
    }

    /**
     * Removes a node from a collection.
     * @param collectionId The ID of the collection.
     * @param nodeId The ID of the node to remove.
     * @return true if the node was removed, false otherwise.
     * @throws IllegalStateException if no user is logged in.
     */
    public boolean removeNodeFromCollection(String collectionId, String nodeId) {
        if (currentUser == null) {
            throw new IllegalStateException("No user logged in.");
        }
        Collection collection = getCollectionById(collectionId);
        if (collection != null) {
            collection.removeNode(nodeId);
            return updateCollection(collection);
        }
        return false;
    }

    /**
     * Removes a node from every collection owned by the current user.
     */
    public void removeNodeFromAllCollections(String nodeId) {
        if (currentUser == null) {
            return;
        }
        for (Collection collection : getAllCollections()) {
            if (collection.getNodeIds().contains(nodeId)) {
                collection.removeNode(nodeId);
                updateCollection(collection);
            }
        }
    }

    /**
     * Sets the internal map of collections. Used primarily for loading data from persistence.
     * @param collections The map of collections to set.
     */
    public void setCollections(Map<String, Collection> collections) {
        this.collections = new ConcurrentHashMap<>(collections);
    }
}
