
package com.aitams;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AuditService {

    public static boolean addLog(int userId, String action) {

        String sql = """
                INSERT INTO audit_logs
                (user_id, action, action_date)
                VALUES (?, ?, datetime('now'))
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, action);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Audit log error: " + e.getMessage());
            return false;
        }
    }
}
