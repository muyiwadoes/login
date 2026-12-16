package com.dpt.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.MessageDigest;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private static final Logger logger =
            LoggerFactory.getLogger(LoginController.class);

    private final PasswordEncoder passwordEncoder;

    public LoginController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Value("${spring.datasource.url}")
    private String databaseUrl;

    @Value("${spring.datasource.username}")
    private String databaseUsername;

    @Value("${spring.datasource.password}")
    private String databasePassword;

    @PostMapping("/login")
    public String login(
            @RequestParam("userName") String username,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            model.addAttribute("errorMessage", "Invalid username or password.");
            return "login";
        }

        String normalizedUsername = username.trim();

        try (Connection connection = DriverManager.getConnection(
                databaseUrl, databaseUsername, databasePassword)) {

            String sql = "SELECT password FROM Employee WHERE username = ?";

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, normalizedUsername);

                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        model.addAttribute("errorMessage",
                                "Invalid username or password.");
                        return "login";
                    }

                    String storedPassword = result.getString("password");

                    if (!verifyPassword(password, storedPassword)) {
                        model.addAttribute("errorMessage",
                                "Invalid username or password.");
                        return "login";
                    }

                    // Upgrade legacy plaintext passwords after successful authentication.
                    if (!isBcryptHash(storedPassword)) {
                        updatePasswordHash(connection, normalizedUsername, password);
                    }
                }
            }

            // Rotate the session ID after successful authentication.
            request.changeSessionId();
            HttpSession session = request.getSession(true);
            session.setAttribute("authenticatedUser", normalizedUsername);
            return "redirect:/user";

        } catch (SQLException exception) {
            logger.error("Database error during login.", exception);
            model.addAttribute("errorMessage",
                    "Login is temporarily unavailable. Please try again.");
            return "login";
        }
    }

    private boolean verifyPassword(String suppliedPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }

        if (isBcryptHash(storedPassword)) {
            try {
                return passwordEncoder.matches(suppliedPassword, storedPassword);
            } catch (IllegalArgumentException exception) {
                return false;
            }
        }

        return MessageDigest.isEqual(
                suppliedPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                storedPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private boolean isBcryptHash(String value) {
        return value != null && value.matches("^\\$2[aby]\\$.*");
    }

    private void updatePasswordHash(
            Connection connection, String username, String password)
            throws SQLException {

        String sql = "UPDATE Employee SET password = ? WHERE username = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordEncoder.encode(password));
            statement.setString(2, username);
            statement.executeUpdate();
        }
    }
}
