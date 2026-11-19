package com.geektext;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password_hash"));
        u.setFirstName(rs.getString("first_name"));
        u.setLastName(rs.getString("last_name"));
        u.setEmail(rs.getString("email"));
        u.setHomeAddress(rs.getString("home_address"));
        return u;
    };

    // 1. Create User
    public void saveUser(User user) {
        String sql = "INSERT INTO users (username, password_hash, first_name, last_name, email, home_address) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                user.getUsername(),
                user.getPassword(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getHomeAddress());
    }

    // 2. Retrieve User by Username
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, username);
        return users.isEmpty() ? null : users.get(0);
    }

    // 3. Update User (does NOT update email per Feature Checklist)
    public void updateUser(String username, User updated) {
        String sql = "UPDATE users SET first_name = COALESCE(?, first_name), " +
                "last_name = COALESCE(?, last_name), " +
                "password_hash = COALESCE(?, password_hash), " +
                "home_address = COALESCE(?, home_address) " +
                "WHERE username = ?";
        jdbcTemplate.update(sql,
                updated.getFirstName(),
                updated.getLastName(),
                updated.getPassword(),
                updated.getHomeAddress(),
                username);
    }

    // 4. Create Credit Card for User
    public void saveCreditCard(int userId, CreditCard card) {
        String rawNum = card.getCardNumber() != null ? card.getCardNumber().replaceAll("\\s+", "") : "0000";
        String lastFour = rawNum.length() >= 4 ? rawNum.substring(rawNum.length() - 4) : rawNum;
        String token = "tok_" + UUID.randomUUID().toString().replace("-", "");

        String sql = "INSERT INTO credit_cards (user_id, cardholder_name, payment_token, last_four, expiration_month, expiration_year) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                userId,
                card.getCardholderName(),
                token,
                lastFour,
                card.getExpirationMonth(),
                card.getExpirationYear());
    }
}
