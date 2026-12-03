
package com.aitams;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuditLogsFrame extends JFrame {

    private JTable logsTable;
    private DefaultTableModel tableModel;

    public AuditLogsFrame() {

        setTitle("AITAMS - Audit Logs");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel title = new JLabel("Audit Logs");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(new Color(25, 45, 75));

        JLabel subtitle = new JLabel(
                "View the history of activities performed in the system."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setBackground(new Color(245, 247, 250));
        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(subtitle);

        String[] columns = {
                "Log ID", "Username", "Action", "Date and Time"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        logsTable = new JTable(tableModel);
        logsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        logsTable.setRowHeight(32);
        logsTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
        logsTable.getTableHeader().setBackground(
                new Color(25, 45, 75)
        );
        logsTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(logsTable);
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshButton.setBackground(new Color(20, 145, 145));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        refreshButton.addActionListener(e -> loadAuditLogs());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.add(refreshButton);

        mainPanel.add(headingPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadAuditLogs();
    }

    private void loadAuditLogs() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT l.log_id,
                       u.username,
                       l.action,
                       l.action_date
                FROM audit_logs l
                LEFT JOIN users u
                ON l.user_id = u.user_id
                ORDER BY l.log_id DESC
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Object[] row = {
                        result.getInt("log_id"),
                        result.getString("username") == null
                                ? "Unknown"
                                : result.getString("username"),
                        result.getString("action"),
                        result.getString("action_date")
                };

                tableModel.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load audit logs: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
