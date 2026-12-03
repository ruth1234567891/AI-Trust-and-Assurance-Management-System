
package com.aitams;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RiskAssessmentService {

    public static boolean addAssessment(
            int systemId,
            String riskCategory,
            int likelihood,
            int impact) {

        int riskScore = likelihood * impact;

        String sql = """
                INSERT INTO risk_assessments
                (system_id, risk_category, likelihood,
                 impact, risk_score, assessment_date)
                VALUES (?, ?, ?, ?, ?, CURRENT_DATE)
                """;

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, systemId);
            statement.setString(2, riskCategory);
            statement.setInt(3, likelihood);
            statement.setInt(4, impact);
            statement.setInt(5, riskScore);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
