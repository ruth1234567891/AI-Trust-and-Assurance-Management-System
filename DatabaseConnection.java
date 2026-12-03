package com.aitams;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:aitams.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void main(String[] args) {
        try (Connection connection = connect()) {
            System.out.println("AITAMS database connected successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}