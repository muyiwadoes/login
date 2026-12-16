# Login Application

A Spring Boot login and registration application that uses JSP for its user interface and MySQL for data storage.

## Application Overview

The application provides:

- User registration and login.
- Session-based access control for the user page.
- BCrypt password hashing for newly registered accounts.
- Migration of legacy plaintext passwords to BCrypt after a successful login.
- Prepared SQL statements for database operations.
- Server-side validation of registration details.
- CSRF protection for POST requests.
- Session invalidation during logout.

## Database Setup

The application expects a MySQL database named `UserDB` and an `Employee` table.

**Execution note:** The following SQL statements must be entered in a MySQL client or database administration tool after connecting to the MySQL server. They are SQL statements, not Linux shell commands.

### 1. Create the Database

```sql
CREATE DATABASE UserDB
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE UserDB;
```

### 2. Create the Employee Table

The `Employee` table stores the registration details and password hash used by the application.

```sql
CREATE TABLE Employee (
    id INT UNSIGNED AUTO_INCREMENT NOT NULL,
    first_name VARCHAR(250),
    last_name VARCHAR(250),
    email VARCHAR(250),
    username VARCHAR(250),
    password VARCHAR(250),
    regdate TIMESTAMP,
    PRIMARY KEY (id)
);
```

The `id` column is the table's primary key. The application checks whether a username or email address already exists before inserting a new account. The table definition above does not itself enforce uniqueness for `username` or `email`. For production use, add unique constraints after checking and resolving any existing duplicate values.

### 3. Configure the Database Connection

The database connection is configured in:

`src/main/resources/application.properties`

The application reads the connection URL, username and password from these Spring properties:

```properties
spring.mvc.view.prefix=/pages/
spring.mvc.view.suffix=.jsp

# Replace <redacted> with the correct JDBC connection URL before use.
# Example format: jdbc:mysql://<host>:3306/UserDB
spring.datasource.url=<redacted>

# Replace <redacted> with the database username before use.
spring.datasource.username=<redacted>

# Replace <redacted> with the database password before use.
spring.datasource.password=<redacted>
```

Replace the placeholders with values for the target MySQL environment before starting the application. Keep real credentials out of source control. The JDBC URL must point to the `UserDB` database.

## Authentication and Security

### Password Handling

The application uses Spring Security's `PasswordEncoder` bean configured with `BCryptPasswordEncoder`.

- New passwords are hashed with BCrypt before being stored.
- During login, BCrypt hashes are verified using the password encoder.
- For legacy accounts whose stored password is still plaintext, the login controller supports verification of the submitted password against the legacy value. After a successful match, it replaces the stored value with a BCrypt hash.
- Registration enforces a minimum password length of 12 characters and a maximum of 72 UTF-8 bytes, consistent with the BCrypt input limit.

Passwords are not stored in plaintext for newly registered accounts. Existing legacy plaintext values should be migrated and removed.

### Session Management

The application implements its user-page access check using the `authenticatedUser` HTTP session attribute.

- After successful login, the username is stored in the session as `authenticatedUser`.
- The session ID is changed after successful authentication to reduce session-fixation risk.
- Requests to `/user` are redirected to `/login` when the session does not contain `authenticatedUser`.
- Logout is handled through a POST request and invalidates the current session.

The `/user` access check is implemented in `SessionController`. It is a custom session check; the current Spring Security configuration permits requests at the filter authorization level, so this should not be described as role-based or URL-rule authorization by Spring Security.

### CSRF Protection

CSRF protection is enabled in the Spring Security configuration. The login, registration and logout forms submit POST requests with the CSRF token included as a hidden form field. Keep CSRF protection enabled when changing form handling or security configuration.

### Database Security

The controllers use parameterized `PreparedStatement` queries for database reads and writes. This keeps submitted values separate from SQL syntax and helps prevent SQL injection.

The registration controller checks for an existing username or email before inserting a record. Because an application-level check alone can be affected by concurrent requests, enforce unique constraints on both fields in the database for production use.

Database connection values are read from `application.properties`. Supply valid credentials through a secure configuration process, restrict the database account to the permissions the application needs, and never commit real passwords or connection secrets to the repository. Database errors should be recorded in server-side logs rather than exposed to users.

## Prerequisites

- Java 11
- Apache Maven
- MySQL Server
- A MySQL database named `UserDB` with the `Employee` table created
- A MySQL account with the required permissions for the application

## Author

**Muyiwa Idowu**

GitHub: [@muyiwadoes](https://github.com/muyiwadoes)

Repository: [login](https://github.com/muyiwadoes/login)
