package com.aether.service;

import com.aether.model.Collection;
import com.aether.model.Node;
import com.aether.model.User;

import java.util.Map;

/**
 * DataPersistenceService.java
 * Interface for handling the persistence (saving and loading) of application data.
 * This demonstrates Abstraction, as the UI and other services interact with this interface
 * without needing to know the underlying storage mechanism.
 */
public interface DataPersistenceService {

    /**
     * Saves all application data (users, nodes, collections) to persistent storage.
     * @param users Map of user IDs to User objects.
     * @param nodes Map of node IDs to Node objects.
     * @param collections Map of collection IDs to Collection objects.
     * @throws Exception if an error occurs during saving.
     */
    void saveData(Map<String, User> users, Map<String, Node> nodes, Map<String, Collection> collections) throws Exception;

    /**
     * Loads all application data from persistent storage.
     * @return A map containing lists of loaded users, nodes, and collections.
     *         The map keys could be "users", "nodes", "collections".
     * @throws Exception if an error occurs during loading.
     */
    Map<String, Object> loadData() throws Exception;

    /**
     * Saves only user data to persistent storage.
     * This is separate because user data might be loaded/saved independently for authentication.
     * @param users Map of user IDs to User objects.
     * @throws Exception if an error occurs during saving.
     */
    void saveUsers(Map<String, User> users) throws Exception;

    /**
     * Loads only user data from persistent storage.
     * @return Map of user IDs to User objects.
     * @throws Exception if an error occurs during loading.
     */
    Map<String, User> loadUsers() throws Exception;
}
