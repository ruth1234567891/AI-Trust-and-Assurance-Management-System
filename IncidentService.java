
package com.aitams;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class IncidentService {

    public static boolean addIncident(
            int systemId,
            String title,
            String description,
            String severity,
            String status) {

        String sql = """
                INSERT INTO incidents
                (system_id, incident_title, description,
                 severity, incident_status, incident_date)
                VALUES (?, ?, ?, ?, ?, CURRENT_DATE)
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, systemId);
            statement.setString(2, title);
            statement.setString(3, description);
            statement.setString(4, severity);
            statement.setString(5, status);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteIncident(int incidentId) {

        String sql = """
                DELETE FROM incidents
                WHERE incident_id = ?
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, incidentId);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
