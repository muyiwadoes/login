package com.dpt.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private static final Logger logger =
            LoggerFactory.getLogger(RegisterController.class);

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final PasswordEncoder passwordEncoder;

    public RegisterController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Value("${spring.datasource.url}")
    private String databaseUrl;

    @Value("${spring.datasource.username}")
    private String databaseUsername;

    @Value("${spring.datasource.password}")
    private String databasePassword;

    @PostMapping("/register")
    public String register(
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("email") String email,
            @RequestParam("userName") String username,
            @RequestParam("password") String password,
            Model model) {

        if (isBlank(firstName) || isBlank(lastName)
                || isBlank(email) || isBlank(username)
                || isBlank(password)) {
            model.addAttribute("errorMessage",
                    "All registration fields are required.");
            return "register";
        }

        String normalizedFirstName = firstName.trim();
        String normalizedLastName = lastName.trim();
        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim();

        if (normalizedFirstName.length() > 250
                || normalizedLastName.length() > 250
                || normalizedUsername.length() > 250
                || normalizedEmail.length() > 250) {
            model.addAttribute("errorMessage",
                    "Registration fields must not exceed 250 characters.");
            return "register";
        }

        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            model.addAttribute("errorMessage",
                    "Enter a valid email address.");
            return "register";
        }

        if (password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            model.addAttribute("errorMessage",
                    "Password must contain at least 12 characters and must not exceed 72 UTF-8 bytes.");
            return "register";
        }

        String checkSql =
                "SELECT 1 FROM Employee WHERE username = ? OR email = ?";

        String insertSql =
                "INSERT INTO Employee "
                + "(first_name, last_name, email, username, password, regdate) "
                + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";

        try (Connection connection = DriverManager.getConnection(
                databaseUrl, databaseUsername, databasePassword)) {

            try (PreparedStatement checkStatement =
                    connection.prepareStatement(checkSql)) {

                checkStatement.setString(1, normalizedUsername);
                checkStatement.setString(2, normalizedEmail);

                try (ResultSet result = checkStatement.executeQuery()) {
                    if (result.next()) {
                        model.addAttribute("errorMessage",
                                "The username or email is already registered.");
                        return "register";
                    }
                }
            }

            try (PreparedStatement insertStatement =
                    connection.prepareStatement(insertSql)) {

                insertStatement.setString(1, normalizedFirstName);
                insertStatement.setString(2, normalizedLastName);
                insertStatement.setString(3, normalizedEmail);
                insertStatement.setString(4, normalizedUsername);
                insertStatement.setString(5, passwordEncoder.encode(password));

                insertStatement.executeUpdate();
            }

            model.addAttribute("successMessage",
                    "Registration successful. You can now log in.");
            return "login";

        } catch (SQLException exception) {
            if (exception.getSQLState() != null
                    && exception.getSQLState().startsWith("23")) {
                model.addAttribute("errorMessage",
                        "The username or email is already registered.");
                return "register";
            }

            logger.error("Database error during registration.", exception);
            model.addAttribute("errorMessage",
                    "Registration is temporarily unavailable. Please try again.");
            return "register";
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
