
package com.aitams;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ComplianceService {

    public static boolean addComplianceCheck(
            int systemId,
            String regulation,
            String requirement,
            String status) {

        String sql = """
                INSERT INTO compliance_checks
                (system_id, regulation, requirement,
                 compliance_status, check_date)
                VALUES (?, ?, ?, ?, CURRENT_DATE)
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, systemId);
            statement.setString(2, regulation);
            statement.setString(3, requirement);
            statement.setString(4, status);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteComplianceCheck(int checkId) {

        String sql = """
                DELETE FROM compliance_checks
                WHERE check_id = ?
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, checkId);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
