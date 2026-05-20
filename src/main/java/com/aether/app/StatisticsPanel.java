package com.aether.app;

import com.aether.service.StatisticsService;
import com.aether.ui.ModernPanel;
import com.aether.util.AppConstants;
import com.aether.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * StatisticsPanel.java
 * This panel displays various statistics about the user's nodes and collections.
 * It integrates with the StatisticsService to fetch data and presents it visually.
 */
public class StatisticsPanel extends ModernPanel {

    private StatisticsService statisticsService;

    private JLabel totalNodesLabel;
    private JLabel totalCollectionsLabel;
    private JTextArea tagUsageArea;
    private JTextArea nodesPerCollectionArea;

    public StatisticsPanel(StatisticsService statisticsService) {
        super(new BorderLayout(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE), AppConstants.BACKGROUND_DARK, false);
        this.statisticsService = statisticsService;
        initUI();
    }

    private void initUI() {
        setBorder(new EmptyBorder(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE));

        // Title
        JLabel titleLabel = UIHelper.createStyledLabel("Your Aether Statistics", AppConstants.FONT_TITLE, AppConstants.TEXT_LIGHT);
        add(titleLabel, BorderLayout.NORTH);

        // Main content panel for statistics
        JPanel statsContentPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new GridLayout(2, 2, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE));

        // Total Nodes Card
        statsContentPanel.add(createStatCard("Total Nodes", "0", totalNodesLabel = new JLabel()));

        // Total Collections Card
        statsContentPanel.add(createStatCard("Total Collections", "0", totalCollectionsLabel = new JLabel()));

        // Tag Usage Card
        statsContentPanel.add(createTextAreaStatCard("Tag Usage", tagUsageArea = new JTextArea()));

        // Nodes Per Collection Card
        statsContentPanel.add(createTextAreaStatCard("Nodes Per Collection", nodesPerCollectionArea = new JTextArea()));

        add(statsContentPanel, BorderLayout.CENTER);
    }

    /**
     * Creates a visually appealing card for a single statistic.
     * @param title The title of the statistic.
     * @param initialValue The initial value to display.
     * @param valueLabel The JLabel that will display the dynamic value.
     * @return A JPanel representing the statistic card.
     */
    private JPanel createStatCard(String title, String initialValue, JLabel valueLabel) {
        ModernPanel card = new ModernPanel(new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL), AppConstants.SURFACE_DARK, true);
        card.setBorder(new EmptyBorder(AppConstants.PADDING_MEDIUM, AppConstants.PADDING_MEDIUM, AppConstants.PADDING_MEDIUM, AppConstants.PADDING_MEDIUM));

        JLabel titleLabel = UIHelper.createStyledLabel(title, AppConstants.FONT_SUBHEADING, AppConstants.TEXT_MUTED);
        card.add(titleLabel, BorderLayout.NORTH);

        valueLabel.setText(initialValue);
        valueLabel.setFont(AppConstants.FONT_TITLE);
        valueLabel.setForeground(AppConstants.ACCENT_BLUE);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Creates a visually appealing card for a statistic that requires a JTextArea.
     * @param title The title of the statistic.
     * @param textArea The JTextArea to display the dynamic value.
     * @return A JPanel representing the statistic card.
     */
    private JPanel createTextAreaStatCard(String title, JTextArea textArea) {
        ModernPanel card = new ModernPanel(new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL), AppConstants.SURFACE_DARK, true);
        card.setBorder(new EmptyBorder(AppConstants.PADDING_MEDIUM, AppConstants.PADDING_MEDIUM, AppConstants.PADDING_MEDIUM, AppConstants.PADDING_MEDIUM));

        JLabel titleLabel = UIHelper.createStyledLabel(title, AppConstants.FONT_SUBHEADING, AppConstants.TEXT_MUTED);
        card.add(titleLabel, BorderLayout.NORTH);

        textArea.setEditable(false);
        textArea.setFont(AppConstants.FONT_BODY);
        textArea.setForeground(AppConstants.TEXT_LIGHT);
        textArea.setBackground(AppConstants.TRANSPARENT);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setBorder(BorderFactory.createEmptyBorder());
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AppConstants.TRANSPARENT);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    /**
     * Loads and displays all statistics for the current user.
     * This method should be called when the panel is made visible.
     */
    public void loadStatistics() {
        totalNodesLabel.setText(String.valueOf(statisticsService.getTotalNodes()));
        totalCollectionsLabel.setText(String.valueOf(statisticsService.getTotalCollections()));

        // Tag Usage
        Map<String, Integer> tagCounts = statisticsService.getTagUsageCounts();
        String tagUsageText = tagCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                .collect(Collectors.joining("\n"));
        tagUsageArea.setText(tagUsageText.isEmpty() ? "No tags used yet." : tagUsageText);

        // Nodes Per Collection
        Map<String, Integer> nodesPerCollection = statisticsService.getNodesPerCollection();
        String nodesPerCollectionText = nodesPerCollection.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .map(entry -> entry.getKey() + ": " + entry.getValue() + " nodes")
                .collect(Collectors.joining("\n"));
        nodesPerCollectionArea.setText(nodesPerCollectionText.isEmpty() ? "No collections with nodes yet." : nodesPerCollectionText);
    }
}
