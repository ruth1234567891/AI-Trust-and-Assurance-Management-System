
package com.aitams;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserService {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    // Hash a password securely using PBKDF2
    private static String hashPassword(String password, byte[] salt)
            throws Exception {

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    // Create a new user account
    public static boolean createUser(
            String fullName, String username, String password, String role) {

        if (password == null || password.length() < 8) {
            System.out.println("Password must contain at least 8 characters.");
            return false;
        }

        if (!role.equals("ADMIN") && !role.equals("ANALYST")) {
            System.out.println("Invalid user role.");
            return false;
        }

        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            String passwordHash = hashPassword(password, salt);

            String sql = """
                    INSERT INTO users (full_name, username, password, role)
                    VALUES (?, ?, ?, ?)
                    """;

            try (Connection connection = DatabaseConnection.connect();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, fullName);
                statement.setString(2, username);
                statement.setString(3, passwordHash);
                statement.setString(4, role);

                statement.executeUpdate();

                System.out.println("User account created successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Could not create user. Username may already exist.");
            return false;

        } catch (Exception e) {
            System.out.println("Password security error.");
            e.printStackTrace();
            return false;
        }
    }

    // Verify login details
    public static boolean authenticate(String username, String password) {

        String sql = "SELECT password FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return false;
                }

                String storedPassword = result.getString("password");
                String[] parts = storedPassword.split(":");

                byte[] salt = Base64.getDecoder().decode(parts[0]);
                String enteredHash = hashPassword(password, salt);

                return storedPassword.equals(enteredHash);
            }

        } catch (Exception e) {
            System.out.println("Login verification failed.");
            e.printStackTrace();
            return false;
        }
    }
}
