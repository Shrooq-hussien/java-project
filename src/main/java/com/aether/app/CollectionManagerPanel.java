package com.aether.app;

import com.aether.model.Collection;
import com.aether.model.Node;
import com.aether.service.CollectionService;
import com.aether.service.NodeService;
import com.aether.ui.ModernButton;
import com.aether.ui.ModernPanel;
import com.aether.ui.ModernTextField;
import com.aether.util.AppConstants;
import com.aether.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

import java.util.List;


/**
 * CollectionManagerPanel.java
 * This panel allows users to create, view, edit, and delete Collections.
 * It also allows adding/removing Nodes from Collections.
 * Demonstrates CRUD operations and dynamic UI updates.
 */
public class CollectionManagerPanel extends ModernPanel {

    private MainFrame parentFrame;
    private CollectionService collectionService;
    private NodeService nodeService;

    private ModernTextField collectionIdField;
    private ModernTextField nameField;
    private JTextArea descriptionArea;

    private ModernButton saveButton;
    private ModernButton deleteButton;
    private ModernButton newButton;
    private ModernButton searchButton;
    private ModernTextField searchField;
    private JList<Collection> collectionList;
    private DefaultListModel<Collection> collectionListModel;

    private JList<Node> nodesInCollectionList; // Nodes currently in the selected collection
    private DefaultListModel<Node> nodesInCollectionListModel;
    private JList<Node> availableNodesList; // Nodes available to be added
    private DefaultListModel<Node> availableNodesListModel;
    private ModernButton addNodeButton;
    private ModernButton removeNodeButton;

    private Collection currentCollection; // The collection currently being edited

    public CollectionManagerPanel(MainFrame parentFrame, CollectionService collectionService, NodeService nodeService) {
        super(new BorderLayout(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE), AppConstants.BACKGROUND_DARK, false);
        this.parentFrame = parentFrame;
        this.collectionService = collectionService;
        this.nodeService = nodeService;
        initUI();
    }

    private void initUI() {
        setBorder(new EmptyBorder(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE));

        // --- Left Panel: Collection List and Search ---
        JPanel leftPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));
        leftPanel.setPreferredSize(new Dimension(300, 0));

        // Search Bar
        JPanel searchBarPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout());
        searchField = new ModernTextField("", 15);
        searchBarPanel.add(searchField, BorderLayout.CENTER);
        searchButton = new ModernButton("Search");
        searchBarPanel.add(searchButton, BorderLayout.EAST);
        leftPanel.add(searchBarPanel, BorderLayout.NORTH);

        // Collection List
        collectionListModel = new DefaultListModel<>();
        collectionList = new JList<>(collectionListModel);
        collectionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        collectionList.setFont(AppConstants.FONT_BODY);
        collectionList.setForeground(AppConstants.TEXT_LIGHT);
        collectionList.setBackground(AppConstants.SURFACE_DARK);
        collectionList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Collection) {
                    Collection collection = (Collection) value;
                    label.setText(collection.getName());
                }
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                if (isSelected) {
                    label.setBackground(AppConstants.ACCENT_BLUE);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(AppConstants.SURFACE_DARK);
                    label.setForeground(AppConstants.TEXT_LIGHT);
                }
                return label;
            }
        });
        JScrollPane collectionListScrollPane = new JScrollPane(collectionList);
        collectionListScrollPane.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_GRAY));
        collectionListScrollPane.getViewport().setBackground(AppConstants.SURFACE_DARK);
        leftPanel.add(collectionListScrollPane, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);

        // --- Center Panel: Collection Details and Node Management ---
        JPanel centerPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));

        // Form Panel
        ModernPanel formPanel = new ModernPanel(new GridBagLayout(), AppConstants.SURFACE_DARK, true);
        formPanel.setBorder(new EmptyBorder(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        formPanel.add(UIHelper.createStyledLabel("Collection ID:", AppConstants.FONT_BODY, AppConstants.TEXT_MUTED), CollectionManagerPanel.gbc(0, row, GridBagConstraints.WEST));
        collectionIdField = new ModernTextField(20);
        collectionIdField.setEditable(false);
        formPanel.add(collectionIdField, CollectionManagerPanel.gbc(1, row++));

        formPanel.add(UIHelper.createStyledLabel("Name:", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), CollectionManagerPanel.gbc(0, row, GridBagConstraints.WEST));
        nameField = new ModernTextField(20);
        formPanel.add(nameField, CollectionManagerPanel.gbc(1, row++));

        formPanel.add(UIHelper.createStyledLabel("Description:", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), CollectionManagerPanel.gbc(0, row, GridBagConstraints.NORTHWEST));
        descriptionArea = new JTextArea(5, 30);
        descriptionArea.setFont(AppConstants.FONT_BODY);
        descriptionArea.setForeground(AppConstants.TEXT_LIGHT);
        descriptionArea.setBackground(AppConstants.SURFACE_DARK);
        descriptionArea.setCaretColor(AppConstants.TEXT_LIGHT);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScrollPane = new JScrollPane(descriptionArea);
        descriptionScrollPane.setBorder(BorderFactory.createEmptyBorder());
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weighty = 0.5; // Allow content area to expand vertically
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(descriptionScrollPane, gbc);
        gbc.weighty = 0; // Reset weighty

        centerPanel.add(formPanel, BorderLayout.NORTH);

        // Node Management Section
        JPanel nodeManagementPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));
        nodeManagementPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(AppConstants.BORDER_GRAY),
                "Manage Nodes in Collection", 0, 0, AppConstants.FONT_SUBHEADING, AppConstants.TEXT_LIGHT));

        JSplitPane nodeSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        nodeSplitPane.setDividerSize(AppConstants.PADDING_SMALL);
        nodeSplitPane.setOpaque(false);
        nodeSplitPane.setBackground(AppConstants.BACKGROUND_DARK);

        // Nodes in Collection List
        JPanel nodesInCollectionSection = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout());
        nodesInCollectionSection.add(UIHelper.createStyledLabel("Nodes in this Collection", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), BorderLayout.NORTH);
        nodesInCollectionListModel = new DefaultListModel<>();
        nodesInCollectionList = new JList<>(nodesInCollectionListModel);
        nodesInCollectionList.setFont(AppConstants.FONT_BODY);
        nodesInCollectionList.setForeground(AppConstants.TEXT_LIGHT);
        nodesInCollectionList.setBackground(AppConstants.SURFACE_DARK);
        nodesInCollectionList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Node) {
                    Node node = (Node) value;
                    label.setText(node.getTitle());
                }
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                if (isSelected) {
                    label.setBackground(AppConstants.ACCENT_BLUE);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(AppConstants.SURFACE_DARK);
                    label.setForeground(AppConstants.TEXT_LIGHT);
                }
                return label;
            }
        });
        JScrollPane nodesInCollectionScrollPane = new JScrollPane(nodesInCollectionList);
        nodesInCollectionScrollPane.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_GRAY));
        nodesInCollectionScrollPane.getViewport().setBackground(AppConstants.SURFACE_DARK);
        nodesInCollectionSection.add(nodesInCollectionScrollPane, BorderLayout.CENTER);

        // Add/Remove Buttons
        JPanel transferButtonsPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new GridLayout(2, 1, 0, AppConstants.PADDING_SMALL));
        addNodeButton = new ModernButton("Add >>");
        removeNodeButton = new ModernButton("<< Remove");
        transferButtonsPanel.add(addNodeButton);
        transferButtonsPanel.add(removeNodeButton);
        JPanel centerTransferPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new GridBagLayout());
        centerTransferPanel.add(transferButtonsPanel);

        // Available Nodes List
        JPanel availableNodesSection = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout());
        availableNodesSection.add(UIHelper.createStyledLabel("Available Nodes", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), BorderLayout.NORTH);
        availableNodesListModel = new DefaultListModel<>();
        availableNodesList = new JList<>(availableNodesListModel);
        availableNodesList.setFont(AppConstants.FONT_BODY);
        availableNodesList.setForeground(AppConstants.TEXT_LIGHT);
        availableNodesList.setBackground(AppConstants.SURFACE_DARK);
        availableNodesList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Node) {
                    Node node = (Node) value;
                    label.setText(node.getTitle());
                }
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                if (isSelected) {
                    label.setBackground(AppConstants.ACCENT_BLUE);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(AppConstants.SURFACE_DARK);
                    label.setForeground(AppConstants.TEXT_LIGHT);
                }
                return label;
            }
        });
        JScrollPane availableNodesScrollPane = new JScrollPane(availableNodesList);
        availableNodesScrollPane.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_GRAY));
        availableNodesScrollPane.getViewport().setBackground(AppConstants.SURFACE_DARK);
        availableNodesSection.add(availableNodesScrollPane, BorderLayout.CENTER);

        nodeSplitPane.setLeftComponent(nodesInCollectionSection);
        nodeSplitPane.setRightComponent(availableNodesSection);
        nodeSplitPane.setResizeWeight(0.5);

        JPanel listsRow = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout(AppConstants.PADDING_SMALL, 0));
        listsRow.add(nodeSplitPane, BorderLayout.CENTER);
        listsRow.add(centerTransferPanel, BorderLayout.EAST);
        nodeManagementPanel.add(listsRow, BorderLayout.CENTER);

        centerPanel.add(nodeManagementPanel, BorderLayout.CENTER);

        // Action Buttons for Collection
        JPanel buttonPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new FlowLayout(FlowLayout.RIGHT, AppConstants.PADDING_SMALL, 0));
        newButton = new ModernButton("New Collection");
        saveButton = new ModernButton("Save Collection");
        deleteButton = new ModernButton("Delete Collection", AppConstants.ERROR_RED, AppConstants.TEXT_LIGHT, AppConstants.ERROR_RED.darker());

        buttonPanel.add(newButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(deleteButton);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // --- Event Listeners ---
        collectionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && collectionList.getSelectedValue() != null) {
                displayCollectionDetails(collectionList.getSelectedValue());
            }
        });

        newButton.addActionListener(e -> prepareNewCollection());
        saveButton.addActionListener(e -> saveCollection());
        deleteButton.addActionListener(e -> deleteCollection());
        searchButton.addActionListener(e -> searchCollections());
        addNodeButton.addActionListener(e -> addNodeToCurrentCollection());
        removeNodeButton.addActionListener(e -> removeNodeFromCurrentCollection());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchCollections();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchCollections();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchCollections();
            }
        });

        nodesInCollectionList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() >= 2 && nodesInCollectionList.getSelectedValue() != null) {
                    parentFrame.openNodeEditor(nodesInCollectionList.getSelectedValue());
                }
            }
        });

        availableNodesList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() >= 2 && availableNodesList.getSelectedValue() != null) {
                    parentFrame.openNodeEditor(availableNodesList.getSelectedValue());
                }
            }
        });
    }

    // Helper for GridBagConstraints
    private static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL);
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        return gbc;
    }

    private static GridBagConstraints gbc(int x, int y, int anchor) {
        GridBagConstraints gbc = gbc(x, y);
        gbc.anchor = anchor;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        return gbc;
    }

    /**
     * Loads all collections for the current user and populates the list.
     */
    public void loadCollections() {
        collectionListModel.clear();
        List<Collection> allCollections = collectionService.getAllCollections();
        for (Collection collection : allCollections) {
            collectionListModel.addElement(collection);
        }
        clearForm();
    }

    /**
     * Displays the details of a selected collection in the form fields.
     * @param collection The Collection object to display.
     */
    private void displayCollectionDetails(Collection collection) {
        if (collection == null) {
            clearForm();
            return;
        }
        currentCollection = collection;
        collectionIdField.setText(collection.getId());
        nameField.setText(collection.getName());
        descriptionArea.setText(collection.getDescription());
        deleteButton.setEnabled(true);
        populateNodeLists();
    }

    /**
     * Opens blank create form.
     */
    public void prepareNewCollection() {
        clearForm();
    }

    /**
     * Reloads collection list while keeping selection when possible.
     */
    public void refreshCollectionListKeepingSelection() {
        String keepId = currentCollection != null ? currentCollection.getId() : null;
        String query = searchField.getText().trim();
        collectionListModel.clear();
        List<Collection> collections = query.isEmpty()
                ? collectionService.getAllCollections()
                : collectionService.searchCollections(query);
        for (Collection collection : collections) {
            collectionListModel.addElement(collection);
        }
        if (keepId != null) {
            for (int i = 0; i < collectionListModel.size(); i++) {
                if (collectionListModel.get(i).getId().equals(keepId)) {
                    collectionList.setSelectedIndex(i);
                    displayCollectionDetails(collectionListModel.get(i));
                    return;
                }
            }
        }
    }

    /**
     * Clears all form fields and resets the current collection.
     */
    public void clearForm() {
        currentCollection = null;
        collectionIdField.setText("New Collection (ID will be generated)");
        nameField.setText("");
        descriptionArea.setText("");
        deleteButton.setEnabled(false);
        collectionList.clearSelection();
        nodesInCollectionListModel.clear();
        availableNodesListModel.clear();
    }

    /**
     * Saves a new collection or updates an existing one.
     */
    private void saveCollection() {
        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (name.isEmpty()) {
            UIHelper.showNotification(this, "Collection name cannot be empty.", "ERROR");
            return;
        }

        Collection saved;
        if (currentCollection == null) {
            saved = collectionService.createCollection(name, description);
            UIHelper.showNotification(this, "Collection \"" + saved.getName() + "\" created successfully!", "SUCCESS");
        } else {
            currentCollection.setName(name);
            currentCollection.setDescription(description);
            collectionService.updateCollection(currentCollection);
            saved = currentCollection;
            UIHelper.showNotification(this, "Collection \"" + saved.getName() + "\" updated successfully!", "SUCCESS");
        }
        refreshCollectionListKeepingSelection();
        selectCollection(saved);
        parentFrame.saveAllData(false);
        parentFrame.notifyDataChanged();
    }

    /**
     * Deletes the currently selected collection.
     */
    private void deleteCollection() {
        if (currentCollection != null) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete collection \"" + currentCollection.getName() + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                collectionService.deleteCollection(currentCollection.getId());
                UIHelper.showNotification(this, "Collection \"" + currentCollection.getName() + "\" deleted.", "SUCCESS");
                refreshCollectionListKeepingSelection();
                clearForm();
                parentFrame.saveAllData(false);
                parentFrame.notifyDataChanged();
            }
        } else {
            UIHelper.showNotification(this, "No collection selected for deletion.", "ERROR");
        }
    }

    /**
     * Selects and displays a collection in the editor (e.g. from dashboard).
     */
    public void selectCollection(Collection collection) {
        if (collection == null) {
            return;
        }
        for (int i = 0; i < collectionListModel.size(); i++) {
            if (collectionListModel.get(i).getId().equals(collection.getId())) {
                collectionList.setSelectedIndex(i);
                displayCollectionDetails(collection);
                return;
            }
        }
        collectionListModel.addElement(collection);
        collectionList.setSelectedValue(collection, true);
        displayCollectionDetails(collection);
    }

    /**
     * Searches for collections based on the text in the search field.
     */
    private void searchCollections() {
        String query = searchField.getText().trim();
        collectionListModel.clear();
        List<Collection> results = collectionService.searchCollections(query);
        for (Collection collection : results) {
            collectionListModel.addElement(collection);
        }
        if (collectionList.getSelectedValue() == null) {
            clearForm();
        }
    }

    /**
     * Populates the lists of nodes in the current collection and available nodes.
     */
    private void populateNodeLists() {
        nodesInCollectionListModel.clear();
        availableNodesListModel.clear();

        if (currentCollection == null) {
            return;
        }

        List<Node> allNodes = nodeService.getAllNodes();
        List<String> nodeIdsInCollection = currentCollection.getNodeIds();

        for (Node node : allNodes) {
            if (nodeIdsInCollection.contains(node.getId())) {
                nodesInCollectionListModel.addElement(node);
            } else {
                availableNodesListModel.addElement(node);
            }
        }
    }

    /**
     * Adds selected nodes from the available list to the current collection.
     */
    private void addNodeToCurrentCollection() {
        if (currentCollection == null) {
            UIHelper.showNotification(this, "Please select a collection first.", "ERROR");
            return;
        }
        List<Node> selectedNodes = availableNodesList.getSelectedValuesList();
        if (selectedNodes.isEmpty()) {
            UIHelper.showNotification(this, "Please select nodes to add.", "ERROR");
            return;
        }

        for (Node node : selectedNodes) {
            collectionService.addNodeToCollection(currentCollection.getId(), node.getId());
        }
        UIHelper.showNotification(this, selectedNodes.size() + " node(s) added to collection.", "SUCCESS");
        populateNodeLists();
        parentFrame.saveAllData(false);
        parentFrame.notifyDataChanged();
    }

    /**
     * Removes selected nodes from the current collection.
     */
    private void removeNodeFromCurrentCollection() {
        if (currentCollection == null) {
            UIHelper.showNotification(this, "Please select a collection first.", "ERROR");
            return;
        }
        List<Node> selectedNodes = nodesInCollectionList.getSelectedValuesList();
        if (selectedNodes.isEmpty()) {
            UIHelper.showNotification(this, "Please select nodes to remove.", "ERROR");
            return;
        }

        for (Node node : selectedNodes) {
            collectionService.removeNodeFromCollection(currentCollection.getId(), node.getId());
        }
        UIHelper.showNotification(this, selectedNodes.size() + " node(s) removed from collection.", "SUCCESS");
        populateNodeLists();
        parentFrame.saveAllData(false);
        parentFrame.notifyDataChanged();
    }
}
