package com.aether.app;

import com.aether.model.Node;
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
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * NodeEditorPanel.java
 * This panel allows users to create, view, edit, and delete Nodes.
 * It demonstrates CRUD operations and dynamic UI updates.
 */
public class NodeEditorPanel extends ModernPanel {

    private MainFrame parentFrame;
    private NodeService nodeService;

    private ModernTextField nodeIdField;
    private ModernTextField titleField;
    private JTextArea contentArea;
    private ModernTextField tagsField;
    private JList<String> linkedNodesList;
    private DefaultListModel<String> linkedNodesListModel;

    private ModernButton saveButton;
    private ModernButton deleteButton;
    private ModernButton newButton;
    private ModernButton editButton;
    private ModernButton addLinkButton;
    private ModernButton removeLinkButton;
    private boolean viewMode;
    private ModernButton searchButton;
    private ModernTextField searchField;
    private JList<Node> nodeList;
    private DefaultListModel<Node> nodeListModel;

    private Node currentNode; // The node currently being edited

    public NodeEditorPanel(MainFrame parentFrame, NodeService nodeService) {
        super(new BorderLayout(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE), AppConstants.BACKGROUND_DARK, false);
        this.parentFrame = parentFrame;
        this.nodeService = nodeService;
        initUI();
    }

    private void initUI() {
        setBorder(new EmptyBorder(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE));

        // --- Left Panel: Node List and Search ---
        JPanel leftPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));
        leftPanel.setPreferredSize(new Dimension(300, 0));

        // Search Bar
        JPanel searchBarPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout());
        searchField = new ModernTextField("", 15);
        searchBarPanel.add(searchField, BorderLayout.CENTER);
        searchButton = new ModernButton("Search");
        searchBarPanel.add(searchButton, BorderLayout.EAST);
        leftPanel.add(searchBarPanel, BorderLayout.NORTH);

        // Node List
        nodeListModel = new DefaultListModel<>();
        nodeList = new JList<>(nodeListModel);
        nodeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        nodeList.setFont(AppConstants.FONT_BODY);
        nodeList.setForeground(AppConstants.TEXT_LIGHT);
        nodeList.setBackground(AppConstants.SURFACE_DARK);
        nodeList.setCellRenderer(new DefaultListCellRenderer() {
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
        JScrollPane nodeListScrollPane = new JScrollPane(nodeList);
        nodeListScrollPane.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_GRAY));
        nodeListScrollPane.getViewport().setBackground(AppConstants.SURFACE_DARK);
        leftPanel.add(nodeListScrollPane, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);

        // --- Right Panel: Node Details and Actions ---
        JPanel rightPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));

        // Form Panel
        ModernPanel formPanel = new ModernPanel(new GridBagLayout(), AppConstants.SURFACE_DARK, true);
        formPanel.setBorder(new EmptyBorder(AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE, AppConstants.PADDING_LARGE));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        formPanel.add(UIHelper.createStyledLabel("Node ID:", AppConstants.FONT_BODY, AppConstants.TEXT_MUTED), NodeEditorPanel.gbc(0, row, GridBagConstraints.WEST));
        nodeIdField = new ModernTextField(20);
        nodeIdField.setEditable(false);
        formPanel.add(nodeIdField, NodeEditorPanel.gbc(1, row++));

        formPanel.add(UIHelper.createStyledLabel("Title:", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), NodeEditorPanel.gbc(0, row, GridBagConstraints.WEST));
        titleField = new ModernTextField(20);
        formPanel.add(titleField, NodeEditorPanel.gbc(1, row++));

        formPanel.add(UIHelper.createStyledLabel("Content:", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), NodeEditorPanel.gbc(0, row, GridBagConstraints.NORTHWEST));
        contentArea = new JTextArea(10, 30);
        contentArea.setFont(AppConstants.FONT_BODY);
        contentArea.setForeground(AppConstants.TEXT_LIGHT);
        contentArea.setBackground(AppConstants.SURFACE_DARK);
        contentArea.setCaretColor(AppConstants.TEXT_LIGHT);
        contentArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        contentScrollPane.setBorder(BorderFactory.createEmptyBorder());
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weighty = 1.0; // Allow content area to expand vertically
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(contentScrollPane, gbc);
        gbc.weighty = 0; // Reset weighty

        formPanel.add(UIHelper.createStyledLabel("Tags (comma-separated):", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), NodeEditorPanel.gbc(0, row, GridBagConstraints.WEST));
        tagsField = new ModernTextField(20);
        formPanel.add(tagsField, NodeEditorPanel.gbc(1, row++));

        formPanel.add(UIHelper.createStyledLabel("Linked Notes:", AppConstants.FONT_BODY, AppConstants.TEXT_LIGHT), NodeEditorPanel.gbc(0, row, GridBagConstraints.NORTHWEST));
        linkedNodesListModel = new DefaultListModel<>();
        linkedNodesList = new JList<>(linkedNodesListModel);
        linkedNodesList.setFont(AppConstants.FONT_BODY);
        linkedNodesList.setBackground(AppConstants.SURFACE_DARK);
        linkedNodesList.setForeground(AppConstants.TEXT_LIGHT);
        linkedNodesList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    openSelectedLinkedNode();
                }
            }
        });
        JScrollPane linkedScroll = new JScrollPane(linkedNodesList);
        linkedScroll.setPreferredSize(new Dimension(200, 80));
        linkedScroll.setBorder(BorderFactory.createLineBorder(AppConstants.BORDER_GRAY));
        linkedScroll.getViewport().setBackground(AppConstants.SURFACE_DARK);

        JPanel linkButtons = UIHelper.createStyledPanel(AppConstants.SURFACE_DARK, new FlowLayout(FlowLayout.LEFT, AppConstants.PADDING_SMALL, 0));
        addLinkButton = new ModernButton("Add Link");
        removeLinkButton = new ModernButton("Remove");
        addLinkButton.addActionListener(e -> showAddLinkDialog());
        removeLinkButton.addActionListener(e -> removeSelectedLink());
        linkButtons.add(addLinkButton);
        linkButtons.add(removeLinkButton);

        JPanel linksPanel = UIHelper.createStyledPanel(AppConstants.SURFACE_DARK, new BorderLayout(AppConstants.PADDING_SMALL, AppConstants.PADDING_SMALL));
        linksPanel.add(linkedScroll, BorderLayout.CENTER);
        linksPanel.add(linkButtons, BorderLayout.SOUTH);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0.3;
        formPanel.add(linksPanel, gbc);
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        rightPanel.add(formPanel, BorderLayout.CENTER);

        // Action Buttons
        JPanel buttonPanel = UIHelper.createStyledPanel(AppConstants.BACKGROUND_DARK, new FlowLayout(FlowLayout.RIGHT, AppConstants.PADDING_SMALL, 0));
        newButton = new ModernButton("New Node");
        editButton = new ModernButton("Edit");
        saveButton = new ModernButton("Save Node");
        deleteButton = new ModernButton("Delete Node", AppConstants.ERROR_RED, AppConstants.TEXT_LIGHT, AppConstants.ERROR_RED.darker());

        buttonPanel.add(newButton);
        buttonPanel.add(editButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(deleteButton);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);

        // --- Event Listeners ---
        nodeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && nodeList.getSelectedValue() != null) {
                displayNodeDetails(nodeList.getSelectedValue());
            }
        });

        newButton.addActionListener(e -> prepareNewNode());
        editButton.addActionListener(e -> setViewMode(false));
        saveButton.addActionListener(e -> saveNode());
        deleteButton.addActionListener(e -> deleteNode());
        searchButton.addActionListener(e -> searchNodes());
        nodeList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() >= 2 && nodeList.getSelectedValue() != null) {
                    displayNodeDetails(nodeList.getSelectedValue());
                    setViewMode(true);
                }
            }
        });
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchNodes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchNodes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchNodes();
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
     * Loads all nodes for the current user and populates the list.
     */
    public void loadNodes() {
        nodeListModel.clear();
        List<Node> allNodes = nodeService.getAllNodes();
        for (Node node : allNodes) {
            nodeListModel.addElement(node);
        }
        clearForm();
    }

    /**
     * Displays the details of a selected node in the form fields.
     * @param node The Node object to display.
     */
    private void displayNodeDetails(Node node) {
        if (node == null) {
            clearForm();
            return;
        }
        currentNode = node;
        nodeIdField.setText(node.getId());
        titleField.setText(node.getTitle());
        contentArea.setText(node.getContent());
        tagsField.setText(String.join(", ", node.getTags()));
        refreshLinkedNodesList(node.getLinkedNodeIds());
        deleteButton.setEnabled(true);
        setViewMode(true);
    }

    private void refreshLinkedNodesList(List<String> linkedIds) {
        linkedNodesListModel.clear();
        for (String id : linkedIds) {
            Node linked = nodeService.getNodeById(id);
            String shortId = id.length() > 8 ? id.substring(0, 8) + "…" : id;
            String label = linked != null ? linked.getTitle() + "  (" + shortId + ")" : id;
            linkedNodesListModel.addElement(id + "|" + label);
        }
    }

    private List<String> getLinkedIdsFromList() {
        List<String> ids = new java.util.ArrayList<>();
        for (int i = 0; i < linkedNodesListModel.size(); i++) {
            String entry = linkedNodesListModel.get(i);
            ids.add(entry.split("\\|", 2)[0]);
        }
        return ids;
    }

    /**
     * Clears all form fields and resets the current node.
     */
    public void clearForm() {
        currentNode = null;
        nodeIdField.setText("New Node (ID will be generated)");
        titleField.setText("");
        contentArea.setText("");
        tagsField.setText("");
        linkedNodesListModel.clear();
        deleteButton.setEnabled(false);
        nodeList.clearSelection();
        setViewMode(false);
    }

    /**
     * Opens blank create form.
     */
    public void prepareNewNode() {
        clearForm();
        setViewMode(false);
    }

    /**
     * Toggles read-only view vs editable form.
     */
    public void setViewMode(boolean view) {
        viewMode = view;
        boolean editing = !viewMode;
        titleField.setEditable(editing);
        contentArea.setEditable(editing);
        tagsField.setEditable(editing);
        addLinkButton.setEnabled(editing);
        removeLinkButton.setEnabled(editing);
        saveButton.setVisible(editing);
        editButton.setVisible(viewMode && currentNode != null);
        deleteButton.setEnabled(currentNode != null && editing);
    }

    /**
     * Saves a new node or updates an existing one.
     */
    private void saveNode() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        List<String> tags = Arrays.stream(tagsField.getText().split(","))
                                  .map(String::trim)
                                  .filter(s -> !s.isEmpty())
                                  .collect(Collectors.toList());
        List<String> linkedNodeIds = getLinkedIdsFromList();

        if (title.isEmpty()) {
            UIHelper.showNotification(this, "Node title cannot be empty.", "ERROR");
            return;
        }

        for (String linkedId : linkedNodeIds) {
            if (nodeService.getNodeById(linkedId) == null) {
                UIHelper.showNotification(this, "Unknown linked node ID: " + linkedId, "ERROR");
                return;
            }
        }

        Node saved;
        if (currentNode == null) {
            saved = nodeService.createNode(title, content);
            saved.setTags(tags);
            saved.setLinkedNodeIds(linkedNodeIds);
            nodeService.updateNode(saved);
            UIHelper.showNotification(this, "Node \"" + saved.getTitle() + "\" created successfully!", "SUCCESS");
        } else {
            currentNode.setTitle(title);
            currentNode.setContent(content);
            currentNode.setTags(tags);
            currentNode.setLinkedNodeIds(linkedNodeIds);
            nodeService.updateNode(currentNode);
            saved = currentNode;
            UIHelper.showNotification(this, "Node \"" + saved.getTitle() + "\" updated successfully!", "SUCCESS");
        }
        refreshNodeListKeepingSelection();
        selectNode(saved);
        parentFrame.saveAllData(false);
        parentFrame.notifyDataChanged();
    }

    /**
     * Deletes the currently selected node.
     */
    private void deleteNode() {
        if (currentNode != null) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete node \"" + currentNode.getTitle() + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                String deletedId = currentNode.getId();
                nodeService.deleteNode(deletedId);
                parentFrame.getCollectionService().removeNodeFromAllCollections(deletedId);
                UIHelper.showNotification(this, "Node \"" + currentNode.getTitle() + "\" deleted.", "SUCCESS");
                refreshNodeListKeepingSelection();
                clearForm();
                parentFrame.saveAllData(false);
                parentFrame.notifyDataChanged();
            }
        } else {
            UIHelper.showNotification(this, "No node selected for deletion.", "ERROR");
        }
    }

    /**
     * Reloads list without losing the selected node when possible.
     */
    public void refreshNodeListKeepingSelection() {
        String keepId = currentNode != null ? currentNode.getId() : null;
        String query = searchField.getText().trim();
        nodeListModel.clear();
        List<Node> nodes = query.isEmpty() ? nodeService.getAllNodes() : nodeService.searchNodes(query, null);
        for (Node node : nodes) {
            nodeListModel.addElement(node);
        }
        if (keepId != null) {
            for (int i = 0; i < nodeListModel.size(); i++) {
                if (nodeListModel.get(i).getId().equals(keepId)) {
                    nodeList.setSelectedIndex(i);
                    displayNodeDetails(nodeListModel.get(i));
                    return;
                }
            }
        }
    }

    private void showAddLinkDialog() {
        List<Node> candidates = nodeService.getAllNodes().stream()
                .filter(n -> currentNode == null || !n.getId().equals(currentNode.getId()))
                .filter(n -> !getLinkedIdsFromList().contains(n.getId()))
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            UIHelper.showNotification(this, "No other notes available to link.", "ERROR");
            return;
        }
        JList<Node> picker = new JList<>(candidates.toArray(new Node[0]));
        picker.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        picker.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Node) {
                    label.setText(((Node) value).getTitle());
                }
                return label;
            }
        });
        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(picker), "Link to notes", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            for (Node selected : picker.getSelectedValuesList()) {
                String sid = selected.getId();
                String shortId = sid.length() > 8 ? sid.substring(0, 8) + "…" : sid;
                String entry = sid + "|" + selected.getTitle() + "  (" + shortId + ")";
                linkedNodesListModel.addElement(entry);
            }
        }
    }

    private void removeSelectedLink() {
        int idx = linkedNodesList.getSelectedIndex();
        if (idx >= 0) {
            linkedNodesListModel.remove(idx);
        }
    }

    private void openSelectedLinkedNode() {
        int idx = linkedNodesList.getSelectedIndex();
        if (idx < 0) {
            return;
        }
        String entry = linkedNodesListModel.get(idx);
        String id = entry.split("\\|", 2)[0];
        Node linked = nodeService.getNodeById(id);
        if (linked != null) {
            parentFrame.openNodeEditor(linked);
        }
    }

    /**
     * Selects and displays a node in the editor (e.g. from dashboard).
     */
    public void selectNode(Node node) {
        if (node == null) {
            return;
        }
        for (int i = 0; i < nodeListModel.size(); i++) {
            if (nodeListModel.get(i).getId().equals(node.getId())) {
                nodeList.setSelectedIndex(i);
                displayNodeDetails(nodeListModel.get(i));
                return;
            }
        }
        nodeListModel.addElement(node);
        nodeList.setSelectedValue(node, true);
        displayNodeDetails(node);
    }

    /**
     * Searches for nodes based on the text in the search field.
     */
    private void searchNodes() {
        String query = searchField.getText().trim();
        nodeListModel.clear();
        List<Node> results = nodeService.searchNodes(query, null); // For now, no tag filtering in search bar
        for (Node node : results) {
            nodeListModel.addElement(node);
        }
        if (nodeList.getSelectedValue() == null) {
            clearForm();
        }
    }
}
