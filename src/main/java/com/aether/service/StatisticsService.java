package com.aether.service;

import com.aether.model.Collection;
import com.aether.model.Node;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * StatisticsService.java
 * Provides methods to calculate and retrieve various statistics about the user's nodes and collections.
 * This class demonstrates encapsulation by managing statistical calculations internally.
 */
public class StatisticsService {
    private NodeService nodeService;
    private CollectionService collectionService;

    public StatisticsService(NodeService nodeService, CollectionService collectionService) {
        this.nodeService = nodeService;
        this.collectionService = collectionService;
    }

    /**
     * Gets the total number of nodes for the current user.
     * @return The total count of nodes.
     */
    public int getTotalNodes() {
        return nodeService.getAllNodes().size();
    }

    /**
     * Gets the total number of collections for the current user.
     * @return The total count of collections.
     */
    public int getTotalCollections() {
        return collectionService.getAllCollections().size();
    }

    /**
     * Gets the most recent nodes (e.g., last 5 created or modified).
     * @param limit The maximum number of recent nodes to retrieve.
     * @return A list of recent nodes, sorted by last modified date.
     */
    public List<Node> getRecentNodes(int limit) {
        return nodeService.getAllNodes().stream()
                .sorted(Comparator.comparing(Node::getLastModifiedDate).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Gets the most recent collections (e.g., last 5 created or modified).
     * @param limit The maximum number of recent collections to retrieve.
     * @return A list of recent collections, sorted by last modified date.
     */
    public List<Collection> getRecentCollections(int limit) {
        return collectionService.getAllCollections().stream()
                .sorted(Comparator.comparing(Collection::getLastModifiedDate).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Gets a map of tag names to their usage count.
     * @return A map where keys are tag names and values are their counts.
     */
    public Map<String, Integer> getTagUsageCounts() {
        Map<String, Integer> tagCounts = new HashMap<>();
        nodeService.getAllNodes().forEach(node -> {
            node.getTags().forEach(tag -> {
                tagCounts.put(tag, tagCounts.getOrDefault(tag, 0) + 1);
            });
        });
        return tagCounts;
    }

    /**
     * Gets the most used tags.
     * @param limit The maximum number of most used tags to retrieve.
     * @return A list of tag names, sorted by usage count in descending order.
     */
    public List<String> getMostUsedTags(int limit) {
        return getTagUsageCounts().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Gets the number of nodes per collection.
     * @return A map where keys are collection names and values are the number of nodes in them.
     */
    public Map<String, Integer> getNodesPerCollection() {
        Map<String, Integer> nodesPerCollection = new HashMap<>();
        collectionService.getAllCollections().forEach(collection -> {
            nodesPerCollection.put(collection.getName(), collection.getNodeIds().size());
        });
        return nodesPerCollection;
    }
}
