
package com.aitams;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AISystemService {

    // Register a new AI system
    public static boolean addSystem(
            String systemName,
            String description,
            String owner,
            String purpose,
            String riskLevel,
            String status) {

        String sql = """
                INSERT INTO ai_systems
                (system_name, description, owner, purpose, risk_level, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, systemName);
            statement.setString(2, description);
            statement.setString(3, owner);
            statement.setString(4, purpose);
            statement.setString(5, riskLevel);
            statement.setString(6, status);

            statement.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Error adding AI system:");
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all AI systems
    public static ResultSet getAllSystems() throws SQLException {

        Connection connection = DatabaseConnection.connect();

        Statement statement = connection.createStatement();

        return statement.executeQuery(
                "SELECT * FROM ai_systems ORDER BY system_id DESC"
        );
    }

    // Update an existing AI system
    public static boolean updateSystem(
            int systemId,
            String systemName,
            String description,
            String owner,
            String purpose,
            String riskLevel,
            String status) {

        String sql = """
                UPDATE ai_systems
                SET system_name = ?,
                    description = ?,
                    owner = ?,
                    purpose = ?,
                    risk_level = ?,
                    status = ?
                WHERE system_id = ?
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, systemName);
            statement.setString(2, description);
            statement.setString(3, owner);
            statement.setString(4, purpose);
            statement.setString(5, riskLevel);
            statement.setString(6, status);
            statement.setInt(7, systemId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating AI system:");
            e.printStackTrace();
            return false;
        }
    }

    // Delete an AI system
    public static boolean deleteSystem(int systemId) {

        String sql = "DELETE FROM ai_systems WHERE system_id = ?";

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, systemId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting AI system:");
            e.printStackTrace();
            return false;
        }
    }
}
