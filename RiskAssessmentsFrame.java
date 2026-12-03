
package com.aitams;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class RiskAssessmentsFrame extends JFrame {

    private final Color NAVY = new Color(13, 31, 58);
    private final Color TEAL = new Color(0, 190, 170);
    private final Color LIGHT = new Color(242, 246, 251);

    private JTable assessmentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public RiskAssessmentsFrame() {
        setTitle("AITAMS | Risk Assessments");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(20, 25));
        main.setBackground(LIGHT);
        main.setBorder(new EmptyBorder(30, 35, 30, 35));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("AITAMS  /  AI GOVERNANCE");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 11));
        brand.setForeground(new Color(0, 145, 135));

        JLabel title = new JLabel("Risk Assessments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Evaluate, classify and monitor risks across your AI systems.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(110, 125, 145));

        titlePanel.add(brand);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton addButton = new JButton("+ NEW ASSESSMENT");
        styleButton(addButton, TEAL);
        addButton.addActionListener(e -> showAddDialog());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(addButton, BorderLayout.EAST);

        // TOOLBAR
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(300, 42));
        searchField.setBorder(new CompoundBorder(
                new LineBorder(new Color(215, 225, 235), 1, true),
                new EmptyBorder(5, 12, 5, 12)
        ));

        JButton searchButton = new JButton("SEARCH");
        styleButton(searchButton, NAVY);
        searchButton.addActionListener(e -> searchAssessments());

        JButton refreshButton = new JButton("REFRESH");
        styleButton(refreshButton, new Color(90, 110, 135));
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadAssessments();
        });

        JPanel searchActions = new JPanel(
        new FlowLayout(FlowLayout.LEFT, 10, 0));
searchActions.setOpaque(false);

searchActions.add(searchField);
searchActions.add(searchButton);
searchActions.add(refreshButton);

// VIEW DETAILS BUTTON
JButton viewButton = new JButton("VIEW DETAILS");
styleButton(viewButton, new Color(0, 125, 115));

viewButton.addActionListener(e -> {
    int selectedRow = assessmentTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Please select an assessment first.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE
        );
        return;
    }

    int row = assessmentTable.convertRowIndexToModel(selectedRow);

    String details = "Assessment ID: " + tableModel.getValueAt(row, 0)
            + "\nAI System: " + tableModel.getValueAt(row, 1)
            + "\nRisk Category: " + tableModel.getValueAt(row, 2)
            + "\nLikelihood: " + tableModel.getValueAt(row, 3)
            + "\nImpact: " + tableModel.getValueAt(row, 4)
            + "\nRisk Score: " + tableModel.getValueAt(row, 5)
            + "\nRisk Level: " + tableModel.getValueAt(row, 6)
            + "\nAssessment Date: " + tableModel.getValueAt(row, 7);

    JOptionPane.showMessageDialog(
            this,
            details,
            "Assessment Details",
            JOptionPane.INFORMATION_MESSAGE
    );
});

// EDIT ASSESSMENT BUTTON
JButton editButton = new JButton("EDIT ASSESSMENT");
styleButton(editButton, new Color(35, 48, 65));

editButton.addActionListener(e -> showEditAssessmentDialog());

searchActions.add(editButton);
searchActions.add(viewButton);

// DELETE ASSESSMENT BUTTON
JButton deleteButton = new JButton("DELETE ASSESSMENT");
styleButton(deleteButton, new Color(185, 28, 28));

deleteButton.addActionListener(e -> deleteAssessment());

searchActions.add(deleteButton);

toolbar.add(searchActions, BorderLayout.WEST);
        // TABLE
        String[] columns = {
                "ID", "AI System", "Risk Category",
                "Likelihood", "Impact", "Risk Score",
                "Risk Level", "Assessment Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        assessmentTable = new JTable(tableModel);
        assessmentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        assessmentTable.setRowHeight(48);
        assessmentTable.setSelectionBackground(new Color(225, 242, 240));
        assessmentTable.setSelectionForeground(NAVY);
        assessmentTable.setGridColor(new Color(235, 240, 245));
        assessmentTable.setShowVerticalLines(false);
        assessmentTable.setIntercellSpacing(new Dimension(0, 1));
        assessmentTable.setFillsViewportHeight(true);
        assessmentTable.setAutoCreateRowSorter(true);

        JTableHeader tableHeader = assessmentTable.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableHeader.setBackground(NAVY);
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setPreferredSize(new Dimension(0, 45));
        tableHeader.setReorderingAllowed(false);

        // CUSTOM RENDERERS
        assessmentTable.getColumnModel().getColumn(5)
                .setCellRenderer(new ScoreRenderer());

        assessmentTable.getColumnModel().getColumn(6)
                .setCellRenderer(new RiskLevelRenderer());

        assessmentTable.getColumnModel().getColumn(0)
                .setPreferredWidth(45);
        assessmentTable.getColumnModel().getColumn(1)
                .setPreferredWidth(180);
        assessmentTable.getColumnModel().getColumn(2)
                .setPreferredWidth(145);
        assessmentTable.getColumnModel().getColumn(6)
                .setPreferredWidth(110);

        JScrollPane scrollPane = new JScrollPane(assessmentTable);
        scrollPane.setBorder(new LineBorder(
                new Color(225, 232, 240), 1, true));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(toolbar, BorderLayout.NORTH);
        body.add(tablePanel, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(body, BorderLayout.CENTER);

        add(main);
        loadAssessments();
    }

    // BUTTON DESIGN
    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 42));
    }

    // RISK CLASSIFICATION
    private String getRiskLevel(int score) {
        if (score <= 4) return "Low";
        if (score <= 9) return "Medium";
        if (score <= 16) return "High";
        return "Critical";
    }

    // LOAD ASSESSMENTS
    private void loadAssessments() {
        tableModel.setRowCount(0);

        String sql = """
                SELECT r.assessment_id, a.system_name,
                       r.risk_category, r.likelihood,
                       r.impact, r.risk_score, r.assessment_date
                FROM risk_assessments r
                JOIN ai_systems a ON r.system_id = a.system_id
                ORDER BY r.assessment_id DESC
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                addAssessmentRow(result);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Could not load assessments: " + e.getMessage());
        }
    }

    // ADD DATABASE RESULT TO TABLE
    private void addAssessmentRow(ResultSet result) throws SQLException {
        int score = result.getInt("risk_score");

        tableModel.addRow(new Object[]{
                result.getInt("assessment_id"),
                result.getString("system_name"),
                result.getString("risk_category"),
                result.getInt("likelihood"),
                result.getInt("impact"),
                score,
                getRiskLevel(score),
                result.getString("assessment_date")
        });
    }

    // SEARCH
    private void searchAssessments() {
        String search = searchField.getText().trim();
        tableModel.setRowCount(0);

        String sql = """
                SELECT r.assessment_id, a.system_name,
                       r.risk_category, r.likelihood,
                       r.impact, r.risk_score, r.assessment_date
                FROM risk_assessments r
                JOIN ai_systems a ON r.system_id = a.system_id
                WHERE a.system_name LIKE ?
                   OR r.risk_category LIKE ?
                ORDER BY r.assessment_id DESC
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String value = "%" + search + "%";
            statement.setString(1, value);
            statement.setString(2, value);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    addAssessmentRow(result);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Search failed: " + e.getMessage());
        }
    }

    // NEW ASSESSMENT FORM
    private void showAddDialog() {
        JDialog dialog = new JDialog(this, true);
        dialog.setTitle("AITAMS | New Risk Assessment");
        dialog.setSize(820, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());

        Color dark = new Color(35, 48, 65);
        Color teal = TEAL;

        // FORM HEADER
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(25, 32, 25, 32));

        JLabel brand = new JLabel("AITAMS  /  AI GOVERNANCE");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 11));
        brand.setForeground(teal);

        JLabel title = new JLabel("Create Risk Assessment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Evaluate and classify risks associated with an AI system.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(190, 210, 225));

        header.add(brand);
        header.add(Box.createVerticalStrut(12));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        // FORM CONTENT
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(28, 35, 28, 35));

        JComboBox<String> systemBox = new JComboBox<>();
        JComboBox<String> categoryBox = new JComboBox<>(
                new String[]{
                        "Data Privacy", "Security", "Bias & Fairness",
                        "Transparency", "Operational Risk",
                        "Reliability", "Other"
                });

        JComboBox<Integer> likelihoodBox = new JComboBox<>(
                new Integer[]{1, 2, 3, 4, 5});

        JComboBox<Integer> impactBox = new JComboBox<>(
                new Integer[]{1, 2, 3, 4, 5});

        styleAssessmentInput(systemBox);
        styleAssessmentInput(categoryBox);
        styleAssessmentInput(likelihoodBox);
        styleAssessmentInput(impactBox);

        // LOAD AI SYSTEMS
        String sql = """
                SELECT system_id, system_name
                FROM ai_systems
                ORDER BY system_name
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                systemBox.addItem(
                        result.getInt("system_id") + " - "
                                + result.getString("system_name"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    dialog, "Could not load AI systems: " + e.getMessage());
            return;
        }

        if (systemBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please register an AI system before creating an assessment.");
            return;
        }

        addAssessmentField(form, "AI SYSTEM", systemBox);
        addAssessmentField(form, "RISK CATEGORY", categoryBox);
        addAssessmentField(form, "LIKELIHOOD (1 - 5)", likelihoodBox);
        addAssessmentField(form, "IMPACT (1 - 5)", impactBox);

        // DYNAMIC RISK SUMMARY
        JPanel scorePanel = new JPanel(new GridLayout(1, 2, 15, 0));
        scorePanel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel scoreLabel = new JLabel("1");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));

        JLabel levelLabel = new JLabel("Low");
        levelLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel scoreDetails = new JPanel();
        scoreDetails.setOpaque(false);
        scoreDetails.setLayout(new BoxLayout(scoreDetails, BoxLayout.Y_AXIS));

        JLabel scoreTitle = new JLabel("CALCULATED RISK SCORE");
        scoreTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        scoreTitle.setForeground(new Color(0, 125, 115));

        scoreDetails.add(scoreTitle);
        scoreDetails.add(Box.createVerticalStrut(5));
        scoreDetails.add(scoreLabel);

        JPanel levelDetails = new JPanel();
        levelDetails.setOpaque(false);
        levelDetails.setLayout(new BoxLayout(levelDetails, BoxLayout.Y_AXIS));

        JLabel levelTitle = new JLabel("RISK LEVEL");
        levelTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        levelTitle.setForeground(new Color(0, 125, 115));

        levelDetails.add(levelTitle);
        levelDetails.add(Box.createVerticalStrut(10));
        levelDetails.add(levelLabel);

        scorePanel.add(scoreDetails);
        scorePanel.add(levelDetails);

        form.add(Box.createVerticalStrut(10));
        form.add(scorePanel);

        // AUTOMATIC SCORE AND COLOUR CALCULATION
        Runnable calculateScore = () -> {
            int likelihood = (Integer) likelihoodBox.getSelectedItem();
            int impact = (Integer) impactBox.getSelectedItem();

            int score = likelihood * impact;
            String level = getRiskLevel(score);

            scoreLabel.setText(String.valueOf(score));
            levelLabel.setText(level);

            Color panelColor;
            Color accentColor;

            if (score <= 4) {
                panelColor = new Color(220, 252, 231);
                accentColor = new Color(22, 163, 74);
            } else if (score <= 9) {
                panelColor = new Color(254, 249, 195);
                accentColor = new Color(202, 138, 4);
            } else if (score <= 16) {
                panelColor = new Color(255, 237, 213);
                accentColor = new Color(234, 88, 12);
            } else {
                panelColor = new Color(254, 226, 226);
                accentColor = new Color(220, 38, 38);
            }

            scorePanel.setBackground(panelColor);
            scoreLabel.setForeground(accentColor);
            levelLabel.setForeground(accentColor);
        };

        likelihoodBox.addActionListener(e -> calculateScore.run());
        impactBox.addActionListener(e -> calculateScore.run());
        calculateScore.run();

        // FOOTER
        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 15));
        footer.setBackground(Color.WHITE);

        JButton cancelButton = new JButton("CANCEL");
        JButton saveButton = new JButton("SAVE ASSESSMENT");

        styleAssessmentButton(
                cancelButton, new Color(235, 239, 244), dark);
        styleAssessmentButton(saveButton, teal, Color.WHITE);

        cancelButton.addActionListener(e -> dialog.dispose());

        saveButton.addActionListener(e -> {
            String selectedSystem = (String) systemBox.getSelectedItem();

            if (selectedSystem == null) {
                JOptionPane.showMessageDialog(
                        dialog, "Please select an AI system.");
                return;
            }

            int separator = selectedSystem.indexOf(" - ");
            int systemId = Integer.parseInt(
                    selectedSystem.substring(0, separator));

            int likelihood = (Integer) likelihoodBox.getSelectedItem();
            int impact = (Integer) impactBox.getSelectedItem();

            boolean saved = RiskAssessmentService.addAssessment(
                    systemId,
                    categoryBox.getSelectedItem().toString(),
                    likelihood,
                    impact
            );

            if (saved) {
                dialog.dispose();
                loadAssessments();

                JOptionPane.showMessageDialog(
                        this, "Risk assessment saved successfully!");
            } else {
                JOptionPane.showMessageDialog(
                        dialog, "Could not save the assessment.");
            }
        });

        footer.add(cancelButton);
        footer.add(saveButton);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // EDIT EXISTING RISK ASSESSMENT
private void showEditAssessmentDialog() {

    int selectedRow = assessmentTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this, "Please select an assessment to edit.");
        return;
    }

    int row = assessmentTable.convertRowIndexToModel(selectedRow);

    int assessmentId = (int) tableModel.getValueAt(row, 0);
    String currentSystem = tableModel.getValueAt(row, 1).toString();
    String currentCategory = tableModel.getValueAt(row, 2).toString();
    int currentLikelihood = (int) tableModel.getValueAt(row, 3);
    int currentImpact = (int) tableModel.getValueAt(row, 4);

    JDialog dialog = new JDialog(this, "AITAMS | Edit Assessment", true);
    dialog.setSize(600, 570);
    dialog.setLocationRelativeTo(this);
    dialog.setResizable(false);
    dialog.setLayout(new BorderLayout());

    JPanel form = new JPanel();
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
    form.setBackground(Color.WHITE);
    form.setBorder(new EmptyBorder(30, 35, 30, 35));

    JComboBox<String> systemBox = new JComboBox<>();
    JComboBox<String> categoryBox = new JComboBox<>(
            new String[]{
                    "Data Privacy", "Security", "Bias & Fairness",
                    "Transparency", "Operational Risk",
                    "Reliability", "Other"
            });

    JComboBox<Integer> likelihoodBox =
            new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});

    JComboBox<Integer> impactBox =
            new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});

    styleAssessmentInput(systemBox);
    styleAssessmentInput(categoryBox);
    styleAssessmentInput(likelihoodBox);
    styleAssessmentInput(impactBox);

    String sql = """
            SELECT system_id, system_name
            FROM ai_systems
            ORDER BY system_name
            """;

    try (Connection connection = DatabaseConnection.connect();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {
            systemBox.addItem(
                    result.getInt("system_id") + " - "
                            + result.getString("system_name"));
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
                dialog, "Could not load AI systems: " + e.getMessage());
        dialog.dispose();
        return;
    }

    for (int i = 0; i < systemBox.getItemCount(); i++) {
        if (systemBox.getItemAt(i).endsWith(" - " + currentSystem)) {
            systemBox.setSelectedIndex(i);
            break;
        }
    }

    categoryBox.setSelectedItem(currentCategory);
    likelihoodBox.setSelectedItem(currentLikelihood);
    impactBox.setSelectedItem(currentImpact);

    JLabel scoreLabel = new JLabel();
    scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

    Runnable updateScore = () -> {
        int score = (Integer) likelihoodBox.getSelectedItem()
                * (Integer) impactBox.getSelectedItem();

        scoreLabel.setText(
                "Risk Score: " + score + " | " + getRiskLevel(score));
    };

    likelihoodBox.addActionListener(e -> updateScore.run());
    impactBox.addActionListener(e -> updateScore.run());
    updateScore.run();

    addAssessmentField(form, "AI SYSTEM", systemBox);
    addAssessmentField(form, "RISK CATEGORY", categoryBox);
    addAssessmentField(form, "LIKELIHOOD (1 - 5)", likelihoodBox);
    addAssessmentField(form, "IMPACT (1 - 5)", impactBox);
    addAssessmentField(form, "UPDATED RISK SCORE", scoreLabel);

    JPanel footer = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 12, 15));
    footer.setBackground(Color.WHITE);

    JButton cancelButton = new JButton("CANCEL");
    JButton saveButton = new JButton("SAVE CHANGES");

    styleAssessmentButton(
            cancelButton, new Color(235, 239, 244), NAVY);
    styleAssessmentButton(saveButton, TEAL, Color.WHITE);

    cancelButton.addActionListener(e -> dialog.dispose());

    saveButton.addActionListener(e -> {

        String selectedSystem =
                (String) systemBox.getSelectedItem();

        if (selectedSystem == null) {
            JOptionPane.showMessageDialog(
                    dialog, "Please select an AI system.");
            return;
        }

        int separator = selectedSystem.indexOf(" - ");
        int systemId = Integer.parseInt(
                selectedSystem.substring(0, separator));

        int likelihood = (Integer) likelihoodBox.getSelectedItem();
        int impact = (Integer) impactBox.getSelectedItem();
        int score = likelihood * impact;

        String updateSql = """
                UPDATE risk_assessments
                SET system_id = ?,
                    risk_category = ?,
                    likelihood = ?,
                    impact = ?,
                    risk_score = ?
                WHERE assessment_id = ?
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(updateSql)) {

            statement.setInt(1, systemId);
            statement.setString(
                    2, categoryBox.getSelectedItem().toString());
            statement.setInt(3, likelihood);
            statement.setInt(4, impact);
            statement.setInt(5, score);
            statement.setInt(6, assessmentId);

            int updated = statement.executeUpdate();

            if (updated > 0) {
                dialog.dispose();
                loadAssessments();

                JOptionPane.showMessageDialog(
                        this, "Assessment updated successfully!");
            } else {
                JOptionPane.showMessageDialog(
                        dialog, "No assessment was updated.");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    dialog, "Update failed: " + ex.getMessage());
        }
    });

    footer.add(cancelButton);
    footer.add(saveButton);

    dialog.add(new JScrollPane(form), BorderLayout.CENTER);
    dialog.add(footer, BorderLayout.SOUTH);

    dialog.setVisible(true);
}
// DELETE RISK ASSESSMENT
private void deleteAssessment() {

    int selectedRow = assessmentTable.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Please select an assessment to delete.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int row = assessmentTable.convertRowIndexToModel(selectedRow);
    int assessmentId = (int) tableModel.getValueAt(row, 0);

    int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this risk assessment?\n"
                    + "This action cannot be undone.",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );

    if (confirmation != JOptionPane.YES_OPTION) {
        return;
    }

    String sql = """
            DELETE FROM risk_assessments
            WHERE assessment_id = ?
            """;

    try (Connection connection = DatabaseConnection.connect();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, assessmentId);

        int deleted = statement.executeUpdate();

        if (deleted > 0) {
            loadAssessments();

            JOptionPane.showMessageDialog(
                    this,
                    "Risk assessment deleted successfully!"
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Assessment could not be found."
            );
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
                this,
                "Deletion failed: " + e.getMessage()
        );
    }
}
    // COLOUR-CODED RISK LEVEL RENDERER
    private class RiskLevelRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            String level = value == null ? "" : value.toString();

            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setOpaque(true);

            if (isSelected) {
                setBackground(new Color(225, 242, 240));
                setForeground(NAVY);
                return this;
            }

            switch (level) {
                case "Low":
                    setBackground(new Color(220, 252, 231));
                    setForeground(new Color(22, 101, 52));
                    break;

                case "Medium":
                    setBackground(new Color(254, 249, 195));
                    setForeground(new Color(133, 100, 4));
                    break;

                case "High":
                    setBackground(new Color(255, 237, 213));
                    setForeground(new Color(194, 65, 12));
                    break;

                case "Critical":
                    setBackground(new Color(254, 226, 226));
                    setForeground(new Color(185, 28, 28));
                    break;

                default:
                    setBackground(Color.WHITE);
                    setForeground(NAVY);
            }

            return this;
        }
    }

    // SCORE RENDERER
    private class ScoreRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 14));

            if (isSelected) {
                setBackground(new Color(225, 242, 240));
                setForeground(NAVY);
                return this;
            }

            int score = value instanceof Number
                    ? ((Number) value).intValue() : 0;

            if (score <= 4) {
                setForeground(new Color(22, 163, 74));
            } else if (score <= 9) {
                setForeground(new Color(202, 138, 4));
            } else if (score <= 16) {
                setForeground(new Color(234, 88, 12));
            } else {
                setForeground(new Color(220, 38, 38));
            }

            setBackground(Color.WHITE);
            return this;
        }
    }

    // FORM FIELD DESIGN
    private void addAssessmentField(
            JPanel panel, String title, JComponent input) {

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(55, 70, 90));

        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        input.setPreferredSize(new Dimension(400, 42));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(7));
        panel.add(input);
        panel.add(Box.createVerticalStrut(18));
    }

    // INPUT DESIGN
    private void styleAssessmentInput(JComponent input) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        input.setForeground(new Color(35, 48, 65));
        input.setBackground(new Color(249, 251, 253));
    }

    // FOOTER BUTTON DESIGN
    private void styleAssessmentButton(
            JButton button, Color background, Color foreground) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(180, 43));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
