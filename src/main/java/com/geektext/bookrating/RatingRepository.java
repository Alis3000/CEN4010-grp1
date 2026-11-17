package com.geektext.bookrating;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RatingRepository {

    private final JdbcTemplate jdbc;

    public RatingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(int userId, int bookId, int rating) {
        jdbc.update("""
                INSERT INTO ratings (user_id, book_id, rating)
                VALUES (?, ?, ?)
                """,
                userId, bookId, rating);
    }

    public BigDecimal getAverageRating(int bookId) {
        BigDecimal average = jdbc.queryForObject("""
                SELECT AVG(rating)
                FROM ratings
                WHERE book_id = ?
                """,
                BigDecimal.class,
                bookId);

        if (average == null) {
            return BigDecimal.ZERO.setScale(2);
        }

        return average.setScale(2, RoundingMode.HALF_UP);
    }
}
