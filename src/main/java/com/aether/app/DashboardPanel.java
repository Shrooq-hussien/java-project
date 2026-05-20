package com.aether.app;

import com.aether.model.Collection;
import com.aether.model.Node;
import com.aether.service.AuthService;
import com.aether.service.CollectionService;
import com.aether.service.NodeService;
import com.aether.service.StatisticsService;
import com.aether.ui.CardPanel;
import com.aether.ui.ModernButton;
import com.aether.ui.ModernPanel;
import com.aether.util.AppConstants;
import com.aether.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DashboardPanel.java
 * Displays a personalized dashboard for the logged-in user, showing recent nodes, collections, and statistics summaries.
 * Demonstrates dynamic UI updates and integration with various services.
 */
public class DashboardPanel extends ModernPanel {

    private MainFrame parentFrame;
    private AuthService authService;
    private NodeService nodeService;
    private CollectionService collectionService;
    private StatisticsService statisticsService;

    private JLabel welcomeLabel;
    private JLabel totalNodesLabel;
    private JLabel totalCollectionsLabel;
    private JPanel recentNodesPanel;
    private JPanel recentCollectionsPanel;
    private com.aether.ui.ModernButton addNodeButton;
    private com.aether.ui.ModernButton addCollectionButton;

    public DashboardPanel(MainFrame parentFrame, AuthService authService, NodeService nodeService, CollectionService collectionService, StatisticsService statisticsService) {
        super(new BorderLayout(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE), AppConstants.BACKGROUND_DARK, false);
        this.parentFrame = parentFrame;
        this.authService = authService;
        this.nodeService = nodeService;
        this.collectionService = collectionService;
        this.statisticsService = statisticsService;
        initUI();
    }

    private void initUI() {
        setBorder(new EmptyBorder(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE));

        // North: Welcome message and overall stats
        JPanel headerPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new GridLayout(3, 1));
        welcomeLabel = UIHelper.createStyledLabel("", AppConstants.FONT_HEADING, AppConstants.TEXT_LIGHT);
        headerPanel.add(welcomeLabel);

        JPanel statsSummaryPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new FlowLayout(FlowLayout.LEFT, AppConstants.PADDING_MEDIUM, 0));
        totalNodesLabel = UIHelper.createStyledLabel("Total Nodes: 0", AppConstants.FONT_BODY, AppConstants.TEXT_MUTED);
        totalCollectionsLabel = UIHelper.createStyledLabel("Total Collections: 0", AppConstants.FONT_BODY, AppConstants.TEXT_MUTED);
        statsSummaryPanel.add(totalNodesLabel);
        statsSummaryPanel.add(Box.createHorizontalStrut(AppConstants.PADDING_LARGE));
        statsSummaryPanel.add(totalCollectionsLabel);
        headerPanel.add(statsSummaryPanel);

        // Action Buttons Panel
        JPanel actionButtonsPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new FlowLayout(FlowLayout.LEFT, AppConstants.PADDING_MEDIUM, 0));
        addNodeButton = new ModernButton("+ Add Node", AppConstants.ACCENT_BLUE, AppConstants.TEXT_LIGHT, AppConstants.ACCENT_BLUE.darker());
        addCollectionButton = new ModernButton("+ Add Collection", AppConstants.ACCENT_BLUE, AppConstants.TEXT_LIGHT, AppConstants.ACCENT_BLUE.darker());
        addNodeButton.addActionListener(e -> onAddNodeClicked());
        addCollectionButton.addActionListener(e -> onAddCollectionClicked());
        actionButtonsPanel.add(addNodeButton);
        actionButtonsPanel.add(addCollectionButton);
        headerPanel.add(actionButtonsPanel);

        add(headerPanel, BorderLayout.NORTH);

        // Center: Recent Nodes and Collections
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerSize(AppConstants.PADDING_SMALL);
        splitPane.setOpaque(false);
        splitPane.setBackground(AppConstants.BACKGROUND_DARK);

        // Recent Nodes Section
        JPanel recentNodesSection = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout());
        recentNodesSection.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, AppConstants.PADDING_MEDIUM));
        recentNodesSection.add(UIHelper.createStyledLabel("Recent Nodes", AppConstants.FONT_SUBHEADING, AppConstants.TEXT_LIGHT), BorderLayout.NORTH);
        recentNodesPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new GridLayout(0, 1, 0, AppConstants.PADDING_SMALL)); // 1 column, vertical spacing
        recentNodesPanel.setBorder(new EmptyBorder(AppConstants.PADDING_SMALL, 0, 0, 0));
        JScrollPane recentNodesScrollPane = new JScrollPane(recentNodesPanel);
        recentNodesScrollPane.setBorder(BorderFactory.createEmptyBorder());
        recentNodesScrollPane.getViewport().setBackground(AppConstants.BACKGROUND_DARK);
        recentNodesSection.add(recentNodesScrollPane, BorderLayout.CENTER);

        // Recent Collections Section
        JPanel recentCollectionsSection = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout());
        recentCollectionsSection.setBorder(BorderFactory.createEmptyBorder(0, AppConstants.PADDING_MEDIUM, 0, 0));
        recentCollectionsSection.add(UIHelper.createStyledLabel("Recent Collections", AppConstants.FONT_SUBHEADING, AppConstants.TEXT_LIGHT), BorderLayout.NORTH);
        recentCollectionsPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new GridLayout(0, 1, 0, AppConstants.PADDING_SMALL)); // 1 column, vertical spacing
        recentCollectionsPanel.setBorder(new EmptyBorder(AppConstants.PADDING_SMALL, 0, 0, 0));
        JScrollPane recentCollectionsScrollPane = new JScrollPane(recentCollectionsPanel);
        recentCollectionsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        recentCollectionsScrollPane.getViewport().setBackground(AppConstants.BACKGROUND_DARK);
        recentCollectionsSection.add(recentCollectionsScrollPane, BorderLayout.CENTER);

        splitPane.setLeftComponent(recentNodesSection);
        splitPane.setRightComponent(recentCollectionsSection);
        splitPane.setResizeWeight(0.5); // Equal distribution

        add(splitPane, BorderLayout.CENTER);
    }

    /**
     * Loads and displays data relevant to the dashboard for the current user.
     * This method is called after a successful login.
     */
    public void loadDashboardData() {
        if (authService.getCurrentUser() == null) {
            return; // Should not happen if called after login
        }

        welcomeLabel.setText("Welcome, " + authService.getCurrentUser().getUsername() + "!");

        // Update stats summary
        totalNodesLabel.setText("Total Nodes: " + statisticsService.getTotalNodes());
        totalCollectionsLabel.setText("Total Collections: " + statisticsService.getTotalCollections());

        // Populate recent nodes
        recentNodesPanel.removeAll();
        List<Node> recentNodes = statisticsService.getRecentNodes(5); // Get top 5 recent nodes
        if (recentNodes.isEmpty()) {
            recentNodesPanel.add(UIHelper.createStyledLabel("No recent nodes. Create one!", AppConstants.FONT_BODY, AppConstants.TEXT_MUTED));
        } else {
            for (Node node : recentNodes) {
                recentNodesPanel.add(createNodeCard(node));
            }
        }
        recentNodesPanel.revalidate();
        recentNodesPanel.repaint();

        // Populate recent collections
        recentCollectionsPanel.removeAll();
        List<Collection> recentCollections = statisticsService.getRecentCollections(5); // Get top 5 recent collections
        if (recentCollections.isEmpty()) {
            recentCollectionsPanel.add(UIHelper.createStyledLabel("No recent collections. Create one!", AppConstants.FONT_BODY, AppConstants.TEXT_MUTED));
        } else {
            for (Collection collection : recentCollections) {
                recentCollectionsPanel.add(createCollectionCard(collection));
            }
        }
        recentCollectionsPanel.revalidate();
        recentCollectionsPanel.repaint();
    }

    /**
     * Creates a visually appealing card for a Node.
     * @param node The Node object.
     * @return A JPanel representing the Node card.
     */
    private JPanel createNodeCard(Node node) {
        CardPanel card = new CardPanel(new BorderLayout(5, 5), AppConstants.SURFACE_DARK, true);
        card.setBorder(new EmptyBorder(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));

        JLabel title = UIHelper.createStyledLabel(node.getTitle(), AppConstants.FONT_SUBHEADING, AppConstants.TEXT_LIGHT);
        card.add(title, BorderLayout.NORTH);

        String content = node.getContent() != null ? node.getContent() : "";
        JLabel contentSnippet = UIHelper.createStyledLabel(
                content.length() > 100 ? content.substring(0, 97) + "..." : content,
                AppConstants.FONT_SMALL,
                AppConstants.TEXT_MUTED
        );
        card.add(contentSnippet, BorderLayout.CENTER);

        JLabel dateLabel = UIHelper.createStyledLabel(
                "Modified: " + node.getLastModifiedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                AppConstants.FONT_SMALL,
                AppConstants.TEXT_MUTED
        );
        card.add(dateLabel, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                parentFrame.openNodeEditor(node);
            }
        });

        return card;
    }

    /**
     * Creates a visually appealing card for a Collection.
     * @param collection The Collection object.
     * @return A JPanel representing the Collection card.
     */
    private JPanel createCollectionCard(Collection collection) {
        CardPanel card = new CardPanel(new BorderLayout(5, 5), AppConstants.SURFACE_DARK, true);
        card.setBorder(new EmptyBorder(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));

        JLabel name = UIHelper.createStyledLabel(collection.getName(), AppConstants.FONT_SUBHEADING, AppConstants.TEXT_LIGHT);
        card.add(name, BorderLayout.NORTH);

        String description = collection.getDescription() != null ? collection.getDescription() : "";
        JLabel descriptionSnippet = UIHelper.createStyledLabel(
                description.length() > 100 ? description.substring(0, 97) + "..." : description,
                AppConstants.FONT_SMALL,
                AppConstants.TEXT_MUTED
        );
        card.add(descriptionSnippet, BorderLayout.CENTER);

        JLabel nodeCountLabel = UIHelper.createStyledLabel(
                "Nodes: " + collection.getNodeIds().size(),
                AppConstants.FONT_SMALL,
                AppConstants.TEXT_MUTED
        );
        card.add(nodeCountLabel, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                parentFrame.openCollectionManager(collection);
            }
        });

        return card;
    }

    /**
     * Event handler for Add Node button.
     * Navigates to NodeEditorPanel to create a new node.
     */
    private void onAddNodeClicked() {
        parentFrame.openNewNodeEditor();
    }

    /**
     * Event handler for Add Collection button.
     */
    private void onAddCollectionClicked() {
        parentFrame.openNewCollectionManager();
    }
}
