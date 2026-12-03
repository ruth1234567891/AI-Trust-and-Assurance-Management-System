
package com.aitams;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ComplianceFrame extends JFrame {

    private JTable complianceTable;
    private DefaultTableModel tableModel;

    private final Color NAVY = new Color(13, 31, 58);
    private final Color TEAL = new Color(0, 135, 130);

    public ComplianceFrame() {

        setTitle("AITAMS | Compliance Management");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(new Color(242, 246, 251));
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel heading = new JLabel("Compliance Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Monitor regulatory requirements and compliance status.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(heading);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        JButton addButton = new JButton("ADD COMPLIANCE CHECK");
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
                "ID", "AI System", "Regulation",
                "Requirement", "Status", "Check Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        complianceTable = new JTable(tableModel);
        complianceTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));
        complianceTable.setRowHeight(42);
        complianceTable.setSelectionBackground(
                new Color(225, 242, 240));
        complianceTable.setAutoCreateRowSorter(true);

        complianceTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));
        complianceTable.getTableHeader().setBackground(NAVY);
        complianceTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(complianceTable);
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
        refreshButton.addActionListener(e -> loadCompliance());

        loadCompliance();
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

    private void loadCompliance() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT c.check_id, a.system_name,
                       c.regulation, c.requirement,
                       c.compliance_status, c.check_date
                FROM compliance_checks c
                JOIN ai_systems a
                ON c.system_id = a.system_id
                ORDER BY c.check_id DESC
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                tableModel.addRow(new Object[]{
                        result.getInt("check_id"),
                        result.getString("system_name"),
                        result.getString("regulation"),
                        result.getString("requirement"),
                        result.getString("compliance_status"),
                        result.getString("check_date")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Could not load compliance records: "
                            + e.getMessage());
        }
    }

    private void showAddDialog() {

        JComboBox<String> systemBox = new JComboBox<>();
        JComboBox<String> regulationBox = new JComboBox<>(
                new String[]{
                        "EU AI Act",
                        "GDPR",
                        "ISO/IEC 42001",
                        "Internal Policy",
                        "Other"
                });

        JComboBox<String> statusBox = new JComboBox<>(
                new String[]{
                        "Compliant",
                        "Partially Compliant",
                        "Non-Compliant"
                });

        JTextArea requirementArea = new JTextArea(5, 25);
        requirementArea.setLineWrap(true);
        requirementArea.setWrapStyleWord(true);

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
            JOptionPane.showMessageDialog(
                    this, e.getMessage());
            return;
        }

        if (systemBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(
                    this, "Register an AI system first.");
            return;
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 8));

        form.add(new JLabel("AI System"));
        form.add(systemBox);
        form.add(new JLabel("Regulation"));
        form.add(regulationBox);
        form.add(new JLabel("Compliance Requirement"));
        form.add(new JScrollPane(requirementArea));
        form.add(new JLabel("Compliance Status"));
        form.add(statusBox);

        int choice = JOptionPane.showConfirmDialog(
                this, form, "Add Compliance Check",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        if (requirementArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter a requirement.");
            return;
        }

        String selectedSystem =
                systemBox.getSelectedItem().toString();

        int separator = selectedSystem.indexOf(" - ");
        int systemId = Integer.parseInt(
                selectedSystem.substring(0, separator));

        boolean saved = ComplianceService.addComplianceCheck(
                systemId,
                regulationBox.getSelectedItem().toString(),
                requirementArea.getText().trim(),
                statusBox.getSelectedItem().toString()
        );

        if (saved) {
            loadCompliance();
            JOptionPane.showMessageDialog(
                    this, "Compliance check saved successfully!");
        } else {
            JOptionPane.showMessageDialog(
                    this, "Could not save compliance check.");
        }
    }

    private void deleteSelected() {

        int selectedRow = complianceTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a compliance record.");
            return;
        }

        int row = complianceTable.convertRowIndexToModel(
                selectedRow);

        int checkId = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this record?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (ComplianceService.deleteComplianceCheck(checkId)) {
            loadCompliance();
            JOptionPane.showMessageDialog(
                    this, "Compliance record deleted.");
        } else {
            JOptionPane.showMessageDialog(
                    this, "Could not delete compliance record.");
        }
    }
}
