
package com.aitams;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class IncidentFrame extends JFrame {

    private JTable incidentTable;
    private DefaultTableModel tableModel;

    private final Color NAVY = new Color(13, 31, 58);
    private final Color TEAL = new Color(0, 135, 130);

    public IncidentFrame() {

        setTitle("AITAMS | Incident Management");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(242, 246, 251));
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("AI Incident Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Record, monitor and manage AI-related incidents.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(heading);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        JButton addButton = new JButton("REPORT INCIDENT");
        JButton deleteButton = new JButton("DELETE SELECTED");
        JButton refreshButton = new JButton("REFRESH");

        styleButton(addButton, TEAL);
        styleButton(deleteButton, new Color(185, 28, 28));
        styleButton(refreshButton, NAVY);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(deleteButton);
        actions.add(refreshButton);

        String[] columns = {
                "ID", "AI System", "Incident Title",
                "Description", "Severity", "Status", "Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        incidentTable = new JTable(tableModel);
        incidentTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));
        incidentTable.setRowHeight(42);
        incidentTable.setSelectionBackground(
                new Color(225, 242, 240));
        incidentTable.setAutoCreateRowSorter(true);

        incidentTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));
        incidentTable.getTableHeader().setBackground(NAVY);
        incidentTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(incidentTable);
        scrollPane.setBorder(new LineBorder(
                new Color(225, 232, 240)));

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        center.add(actions, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        add(main);

        addButton.addActionListener(e -> showAddDialog());
        deleteButton.addActionListener(e -> deleteSelected());
        refreshButton.addActionListener(e -> loadIncidents());

        loadIncidents();
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(190, 42));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadIncidents() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT i.incident_id, a.system_name,
                       i.incident_title, i.description,
                       i.severity, i.incident_status,
                       i.incident_date
                FROM incidents i
                JOIN ai_systems a
                ON i.system_id = a.system_id
                ORDER BY i.incident_id DESC
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                tableModel.addRow(new Object[]{
                        result.getInt("incident_id"),
                        result.getString("system_name"),
                        result.getString("incident_title"),
                        result.getString("description"),
                        result.getString("severity"),
                        result.getString("incident_status"),
                        result.getString("incident_date")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Could not load incidents: " + e.getMessage());
        }
    }

   
private void showAddDialog() {

    JComboBox<String> systemBox = new JComboBox<>();

    JComboBox<String> severityBox = new JComboBox<>(
            new String[]{"Low", "Medium", "High", "Critical"});

    JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Open", "Under Investigation",
                    "Resolved", "Closed"});

    JTextField titleField = new JTextField();
    JTextArea descriptionArea = new JTextArea(4, 25);
    descriptionArea.setLineWrap(true);
    descriptionArea.setWrapStyleWord(true);
    descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    String sql = """
            SELECT system_id, system_name
            FROM ai_systems ORDER BY system_name
            """;

    try (Connection connection = DatabaseConnection.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {
            systemBox.addItem(
                    result.getInt("system_id") + " - "
                            + result.getString("system_name"));
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
        return;
    }

    if (systemBox.getItemCount() == 0) {
        JOptionPane.showMessageDialog(
                this, "Register an AI system first.");
        return;
    }

    // Create a compact form
    JPanel form = new JPanel();
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
    form.setBorder(new EmptyBorder(10, 10, 10, 10));
    form.setBackground(Color.WHITE);

    Font labelFont = new Font("Segoe UI", Font.BOLD, 12);

    systemBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    severityBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    statusBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    titleField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

    addFormField(form, "AI System", systemBox, labelFont);
    addFormField(form, "Incident Title", titleField, labelFont);

    JScrollPane descriptionScroll =
            new JScrollPane(descriptionArea);
    descriptionScroll.setPreferredSize(new Dimension(400, 90));
    descriptionScroll.setMaximumSize(new Dimension(400, 90));

    addFormField(form, "Description",
            descriptionScroll, labelFont);

    addFormField(form, "Severity", severityBox, labelFont);
    addFormField(form, "Incident Status", statusBox, labelFont);

    form.setPreferredSize(new Dimension(420, 440));

    JScrollPane formScroll = new JScrollPane(form);
    formScroll.setPreferredSize(new Dimension(460, 450));
    formScroll.setBorder(null);

    int choice = JOptionPane.showConfirmDialog(
            this,
            formScroll,
            "Report AI Incident",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    if (titleField.getText().trim().isEmpty()
            || descriptionArea.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Please complete the incident title and description.");
        return;
    }

    String selectedSystem = systemBox.getSelectedItem().toString();

    int separator = selectedSystem.indexOf(" - ");
    int systemId = Integer.parseInt(
            selectedSystem.substring(0, separator));

    boolean saved = IncidentService.addIncident(
            systemId,
            titleField.getText().trim(),
            descriptionArea.getText().trim(),
            severityBox.getSelectedItem().toString(),
            statusBox.getSelectedItem().toString()
    );

    if (saved) {
        loadIncidents();
        JOptionPane.showMessageDialog(
                this, "Incident reported successfully!");
    } else {
        JOptionPane.showMessageDialog(
                this, "Could not save incident.");
    }

}


private void deleteSelected() {

    int selectedRow = incidentTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this, "Please select an incident.");
        return;
    }

    int row = incidentTable.convertRowIndexToModel(selectedRow);
    int incidentId = (int) tableModel.getValueAt(row, 0);

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this incident?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    if (IncidentService.deleteIncident(incidentId)) {
        loadIncidents();
        JOptionPane.showMessageDialog(
                this, "Incident deleted successfully.");
    } else {
        JOptionPane.showMessageDialog(
                this, "Could not delete incident.");
    }
}

private void addFormField(JPanel panel, String label,
                          JComponent component, Font labelFont) {

    JLabel fieldLabel = new JLabel(label);
    fieldLabel.setFont(labelFont);
    fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    component.setAlignmentX(Component.LEFT_ALIGNMENT);
    component.setMaximumSize(new Dimension(400, 35));
    component.setPreferredSize(new Dimension(400, 35));

    panel.add(fieldLabel);
    panel.add(Box.createVerticalStrut(6));
    panel.add(component);
    panel.add(Box.createVerticalStrut(15));
}
}

