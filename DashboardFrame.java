
package com.aitams;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private boolean darkMode = false;

    private Color background;
    private Color surface;
    private Color sidebarColor;
    private Color textColor;
    private Color mutedColor;
    private final Color navy = new Color(13, 31, 58);
    private final Color teal = new Color(0, 190, 170);

    private JPanel mainPanel;
    private JPanel sidebar;
    private JPanel content;
    private JPanel header;
    private JButton themeButton;

    public DashboardFrame() {
        setTitle("AITAMS | Management Dashboard");
        setSize(1200, 760);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildInterface();
    }

    private void setThemeColors() {
        if (darkMode) {
            background = new Color(18, 25, 39);
            surface = new Color(30, 41, 59);
            sidebarColor = new Color(13, 31, 58);
            textColor = new Color(240, 245, 250);
            mutedColor = new Color(165, 180, 200);
        } else {
            background = new Color(242, 246, 251);
            surface = Color.WHITE;
            sidebarColor = new Color(20, 45, 77);
            textColor = new Color(25, 39, 58);
            mutedColor = new Color(110, 125, 145);
        }
    }

    private void buildInterface() {

        setThemeColors();

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);

        createHeader();
        createSidebar();
        createContent();

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(content, BorderLayout.CENTER);

        setContentPane(mainPanel);
        revalidate();
        repaint();
    }

    private void createHeader() {

        header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(
                new EmptyBorder(15, 28, 15, 28)
        );

        JPanel branding = new JPanel();
        branding.setOpaque(false);
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("AITAMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "AI TRUST & ASSURANCE MANAGEMENT SYSTEM"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subtitle.setForeground(new Color(190, 210, 225));

        branding.add(logo);
        branding.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 8));
        actions.setOpaque(false);

        themeButton = new JButton(
                darkMode ? "☀  Light Mode" : "☾  Dark Mode"
        );

        styleHeaderButton(themeButton);
        themeButton.addActionListener(e -> {
            darkMode = !darkMode;
            buildInterface();
        });

        JLabel admin = new JLabel("●  ADMINISTRATOR");
        admin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        admin.setForeground(teal);

        actions.add(themeButton);
        actions.add(admin);

        header.add(branding, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
    }

    private void styleHeaderButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(38, 65, 95));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void createSidebar() {

        sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(28, 16, 20, 16));

        JLabel menuTitle = new JLabel("WORKSPACE");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuTitle.setForeground(new Color(160, 185, 210));
        menuTitle.setBorder(new EmptyBorder(0, 12, 20, 0));

        sidebar.add(menuTitle);

       addMenuButton("🏠", "Dashboard", true);
addMenuButton("🤖", "AI Systems", false);
addMenuButton("🛡️", "Risk Assessments", false);
addMenuButton("📋", "Compliance", false);
addMenuButton("⚠️", "Incidents", false);
addMenuButton("📊", "Audit Logs", false);

        sidebar.add(Box.createVerticalGlue());

       JButton logout = new JButton("🚪   LOG OUT");
logout.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(165, 55, 70));
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);
        logout.setMaximumSize(new Dimension(205, 43));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);

        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(logout);
    }

    private void addMenuButton(
            String icon, String name, boolean selected) {

        JButton button = new JButton(icon + "    " + name);
button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(205, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setForeground(Color.WHITE);
        button.setBackground(
                selected ? new Color(0, 135, 130) : sidebarColor
        );


  
button.addActionListener(e -> {

    if (name.equals("AI Systems")) {

        AISystemsFrame systemsFrame = new AISystemsFrame();
        systemsFrame.setVisible(true);

    } else if (name.equals("Risk Assessments")) {

        RiskAssessmentsFrame riskFrame =
                new RiskAssessmentsFrame();
        riskFrame.setVisible(true);

    } else if (name.equals("Compliance")) {

        ComplianceFrame complianceFrame =
                new ComplianceFrame();
        complianceFrame.setVisible(true);

    } else if (name.equals("Incidents")) {

        IncidentFrame incidentFrame = new IncidentFrame();
        incidentFrame.setVisible(true);

    } else if (name.equals("Audit Logs")) {

        AuditLogsFrame auditFrame = new AuditLogsFrame();
        auditFrame.setVisible(true);

    } else if (name.equals("Dashboard")) {

        JOptionPane.showMessageDialog(
                this,
                "You are already on the Dashboard."
        );

    } else {

        JOptionPane.showMessageDialog(
                this,
                name + " module will be developed next."
        );
    }
});


        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private void createContent() {

        content = new JPanel(new BorderLayout(0, 25));
        content.setBackground(background);
        content.setBorder(new EmptyBorder(35, 35, 35, 35));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(textColor);

        JLabel description = new JLabel(
                "Monitor your AI governance, risks and assurance activities."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(mutedColor);

        top.add(heading);
        top.add(Box.createVerticalStrut(8));
        top.add(description);

        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setOpaque(false);

        cards.add(createCard(
       "🤖", "AI SYSTEMS",
        String.valueOf(getDatabaseCount(
                "SELECT COUNT(*) FROM ai_systems")),
        "Registered AI applications", navy
));

cards.add(createCard(
        "🛡️", "RISK ASSESSMENTS",
        String.valueOf(getDatabaseCount(
                "SELECT COUNT(*) FROM risk_assessments")),
        "Risk evaluations recorded", teal
));

      cards.add(createCard(
        	
"📋", "COMPLIANCE CHECKS",
        String.valueOf(getDatabaseCount(
                "SELECT COUNT(*) FROM compliance_checks")),
        "Compliance records", new Color(220, 150, 45)
));

cards.add(createCard(
       	
"⚠️", "INCIDENTS",
        String.valueOf(getDatabaseCount(
                "SELECT COUNT(*) FROM incidents")),
        "Reported AI incidents", new Color(195, 65, 80)
));

        JPanel lower = new JPanel(new GridLayout(1, 2, 20, 0));
        lower.setOpaque(false);

       lower.add(createInfoPanel(
        "Risk Distribution",
        "Low: " + getRiskCount(1, 4)
        + "\nMedium: " + getRiskCount(5, 9)
        + "\nHigh: " + getRiskCount(10, 16)
        + "\nCritical: " + getRiskCount(17, 25)
));

        lower.add(createInfoPanel(
                "System Status",
                "Database: Connected\nAuthentication: Enabled\nMonitoring: Ready"
        ));

        JPanel center = new JPanel(new BorderLayout(0, 22));
        center.setOpaque(false);
        center.add(cards, BorderLayout.CENTER);
        center.add(lower, BorderLayout.SOUTH);

        content.add(top, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
    }

    // COUNT ASSESSMENTS BY RISK SCORE
private int getRiskCount(int minimum, int maximum) {

    String sql = """
            SELECT COUNT(*)
            FROM risk_assessments
            WHERE risk_score BETWEEN ? AND ?
            """;

    try (java.sql.Connection connection =
                 DatabaseConnection.connect();
         java.sql.PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, minimum);
        statement.setInt(2, maximum);

        try (java.sql.ResultSet result =
                     statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

    } catch (java.sql.SQLException e) {
        System.out.println(e.getMessage());
    }

    return 0;
}
    // DATABASE STATISTICS
private int getDatabaseCount(String sql) {

    try (java.sql.Connection connection =
                 DatabaseConnection.connect();
         java.sql.PreparedStatement statement =
                 connection.prepareStatement(sql);
         java.sql.ResultSet result = statement.executeQuery()) {

        if (result.next()) {
            return result.getInt(1);
        }

    } catch (java.sql.SQLException e) {
        System.out.println(
                "Could not load dashboard statistics: "
                        + e.getMessage());
    }

    return 0;
}

    private JPanel createCard(
            String icon,
            String title,
            String number,
            String description,
            Color accent) {

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(surface);

        card.setBorder(new CompoundBorder(
                new LineBorder(
                        darkMode ? new Color(55, 70, 90)
                                : new Color(225, 232, 240),
                        1,
                        true
                ),
                new EmptyBorder(22, 22, 22, 22)
        ));

       JLabel iconLabel = new JLabel(icon);
iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 23));
iconLabel.setForeground(accent);
iconLabel.setBackground(new Color(235, 243, 248));
iconLabel.setOpaque(true);
iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
iconLabel.setVerticalAlignment(SwingConstants.CENTER);
iconLabel.setPreferredSize(new Dimension(52, 52));
iconLabel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(mutedColor);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLabel, BorderLayout.WEST);
        top.add(iconLabel, BorderLayout.EAST);

        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 39));
        numberLabel.setForeground(accent);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descriptionLabel.setForeground(mutedColor);

        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(numberLabel);
        details.add(Box.createVerticalStrut(6));
        details.add(descriptionLabel);

        card.add(top, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);

        return card;
    }

    private JPanel createInfoPanel(String title, String details) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(surface);
        panel.setBorder(new CompoundBorder(
                new LineBorder(
                        darkMode ? new Color(55, 70, 90)
                                : new Color(225, 232, 240),
                        1,
                        true
                ),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(textColor);

        JTextArea text = new JTextArea(details);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        text.setForeground(mutedColor);
        text.setBackground(surface);
        text.setEditable(false);
        text.setOpaque(false);
        text.setLineWrap(true);
        text.setBorder(new EmptyBorder(12, 0, 0, 0));

        panel.add(heading);
        panel.add(text);

        return panel;
    }
}
