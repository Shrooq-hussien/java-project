package com.aether.app;

import com.aether.model.Collection;
import com.aether.model.Node;
import com.aether.service.CollectionService;
import com.aether.service.NodeService;
import com.aether.ui.ModernButton;
import com.aether.ui.ModernTextField;
import com.aether.util.AppConstants;
import com.aether.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Top toolbar: global search, quick create, and manual save.
 */
public class AppToolbarPanel extends JPanel {

    public static final String RESULT_NODE = "NODE:";
    public static final String RESULT_COLLECTION = "COLLECTION:";

    private final MainFrame mainFrame;
    private final NodeService nodeService;
    private final CollectionService collectionService;

    private ModernTextField globalSearchField;
    private JList<String> searchResultsList;
    private DefaultListModel<String> searchResultsModel;

    public AppToolbarPanel(MainFrame mainFrame, NodeService nodeService, CollectionService collectionService) {
        super(new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));
        this.mainFrame = mainFrame;
        this.nodeService = nodeService;
        this.collectionService = collectionService;
        setBackground(AppConstants.SURFACE_DARK);
        setBorder(new EmptyBorder(AppConstants.PADDING_SMALL, AppConstants.PADDING_MEDIUM, AppConstants.PADDING_SMALL, AppConstants.PADDING_MEDIUM));
        initUI();
    }

    private void initUI() {
        JPanel actions = UIHelper.createStyledPanel(AppConstants.SURFACE_DARK, new FlowLayout(FlowLayout.LEFT, AppConstants.PADDING_SMALL, 0));
        ModernButton newNodeBtn = new ModernButton("+ Node", AppConstants.ACCENT_BLUE, AppConstants.TEXT_LIGHT, AppConstants.ACCENT_BLUE.darker());
        ModernButton newCollectionBtn = new ModernButton("+ Collection", AppConstants.ACCENT_BLUE, AppConstants.TEXT_LIGHT, AppConstants.ACCENT_BLUE.darker());
        ModernButton saveBtn = new ModernButton("Save", AppConstants.SURFACE_DARK, AppConstants.TEXT_LIGHT, AppConstants.BORDER_GRAY);
        newNodeBtn.addActionListener(e -> mainFrame.openNewNodeEditor());
        newCollectionBtn.addActionListener(e -> mainFrame.openNewCollectionManager());
        saveBtn.addActionListener(e -> mainFrame.saveAllData(true));
        actions.add(newNodeBtn);
        actions.add(newCollectionBtn);
        actions.add(saveBtn);

        JPanel searchRow = UIHelper.createStyledPanel(AppConstants.SURFACE_DARK, new BorderLayout(AppConstants.PADDING_SMALL, 0));
        searchRow.add(UIHelper.createStyledLabel("Search:", AppConstants.FONT_BODY, AppConstants.TEXT_MUTED), BorderLayout.WEST);
        globalSearchField = new ModernTextField("", 28);
        searchRow.add(globalSearchField, BorderLayout.CENTER);

        searchResultsModel = new DefaultListModel<>();
        searchResultsList = new JList<>(searchResultsModel);
        searchResultsList.setVisibleRowCount(6);
        searchResultsList.setFont(AppConstants.FONT_BODY);
        searchResultsList.setBackground(AppConstants.BACKGROUND_DARK);
        searchResultsList.setForeground(AppConstants.TEXT_LIGHT);
        searchResultsList.setSelectionBackground(AppConstants.ACCENT_BLUE);
        searchResultsList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    openSelectedSearchResult();
                }
            }
        });
        searchResultsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && searchResultsList.getSelectedValue() != null) {
                // single-click preview could go here
            }
        });

        JScrollPane resultsScroll = new JScrollPane(searchResultsList);
        resultsScroll.setPreferredSize(new Dimension(400, 120));
        resultsScroll.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_GRAY));
        resultsScroll.getViewport().setBackground(AppConstants.BACKGROUND_DARK);

        JPanel searchColumn = UIHelper.createStyledPanel(AppConstants.SURFACE_DARK, new BorderLayout());
        searchColumn.add(searchRow, BorderLayout.NORTH);
        searchColumn.add(resultsScroll, BorderLayout.CENTER);

        ModernButton openBtn = new ModernButton("Open");
        openBtn.addActionListener(e -> openSelectedSearchResult());
        JPanel searchActions = UIHelper.createStyledPanel(AppConstants.SURFACE_DARK, new FlowLayout(FlowLayout.RIGHT, AppConstants.PADDING_SMALL, 0));
        searchActions.add(openBtn);
        searchColumn.add(searchActions, BorderLayout.SOUTH);

        add(actions, BorderLayout.WEST);
        add(searchColumn, BorderLayout.CENTER);

        globalSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                runGlobalSearch();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                runGlobalSearch();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                runGlobalSearch();
            }
        });
    }

    private void runGlobalSearch() {
        searchResultsModel.clear();
        String query = globalSearchField.getText().trim();
        if (query.isEmpty()) {
            return;
        }

        List<Node> nodes = nodeService.searchNodes(query, null);
        for (Node node : nodes) {
            searchResultsModel.addElement(RESULT_NODE + node.getId() + "|" + node.getTitle());
        }

        List<Collection> collections = collectionService.searchCollections(query);
        for (Collection collection : collections) {
            searchResultsModel.addElement(RESULT_COLLECTION + collection.getId() + "|" + collection.getName());
        }

        if (searchResultsModel.isEmpty()) {
            searchResultsModel.addElement("(no matches)");
        }
    }

    private void openSelectedSearchResult() {
        String selected = searchResultsList.getSelectedValue();
        if (selected == null || selected.startsWith("(")) {
            return;
        }
        if (selected.startsWith(RESULT_NODE)) {
            String payload = selected.substring(RESULT_NODE.length());
            String id = payload.split("\\|", 2)[0];
            Node node = nodeService.getNodeById(id);
            if (node != null) {
                mainFrame.openNodeEditor(node);
            }
        } else if (selected.startsWith(RESULT_COLLECTION)) {
            String payload = selected.substring(RESULT_COLLECTION.length());
            String id = payload.split("\\|", 2)[0];
            Collection collection = collectionService.getCollectionById(id);
            if (collection != null) {
                mainFrame.openCollectionManager(collection);
            }
        }
    }

    public void clearSearch() {
        globalSearchField.setText("");
        searchResultsModel.clear();
    }
}
