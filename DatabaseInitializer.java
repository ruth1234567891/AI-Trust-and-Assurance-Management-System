
package com.aitams;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void createTables() {

        String usersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL
                )
                """;

        String aiSystemsTable = """
                CREATE TABLE IF NOT EXISTS ai_systems (
                    system_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    system_name TEXT NOT NULL,
                    description TEXT,
                    owner TEXT,
                    purpose TEXT,
                    risk_level TEXT,
                    status TEXT
                )
                """;

        String riskAssessmentsTable = """
                CREATE TABLE IF NOT EXISTS risk_assessments (
                    assessment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    system_id INTEGER,
                    risk_category TEXT,
                    likelihood INTEGER,
                    impact INTEGER,
                    risk_score INTEGER,
                    assessment_date TEXT,
                    FOREIGN KEY (system_id) REFERENCES ai_systems(system_id)
                )
                """;

        String complianceChecksTable = """
                CREATE TABLE IF NOT EXISTS compliance_checks (
                    check_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    system_id INTEGER,
                    regulation TEXT,
                    requirement TEXT,
                    compliance_status TEXT,
                    check_date TEXT,
                    FOREIGN KEY (system_id) REFERENCES ai_systems(system_id)
                )
                """;

        String incidentsTable = """
                CREATE TABLE IF NOT EXISTS incidents (
                    incident_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    system_id INTEGER,
                    incident_title TEXT,
                    description TEXT,
                    severity TEXT,
                    incident_status TEXT,
                    incident_date TEXT,
                    FOREIGN KEY (system_id) REFERENCES ai_systems(system_id)
                )
                """;

        String auditLogsTable = """
                CREATE TABLE IF NOT EXISTS audit_logs (
                    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER,
                    action TEXT,
                    action_date TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(user_id)
                )
                """;

        try (Connection connection = DatabaseConnection.connect();
             Statement statement = connection.createStatement()) {

            statement.execute(usersTable);
            statement.execute(aiSystemsTable);
            statement.execute(riskAssessmentsTable);
            statement.execute(complianceChecksTable);
            statement.execute(incidentsTable);
            statement.execute(auditLogsTable);

            System.out.println("All AITAMS database tables created successfully!");

        } catch (SQLException e) {
            System.out.println("Error creating database tables:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        createTables();
    }
}
