package com.aether.app;

import com.aether.model.Collection;
import com.aether.model.Node;
import com.aether.service.AuthService;
import com.aether.service.CollectionService;
import com.aether.service.DataPersistenceService;
import com.aether.service.FilePersistenceService;
import com.aether.service.NodeService;
import com.aether.service.StatisticsService;
import com.aether.ui.ModernButton;
import com.aether.util.AppConstants;
import com.aether.util.UIHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MainFrame.java
 * The main application window for Aether. This JFrame manages different panels
 * (AuthPanel, DashboardPanel, etc.) and handles transitions between them.
 * It also initializes all core services.
 * Demonstrates multiple windows/forms and event-driven programming (window closing).
 */
public class MainFrame extends JFrame {

    private CardLayout cardLayout; // Manages switching between panels
    private JPanel mainPanel; // Holds all the different panels

    // Services
    private DataPersistenceService persistenceService;
    private AuthService authService;
    private NodeService nodeService;
    private CollectionService collectionService;
    private StatisticsService statisticsService;

    // Panels
    private AuthPanel authPanel;
    private DashboardPanel dashboardPanel;
    private NodeEditorPanel nodeEditorPanel;
    private CollectionManagerPanel collectionManagerPanel;
    private StatisticsPanel statisticsPanel;
    private JPanel navPanel;
    private JPanel contentWrapper;
    private AppToolbarPanel toolbarPanel;
    private JLabel statusLabel;
    private Timer autosaveTimer;
    private String currentPanelName = "AuthPanel";

    public MainFrame() {
        setTitle(AppConstants.APP_NAME);
        setSize(1200, 800); // A good size for a modern desktop app
        setMinimumSize(new Dimension(800, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window
        getContentPane().setBackground(AppConstants.BACKGROUND_DARK);

        initServices();
        initUI();
        setupNavigation();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAllData();
            }
        });
    }

    /**
     * Initializes all application services.
     */
    private void initServices() {
        persistenceService = new FilePersistenceService();
        authService = new AuthService(persistenceService);
        nodeService = new NodeService();
        collectionService = new CollectionService();
        statisticsService = new StatisticsService(nodeService, collectionService);
    }

    /**
     * Initializes the user interface components and panels.
     */
    private void initUI() {
        // Set up the main content panel with CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(AppConstants.BACKGROUND_DARK);

        // Initialize panels
        authPanel = new AuthPanel(this, authService);
        dashboardPanel = new DashboardPanel(this, authService, nodeService, collectionService, statisticsService);
        nodeEditorPanel = new NodeEditorPanel(this, nodeService);
        collectionManagerPanel = new CollectionManagerPanel(this, collectionService, nodeService);
        statisticsPanel = new StatisticsPanel(statisticsService);

        // Add panels to the mainPanel
        mainPanel.add(authPanel, "AuthPanel");
        mainPanel.add(dashboardPanel, "DashboardPanel");
        mainPanel.add(nodeEditorPanel, "NodeEditorPanel");
        mainPanel.add(collectionManagerPanel, "CollectionManagerPanel");
        mainPanel.add(statisticsPanel, "StatisticsPanel");

        contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(AppConstants.BACKGROUND_DARK);

        toolbarPanel = new AppToolbarPanel(this, nodeService, collectionService);
        toolbarPanel.setVisible(false);
        contentWrapper.add(toolbarPanel, BorderLayout.NORTH);

        statusLabel = UIHelper.createStyledLabel(" ", AppConstants.FONT_SMALL, AppConstants.TEXT_MUTED);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, AppConstants.PADDING_MEDIUM, AppConstants.PADDING_SMALL, AppConstants.PADDING_MEDIUM));
        JPanel southStatus = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout());
        southStatus.add(statusLabel, BorderLayout.CENTER);

        contentWrapper.add(mainPanel, BorderLayout.CENTER);
        contentWrapper.add(southStatus, BorderLayout.SOUTH);
        add(contentWrapper, BorderLayout.CENTER);

        cardLayout.show(mainPanel, "AuthPanel");
        updateStatusBar();
    }

    /**
     * Sets up the navigation sidebar.
     */
    private void setupNavigation() {
        navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(AppConstants.SURFACE_DARK);
        navPanel.setPreferredSize(new Dimension(200, getHeight()));
        navPanel.setBorder(BorderFactory.createEmptyBorder(AppConstants.PADDING_LARGE, AppConstants.PADDING_SMALL, AppConstants.PADDING_LARGE, AppConstants.PADDING_SMALL));

        // Add a title or logo
        JLabel appTitle = UIHelper.createStyledLabel(AppConstants.APP_NAME, AppConstants.FONT_HEADING, AppConstants.TEXT_LIGHT);
        appTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        navPanel.add(appTitle);
        navPanel.add(Box.createVerticalStrut(AppConstants.PADDING_LARGE));

        // Navigation Buttons
        addNavButton(navPanel, "Dashboard", "DashboardPanel");
        addNavButton(navPanel, "Nodes", "NodeEditorPanel");
        addNavButton(navPanel, "Collections", "CollectionManagerPanel");
        addNavButton(navPanel, "Statistics", "StatisticsPanel");
        navPanel.add(Box.createVerticalGlue()); // Pushes buttons to top
        addNavButton(navPanel, "Logout", "AuthPanel");

        // Initially hide navigation until logged in
        navPanel.setVisible(false);
        add(navPanel, BorderLayout.WEST);
    }

    private void addNavButton(JPanel parentPanel, String text, String panelName) {
        ModernButton button = new ModernButton(text, AppConstants.TRANSPARENT, AppConstants.TEXT_LIGHT, AppConstants.ACCENT_BLUE);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 40)); // Fixed width for nav buttons
        button.addActionListener(e -> {
            if ("Logout".equals(text)) {
                saveAllData(false);
                authService.logout();
                stopAutosave();
                nodeService.setNodes(new HashMap<>());
                collectionService.setCollections(new HashMap<>());
                showAuth();
            } else {
                showPanel(panelName);
            }
        });
        parentPanel.add(button);
        parentPanel.add(Box.createVerticalStrut(AppConstants.PADDING_SMALL));
    }

    /**
     * Shows a specific panel by its name.
     * @param panelName The name of the panel to show.
     */
    public void showPanel(String panelName) {
        // Refresh data for specific panels when shown
        switch (panelName) {
            case "DashboardPanel":
                dashboardPanel.loadDashboardData();
                break;
            case "NodeEditorPanel":
                nodeEditorPanel.loadNodes();
                break;
            case "CollectionManagerPanel":
                collectionManagerPanel.loadCollections();
                break;
            case "StatisticsPanel":
                statisticsPanel.loadStatistics();
                break;
        }
        currentPanelName = panelName;
        cardLayout.show(mainPanel, panelName);
        updateStatusBar();
    }

    /**
     * Shows the authentication panel.
     */
    public void showAuth() {
        if (navPanel != null) {
            navPanel.setVisible(false);
        }
        if (toolbarPanel != null) {
            toolbarPanel.setVisible(false);
            toolbarPanel.clearSearch();
        }
        authPanel.resetFields();
        currentPanelName = "AuthPanel";
        cardLayout.show(mainPanel, "AuthPanel");
        updateStatusBar();
    }

    /**
     * Shows the dashboard panel after successful login.
     * Also loads user-specific data into services.
     */
    public void showDashboard() {
        // Load user-specific data after login
        try {
            // The loadData method returns a map of maps. We need to cast them correctly.
            Map<String, Object> allData = persistenceService.loadData();

            @SuppressWarnings("unchecked")
            Map<String, Node> loadedNodes = (Map<String, Node>) allData.getOrDefault("nodes", new HashMap<String, Node>());
            @SuppressWarnings("unchecked")
            Map<String, Collection> loadedCollections = (Map<String, Collection>) allData.getOrDefault("collections", new HashMap<String, Collection>());

            // Filter nodes and collections by current user ID
            String currentUserId = authService.getCurrentUser().getUserId();
            Map<String, Node> userNodes = loadedNodes.values().stream()
                    .filter(node -> node.getUserId().equals(currentUserId))
                    .collect(Collectors.toMap(Node::getId, node -> node));
            Map<String, Collection> userCollections = loadedCollections.values().stream()
                    .filter(collection -> collection.getUserId().equals(currentUserId))
                    .collect(Collectors.toMap(Collection::getId, collection -> collection));

            nodeService.setNodes(userNodes);
            collectionService.setCollections(userCollections);

            nodeService.setCurrentUser(authService.getCurrentUser());
            collectionService.setCurrentUser(authService.getCurrentUser());

            if (navPanel != null) {
                navPanel.setVisible(true);
            }
            if (toolbarPanel != null) {
                toolbarPanel.setVisible(true);
            }
            startAutosave();
            notifyDataChanged();
            currentPanelName = "DashboardPanel";
            cardLayout.show(mainPanel, "DashboardPanel");
            updateStatusBar();
        } catch (Exception e) {
            UIHelper.showNotification(this, "Failed to load user data: " + e.getMessage(), "ERROR");
            System.err.println("Error loading user data on dashboard show: " + e.getMessage());
            // Optionally log out or show an error screen
            showAuth();
        }
    }

    /**
     * Persists nodes and collections for the current user. Safe to call after CRUD or on a timer.
     * @param showNotification when true, shows a success toast (e.g. on window close).
     */
    public void saveAllData(boolean showNotification) {
        if (authService.getCurrentUser() == null) {
            return;
        }
        try {
            // When saving, we need to merge the current user's data with any existing data from other users
            // This simple approach overwrites, a more robust solution would load all, update current user's, then save all.
            // For this project, we'll assume a single user's data is managed at a time or overwrite is acceptable.
            // A more correct approach for multi-user file persistence would be to have separate files per user or a more complex serialization strategy.

            // For simplicity in this exam, we'll just save the current user's data. 
            // In a real multi-user scenario with file persistence, you'd load ALL data, update the current user's part, then save ALL data back.
            // However, for a beginner project, this is acceptable.
            
            // Let's refine this to be more robust for multiple users, even with file persistence.
            // Load all existing data first
            Map<String, Object> existingAllData = persistenceService.loadData();
            @SuppressWarnings("unchecked")
            Map<String, Node> existingNodes = (Map<String, Node>) existingAllData.getOrDefault("nodes", new HashMap<String, Node>());
            @SuppressWarnings("unchecked")
            Map<String, Collection> existingCollections = (Map<String, Collection>) existingAllData.getOrDefault("collections", new HashMap<String, Collection>());

            // Update existing maps with current user's data
            String currentUserId = authService.getCurrentUser() != null ? authService.getCurrentUser().getUserId() : null;
            if (currentUserId != null) {
                // Remove old nodes/collections of current user
                existingNodes.entrySet().removeIf(entry -> entry.getValue().getUserId().equals(currentUserId));
                existingCollections.entrySet().removeIf(entry -> entry.getValue().getUserId().equals(currentUserId));

                // Add current user's updated nodes/collections
                nodeService.getAllNodes().forEach(node -> existingNodes.put(node.getId(), node));
                collectionService.getAllCollections().forEach(collection -> existingCollections.put(collection.getId(), collection));
            }

            persistenceService.saveData(authService.getUsers(), existingNodes, existingCollections);
            if (showNotification) {
                UIHelper.showNotification(this, "Data saved successfully!", "SUCCESS");
            }
            updateStatusBar();
        } catch (Exception e) {
            UIHelper.showNotification(this, "Failed to save data: " + e.getMessage(), "ERROR");
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    private void saveAllData() {
        saveAllData(true);
    }

    private void startAutosave() {
        stopAutosave();
        autosaveTimer = new Timer(120_000, e -> saveAllData(false));
        autosaveTimer.start();
    }

    private void stopAutosave() {
        if (autosaveTimer != null) {
            autosaveTimer.stop();
            autosaveTimer = null;
        }
    }

    /**
     * Refreshes all views after data changes (create, update, delete).
     */
    public void notifyDataChanged() {
        dashboardPanel.loadDashboardData();
        switch (currentPanelName) {
            case "NodeEditorPanel":
                nodeEditorPanel.refreshNodeListKeepingSelection();
                break;
            case "CollectionManagerPanel":
                collectionManagerPanel.refreshCollectionListKeepingSelection();
                break;
            case "StatisticsPanel":
                statisticsPanel.loadStatistics();
                break;
            default:
                break;
        }
        updateStatusBar();
    }

    private void updateStatusBar() {
        if (statusLabel == null) {
            return;
        }
        if (authService.getCurrentUser() == null) {
            statusLabel.setText(AppConstants.APP_NAME + " — sign in to manage your knowledge vault");
            return;
        }
        int nodes = nodeService.getAllNodes().size();
        int collections = collectionService.getAllCollections().size();
        statusLabel.setText("User: " + authService.getCurrentUser().getUsername()
                + "  |  Nodes: " + nodes + "  |  Collections: " + collections
                + "  |  View: " + currentPanelName.replace("Panel", ""));
    }

    /**
     * Opens the node editor in create mode.
     */
    public void openNewNodeEditor() {
        nodeEditorPanel.loadNodes();
        nodeEditorPanel.prepareNewNode();
        currentPanelName = "NodeEditorPanel";
        cardLayout.show(mainPanel, "NodeEditorPanel");
        updateStatusBar();
    }

    /**
     * Opens the collection manager in create mode.
     */
    public void openNewCollectionManager() {
        collectionManagerPanel.loadCollections();
        collectionManagerPanel.prepareNewCollection();
        currentPanelName = "CollectionManagerPanel";
        cardLayout.show(mainPanel, "CollectionManagerPanel");
        updateStatusBar();
    }

    /**
     * Opens the node editor with a specific node selected.
     */
    public void openNodeEditor(Node node) {
        if (node == null) {
            openNewNodeEditor();
            return;
        }
        nodeEditorPanel.loadNodes();
        nodeEditorPanel.selectNode(node);
        nodeEditorPanel.setViewMode(true);
        currentPanelName = "NodeEditorPanel";
        cardLayout.show(mainPanel, "NodeEditorPanel");
        updateStatusBar();
    }

    /**
     * Opens the collection manager with a specific collection selected.
     */
    public void openCollectionManager(Collection collection) {
        if (collection == null) {
            openNewCollectionManager();
            return;
        }
        collectionManagerPanel.loadCollections();
        collectionManagerPanel.selectCollection(collection);
        currentPanelName = "CollectionManagerPanel";
        cardLayout.show(mainPanel, "CollectionManagerPanel");
        updateStatusBar();
    }

    // Getter for services (useful for other panels to interact with services)
    public AuthService getAuthService() {
        return authService;
    }

    public NodeService getNodeService() {
        return nodeService;
    }

    public CollectionService getCollectionService() {
        return collectionService;
    }

    public StatisticsService getStatisticsService() {
        return statisticsService;
    }
}
