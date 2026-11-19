package com.geektext;

/**
 * Represents a registered User in the GeekText application.
 * Maps to the users table in the MySQL database and stores account credentials and profile details.
 */
public class User {
    // Primary key identifier
    private Integer userId;      // Auto-incremented primary key in the users table

    // Required account credentials
    private String username;     // Unique username used to look up and update the user profile
    private String password;     // User password mapped to the password_hash column

    // Optional personal and contact fields
    private String firstName;    // User's first name
    private String lastName;     // User's last name
    private String email;        // User's email address (cannot be modified via profile update)
    private String homeAddress;  // User's physical street/mailing address

    /**
     * Default no-argument constructor required by Spring Boot / Jackson
     * to deserialize incoming JSON request bodies into a User object.
     */
    public User() {}

    // ==========================================
    //          GETTERS AND SETTERS
    // ==========================================

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHomeAddress() { return homeAddress; }
    public void setHomeAddress(String homeAddress) { this.homeAddress = homeAddress; }
}