package com.aether.service;

import com.aether.model.Collection;
import com.aether.model.Node;
import com.aether.model.User;
import com.aether.util.AppConstants;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * FilePersistenceService.java
 * Concrete implementation of DataPersistenceService using Java Serialization
 * to save and load application data to/from local files.
 * This class demonstrates file handling and the concrete implementation of an abstract interface.
 */
public class FilePersistenceService implements DataPersistenceService {

    @Override
    public void saveData(Map<String, User> users, Map<String, Node> nodes, Map<String, Collection> collections) throws Exception {
        // Save all data (nodes and collections) for the current user
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(AppConstants.DATA_FILE_PATH))) {
            oos.writeObject(nodes);
            oos.writeObject(collections);
            System.out.println("Application data saved successfully to " + AppConstants.DATA_FILE_PATH);
        } catch (IOException e) {
            System.err.println("Error saving application data: " + e.getMessage());
            throw new Exception("Failed to save application data.", e);
        }
    }

    @SuppressWarnings("unchecked") // Suppress unchecked cast warning for deserialization
    @Override
    public Map<String, Object> loadData() throws Exception {
        Map<String, Object> loadedData = new HashMap<>();
        File dataFile = new File(AppConstants.DATA_FILE_PATH);

        if (!dataFile.exists() || dataFile.length() == 0) {
            System.out.println("No existing application data file found or file is empty. Starting fresh.");
            loadedData.put("nodes", new HashMap<String, Node>());
            loadedData.put("collections", new HashMap<String, Collection>());
            return loadedData;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(AppConstants.DATA_FILE_PATH))) {
            Map<String, Node> nodes = (Map<String, Node>) ois.readObject();
            Map<String, Collection> collections = (Map<String, Collection>) ois.readObject();

            loadedData.put("nodes", nodes);
            loadedData.put("collections", collections);
            System.out.println("Application data loaded successfully from " + AppConstants.DATA_FILE_PATH);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading application data: " + e.getMessage());
            // If loading fails, return empty maps to prevent application crash
            loadedData.put("nodes", new HashMap<String, Node>());
            loadedData.put("collections", new HashMap<String, Collection>());
            throw new Exception("Failed to load application data. Data might be corrupted or incompatible.", e);
        }
        return loadedData;
    }

    @Override
    public void saveUsers(Map<String, User> users) throws Exception {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(AppConstants.USERS_FILE_PATH))) {
            oos.writeObject(users);
            System.out.println("User data saved successfully to " + AppConstants.USERS_FILE_PATH);
        } catch (IOException e) {
            System.err.println("Error saving user data: " + e.getMessage());
            throw new Exception("Failed to save user data.", e);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public Map<String, User> loadUsers() throws Exception {
        File usersFile = new File(AppConstants.USERS_FILE_PATH);

        if (!usersFile.exists() || usersFile.length() == 0) {
            System.out.println("No existing user data file found or file is empty. Starting fresh for users.");
            return new HashMap<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(AppConstants.USERS_FILE_PATH))) {
            Map<String, User> users = (Map<String, User>) ois.readObject();
            System.out.println("User data loaded successfully from " + AppConstants.USERS_FILE_PATH);
            return users;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading user data: " + e.getMessage());
            // If loading fails, return an empty map to prevent application crash
            throw new Exception("Failed to load user data. Data might be corrupted or incompatible.", e);
        }
    }
}
