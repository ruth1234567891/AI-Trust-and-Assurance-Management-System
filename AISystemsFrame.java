
package com.aitams;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AISystemsFrame extends JFrame {

    private final Color NAVY = new Color(13, 31, 58);
    private final Color TEAL = new Color(0, 190, 170);
    private final Color LIGHT = new Color(242, 246, 251);

    private JTable systemsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public AISystemsFrame() {

        setTitle("AITAMS | AI Systems Management");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(LIGHT);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("AI Systems Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Register, monitor and manage your AI applications."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton addButton = new JButton("+ REGISTER AI SYSTEM");
        styleButton(addButton, TEAL);
        addButton.addActionListener(e -> showAddDialog());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(addButton, BorderLayout.EAST);

        // SEARCH AND ACTIONS
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(250, 38));
        searchField.setToolTipText("Search AI systems");

        JButton searchButton = new JButton("SEARCH");
        styleButton(searchButton, NAVY);
        searchButton.addActionListener(e -> searchSystems());

        JButton refreshButton = new JButton("REFRESH");
        styleButton(refreshButton, new Color(90, 110, 135));
        refreshButton.addActionListener(e -> loadSystems());

        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchActions.setOpaque(false);
        searchActions.add(searchField);
        searchActions.add(searchButton);
        searchActions.add(refreshButton);

        JButton editButton = new JButton("EDIT");
        styleButton(editButton, new Color(40, 110, 180));
        editButton.addActionListener(e -> editSelectedSystem());

        JButton deleteButton = new JButton("DELETE");
        styleButton(deleteButton, new Color(180, 55, 70));
        deleteButton.addActionListener(e -> deleteSelectedSystem());

        JPanel recordActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        recordActions.setOpaque(false);
        recordActions.add(editButton);
        recordActions.add(deleteButton);

        toolbar.add(searchActions, BorderLayout.WEST);
        toolbar.add(recordActions, BorderLayout.EAST);

        // TABLE
        String[] columns = {
                "ID", "System Name", "Owner",
                "Purpose", "Risk Level", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        systemsTable = new JTable(tableModel);
        systemsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        systemsTable.setRowHeight(38);
        systemsTable.setSelectionBackground(new Color(210, 240, 237));
        systemsTable.setSelectionForeground(NAVY);
        systemsTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        systemsTable.getTableHeader().setBackground(NAVY);
        systemsTable.getTableHeader().setForeground(Color.WHITE);
        systemsTable.setAutoCreateRowSorter(true);

        systemsTable.getColumnModel().getColumn(0).setPreferredWidth(45);

        JScrollPane scrollPane = new JScrollPane(systemsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 228, 237)
        ));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(toolbar, BorderLayout.CENTER);
        mainPanel.add(tablePanel, BorderLayout.SOUTH);

        // Use vertical layout to display the table below the toolbar
        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setOpaque(false);
        body.add(toolbar, BorderLayout.NORTH);
        body.add(tablePanel, BorderLayout.CENTER);

        mainPanel.remove(toolbar);
        mainPanel.remove(tablePanel);
        mainPanel.add(body, BorderLayout.CENTER);

        add(mainPanel);

        loadSystems();
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(145, 38));
    }

    private void loadSystems() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT system_id, system_name, owner,
                       purpose, risk_level, status
                FROM ai_systems
                ORDER BY system_id DESC
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                tableModel.addRow(new Object[]{
                        result.getInt("system_id"),
                        result.getString("system_name"),
                        result.getString("owner"),
                        result.getString("purpose"),
                        result.getString("risk_level"),
                        result.getString("status")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load AI systems: " + e.getMessage()
            );
        }
    }

    private void searchSystems() {

        String search = searchField.getText().trim();

        tableModel.setRowCount(0);

        String sql = """
                SELECT system_id, system_name, owner,
                       purpose, risk_level, status
                FROM ai_systems
                WHERE system_name LIKE ?
                   OR owner LIKE ?
                   OR purpose LIKE ?
                ORDER BY system_id DESC
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String value = "%" + search + "%";

            statement.setString(1, value);
            statement.setString(2, value);
            statement.setString(3, value);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tableModel.addRow(new Object[]{
                            result.getInt("system_id"),
                            result.getString("system_name"),
                            result.getString("owner"),
                            result.getString("purpose"),
                            result.getString("risk_level"),
                            result.getString("status")
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Search failed: " + e.getMessage()
            );
        }
    }

    
private void showAddDialog() {

    JDialog dialog = new JDialog(this, true);
    dialog.setTitle("AITAMS | Register AI System");
    dialog.setSize(820, 700);
    dialog.setMinimumSize(new Dimension(760, 650));
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);
    dialog.setLayout(new BorderLayout());

    Color navy = new Color(13, 31, 58);
    Color teal = new Color(0, 190, 170);
    Color dark = new Color(35, 48, 65);
    Color muted = new Color(110, 125, 145);
    Color background = new Color(243, 246, 250);

    // HEADER
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(navy);
    header.setBorder(new javax.swing.border.EmptyBorder(
            25, 32, 25, 32
    ));

    JPanel heading = new JPanel();
    heading.setOpaque(false);
    heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

    JLabel brand = new JLabel("AITAMS  /  AI GOVERNANCE");
    brand.setFont(new Font("Segoe UI", Font.BOLD, 11));
    brand.setForeground(teal);

    JLabel title = new JLabel("Register New AI System");
    title.setFont(new Font("Segoe UI", Font.BOLD, 27));
    title.setForeground(Color.WHITE);

    JLabel subtitle = new JLabel(
            "Add and classify an AI application in your workspace."
    );
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    subtitle.setForeground(new Color(190, 210, 225));

    heading.add(brand);
    heading.add(Box.createVerticalStrut(12));
    heading.add(title);
    heading.add(Box.createVerticalStrut(6));
    heading.add(subtitle);

    header.add(heading, BorderLayout.WEST);

    // INPUT FIELDS
    JTextField nameField = new JTextField();
    JTextField ownerField = new JTextField();

    JTextArea descriptionField = new JTextArea(4, 20);
    JTextArea purposeField = new JTextArea(4, 20);

    JComboBox<String> riskBox = new JComboBox<>(
            new String[]{"Low", "Medium", "High", "Critical"}
    );

    JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Active", "Under Review", "Inactive"}
    );

    styleRegistrationInput(nameField);
    styleRegistrationInput(ownerField);
    styleRegistrationInput(descriptionField);
    styleRegistrationInput(purposeField);
    styleRegistrationInput(riskBox);
    styleRegistrationInput(statusBox);

    // MAIN FORM AREA
    JPanel formBackground = new JPanel(new GridLayout(1, 2, 18, 0));
    formBackground.setBackground(background);
    formBackground.setBorder(
            new javax.swing.border.EmptyBorder(25, 25, 25, 25)
    );

    // LEFT COLUMN
    JPanel leftCard = createRegistrationCard();

    JLabel leftHeading = new JLabel("01  SYSTEM INFORMATION");
    styleRegistrationHeading(leftHeading, navy);
    leftCard.add(leftHeading);
    leftCard.add(Box.createVerticalStrut(20));

    addRegistrationField(leftCard, "SYSTEM NAME",
            nameField, "Name of the AI application");

    addRegistrationField(leftCard, "SYSTEM OWNER",
            ownerField, "Department or responsible person");

    addRegistrationField(leftCard, "DESCRIPTION",
            new JScrollPane(descriptionField),
            "Describe what the AI system does");

    // RIGHT COLUMN
    JPanel rightCard = createRegistrationCard();

    JLabel rightHeading = new JLabel("02  RISK & GOVERNANCE");
    styleRegistrationHeading(rightHeading, navy);
    rightCard.add(rightHeading);
    rightCard.add(Box.createVerticalStrut(20));

    addRegistrationField(rightCard, "SYSTEM PURPOSE",
            new JScrollPane(purposeField),
            "What is the system used for?");

    addRegistrationField(rightCard, "RISK CLASSIFICATION",
            riskBox, "Select the assessed risk level");

    addRegistrationField(rightCard, "SYSTEM STATUS",
            statusBox, "Current operational status");

    JPanel note = new JPanel();
    note.setLayout(new BoxLayout(note, BoxLayout.Y_AXIS));
    note.setBackground(new Color(232, 247, 245));
    note.setBorder(new javax.swing.border.EmptyBorder(
            12, 12, 12, 12
    ));

    JLabel noteTitle = new JLabel("ASSURANCE NOTE");
    noteTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
    noteTitle.setForeground(new Color(0, 125, 115));

    JLabel noteText = new JLabel(
            "<html>Choose a risk level based on your assessment " +
            "of the AI system.</html>"
    );
    noteText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    noteText.setForeground(dark);

    note.add(noteTitle);
    note.add(Box.createVerticalStrut(6));
    note.add(noteText);

    rightCard.add(Box.createVerticalStrut(15));
    rightCard.add(note);

    formBackground.add(leftCard);
    formBackground.add(rightCard);

    // FOOTER
    JPanel footer = new JPanel(new BorderLayout());
    footer.setBackground(Color.WHITE);
    footer.setBorder(
            new javax.swing.border.EmptyBorder(17, 28, 17, 28)
    );

    JLabel footerText = new JLabel(
            "All required information must be provided."
    );
    footerText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    footerText.setForeground(muted);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
    buttons.setOpaque(false);

    JButton cancelButton = new JButton("CANCEL");
    JButton saveButton = new JButton("REGISTER SYSTEM");

    styleRegistrationButton(
            cancelButton,
            new Color(235, 239, 244),
            dark
    );

    styleRegistrationButton(saveButton, teal, Color.WHITE);

    cancelButton.addActionListener(e -> dialog.dispose());

    saveButton.addActionListener(e -> {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dialog,
                    "Please enter the AI system name.",
                    "Required Information",
                    JOptionPane.WARNING_MESSAGE
            );
            nameField.requestFocus();
            return;
        }

        boolean saved = AISystemService.addSystem(
                name,
                descriptionField.getText().trim(),
                ownerField.getText().trim(),
                purposeField.getText().trim(),
                riskBox.getSelectedItem().toString(),
                statusBox.getSelectedItem().toString()
        );

        if (saved) {
            dialog.dispose();
            loadSystems();

            JOptionPane.showMessageDialog(
                    this,
                    "AI system registered successfully!"
            );
        } else {
            JOptionPane.showMessageDialog(
                    dialog,
                    "Could not save the AI system.",
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    });

    buttons.add(cancelButton);
    buttons.add(saveButton);

    footer.add(footerText, BorderLayout.WEST);
    footer.add(buttons, BorderLayout.EAST);

    dialog.add(header, BorderLayout.NORTH);
    dialog.add(formBackground, BorderLayout.CENTER);
    dialog.add(footer, BorderLayout.SOUTH);

    dialog.setVisible(true);
}

// Creates a white form card
private JPanel createRegistrationCard() {

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(Color.WHITE);
    card.setBorder(new javax.swing.border.CompoundBorder(
            new javax.swing.border.LineBorder(
                    new Color(225, 232, 240), 1, true
            ),
            new javax.swing.border.EmptyBorder(22, 18, 22, 18)
    ));

    return card;
}

// Styles section headings
private void styleRegistrationHeading(JLabel label, Color color) {
    label.setFont(new Font("Segoe UI", Font.BOLD, 13));
    label.setForeground(color);
    label.setAlignmentX(Component.LEFT_ALIGNMENT);
}

// Adds a labelled input to a form card
private void addRegistrationField(
        JPanel panel,
        String title,
        JComponent input,
        String description) {

    JLabel label = new JLabel(title);
    label.setFont(new Font("Segoe UI", Font.BOLD, 11));
    label.setForeground(new Color(55, 70, 90));
    label.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel hint = new JLabel(description);
    hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    hint.setForeground(new Color(130, 145, 160));
    hint.setAlignmentX(Component.LEFT_ALIGNMENT);

    input.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    input.setForeground(new Color(35, 48, 65));
    input.setBackground(new Color(249, 251, 253));
    input.setAlignmentX(Component.LEFT_ALIGNMENT);

    input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    input.setPreferredSize(new Dimension(300, 42));

    input.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(
                    new Color(215, 224, 234), 1, true
            ),
            new javax.swing.border.EmptyBorder(8, 10, 8, 10)
    ));

    if (input instanceof JScrollPane) {
        input.setPreferredSize(new Dimension(300, 105));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
    }

    panel.add(label);
    panel.add(Box.createVerticalStrut(5));
    panel.add(hint);
    panel.add(Box.createVerticalStrut(9));
    panel.add(input);
    panel.add(Box.createVerticalStrut(20));
}

// Styles text areas
private void styleRegistrationInput(JTextArea area) {
    area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    area.setForeground(new Color(35, 48, 65));
    area.setBackground(new Color(249, 251, 253));
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    area.setBorder(new javax.swing.border.EmptyBorder(8, 10, 8, 10));
}

// Styles dropdowns and text fields
private void styleRegistrationInput(JComponent component) {
    component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    component.setForeground(new Color(35, 48, 65));
    component.setBackground(new Color(249, 251, 253));
}

// Styles footer buttons
private void styleRegistrationButton(
        JButton button,
        Color background,
        Color foreground) {

    button.setFont(new Font("Segoe UI", Font.BOLD, 11));
    button.setForeground(foreground);
    button.setBackground(background);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setPreferredSize(new Dimension(165, 43));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
}

private void addFormField(
        JPanel panel,
        GridBagConstraints gbc,
        String labelText,
        JComponent input) {

    JLabel label = new JLabel(labelText);
    label.setFont(new Font("Segoe UI", Font.BOLD, 11));
    label.setForeground(new Color(65, 80, 100));

    gbc.gridy++;
    gbc.weightx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(8, 0, 3, 0);

    panel.add(label, gbc);

    gbc.gridy++;
    gbc.insets = new Insets(3, 0, 9, 0);

    input.setPreferredSize(new Dimension(500, 40));

    panel.add(input, gbc);
}

private void styleInput(JComponent input) {

    input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    input.setForeground(new Color(35, 48, 65));
    input.setBackground(new Color(248, 250, 253));

    input.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                    new Color(210, 220, 232)
            ),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
    ));

    if (input instanceof JTextArea) {
        ((JTextArea) input).setLineWrap(true);
        ((JTextArea) input).setWrapStyleWord(true);
    }
}

private void styleFormButton(
        JButton button, Color background, Color foreground) {

    button.setFont(new Font("Segoe UI", Font.BOLD, 12));
    button.setBackground(background);
    button.setForeground(foreground);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setPreferredSize(new Dimension(170, 42));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
}

private void editSelectedSystem() {

    int row = systemsTable.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(
                this, "Please select an AI system first.");
        return;
    }

    int modelRow = systemsTable.convertRowIndexToModel(row);

    int id = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString());

    String name = tableModel.getValueAt(modelRow, 1).toString();
    String owner = String.valueOf(tableModel.getValueAt(modelRow, 2));
    String purpose = String.valueOf(tableModel.getValueAt(modelRow, 3));
    String risk = String.valueOf(tableModel.getValueAt(modelRow, 4));
    String status = String.valueOf(tableModel.getValueAt(modelRow, 5));

    // Retrieve the existing description from the database
    String description = "";

    String sql = "SELECT description FROM ai_systems WHERE system_id = ?";

    try (Connection connection = DatabaseConnection.connect();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, id);

        try (ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                description = result.getString("description");
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
                this, "Could not retrieve system details: " + e.getMessage());
        return;
    }

    // Create the edit window
    JDialog dialog = new JDialog(this, true);
    dialog.setTitle("AITAMS | Edit AI System");
    dialog.setSize(820, 700);
    dialog.setMinimumSize(new Dimension(760, 650));
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);
    dialog.setLayout(new BorderLayout());

    Color navy = new Color(13, 31, 58);
    Color teal = new Color(0, 190, 170);
    Color background = new Color(243, 246, 250);
    Color dark = new Color(35, 48, 65);
    Color muted = new Color(110, 125, 145);

    // HEADER
    JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.setBackground(navy);
    header.setBorder(new javax.swing.border.EmptyBorder(
            25, 32, 25, 32));

    JLabel brand = new JLabel("AITAMS  /  AI GOVERNANCE");
    brand.setFont(new Font("Segoe UI", Font.BOLD, 11));
    brand.setForeground(teal);

    JLabel title = new JLabel("Edit AI System");
    title.setFont(new Font("Segoe UI", Font.BOLD, 27));
    title.setForeground(Color.WHITE);

    JLabel subtitle = new JLabel(
            "Update system information and governance classification.");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    subtitle.setForeground(new Color(190, 210, 225));

    header.add(brand);
    header.add(Box.createVerticalStrut(12));
    header.add(title);
    header.add(Box.createVerticalStrut(6));
    header.add(subtitle);

    // INPUT FIELDS
    JTextField nameField = new JTextField(name);
    JTextField ownerField = new JTextField(owner);

    JTextArea descriptionField = new JTextArea(description, 4, 20);
    JTextArea purposeField = new JTextArea(purpose, 4, 20);

    JComboBox<String> riskBox = new JComboBox<>(
            new String[]{"Low", "Medium", "High", "Critical"});
    riskBox.setSelectedItem(risk);

    JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Active", "Under Review", "Inactive"});
    statusBox.setSelectedItem(status);

    styleRegistrationInput(nameField);
    styleRegistrationInput(ownerField);
    styleRegistrationInput(descriptionField);
    styleRegistrationInput(purposeField);
    styleRegistrationInput(riskBox);
    styleRegistrationInput(statusBox);

    // FORM BACKGROUND
    JPanel formBackground = new JPanel(new GridLayout(1, 2, 18, 0));
    formBackground.setBackground(background);
    formBackground.setBorder(
            new javax.swing.border.EmptyBorder(25, 25, 25, 25));

    // LEFT CARD
    JPanel leftCard = createRegistrationCard();

    JLabel leftHeading = new JLabel("01  SYSTEM INFORMATION");
    styleRegistrationHeading(leftHeading, navy);

    leftCard.add(leftHeading);
    leftCard.add(Box.createVerticalStrut(20));

    addRegistrationField(leftCard, "SYSTEM NAME",
            nameField, "Name of the AI application");

    addRegistrationField(leftCard, "SYSTEM OWNER",
            ownerField, "Department or responsible person");

    addRegistrationField(leftCard, "DESCRIPTION",
            new JScrollPane(descriptionField),
            "Describe what the AI system does");

    // RIGHT CARD
    JPanel rightCard = createRegistrationCard();

    JLabel rightHeading = new JLabel("02  RISK & GOVERNANCE");
    styleRegistrationHeading(rightHeading, navy);

    rightCard.add(rightHeading);
    rightCard.add(Box.createVerticalStrut(20));

    addRegistrationField(rightCard, "SYSTEM PURPOSE",
            new JScrollPane(purposeField),
            "What is the system used for?");

    addRegistrationField(rightCard, "RISK CLASSIFICATION",
            riskBox, "Select the assessed risk level");

    addRegistrationField(rightCard, "SYSTEM STATUS",
            statusBox, "Current operational status");

    formBackground.add(leftCard);
    formBackground.add(rightCard);

    // FOOTER
    JPanel footer = new JPanel(new BorderLayout());
    footer.setBackground(Color.WHITE);
    footer.setBorder(
            new javax.swing.border.EmptyBorder(17, 28, 17, 28));

    JLabel footerText = new JLabel(
            "Review your changes before saving.");
    footerText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    footerText.setForeground(muted);

    JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 12, 0));
    buttons.setOpaque(false);

    JButton cancelButton = new JButton("CANCEL");
    JButton saveButton = new JButton("SAVE CHANGES");

    styleRegistrationButton(
            cancelButton, new Color(235, 239, 244), dark);

    styleRegistrationButton(saveButton, teal, Color.WHITE);

    cancelButton.addActionListener(e -> dialog.dispose());

    saveButton.addActionListener(e -> {

        String updatedName = nameField.getText().trim();

        if (updatedName.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dialog, "System name is required.");
            nameField.requestFocus();
            return;
        }

        boolean updated = AISystemService.updateSystem(
                id,
                updatedName,
                descriptionField.getText().trim(),
                ownerField.getText().trim(),
                purposeField.getText().trim(),
                riskBox.getSelectedItem().toString(),
                statusBox.getSelectedItem().toString()
        );

        if (updated) {
            dialog.dispose();
            loadSystems();

            JOptionPane.showMessageDialog(
                    this, "AI system updated successfully!");
        } else {
            JOptionPane.showMessageDialog(
                    dialog,
                    "Could not update the AI system.",
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    });

    buttons.add(cancelButton);
    buttons.add(saveButton);

    footer.add(footerText, BorderLayout.WEST);
    footer.add(buttons, BorderLayout.EAST);

    dialog.add(header, BorderLayout.NORTH);
    dialog.add(formBackground, BorderLayout.CENTER);
    dialog.add(footer, BorderLayout.SOUTH);

    dialog.setVisible(true);
}


    private void deleteSelectedSystem() {

        int row = systemsTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an AI system first."
            );
            return;
        }

        int modelRow = systemsTable.convertRowIndexToModel(row);

        int id = Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
        );

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this AI system?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            boolean deleted = AISystemService.deleteSystem(id);

            if (deleted) {
                JOptionPane.showMessageDialog(
                        this,
                        "AI system deleted successfully!"
                );
                loadSystems();
            }
        }
    }
}
