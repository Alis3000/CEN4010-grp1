package com.geektext.shoppingcart;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CartRepository {

    private final JdbcTemplate jdbc;

    public CartRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean userExists(int userId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE user_id = ?",
                Integer.class,
                userId
        );

        return count != null && count > 0;
    }

    public boolean bookExists(int bookId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM books WHERE book_id = ?",
                Integer.class,
                bookId
        );

        return count != null && count > 0;
    }

    public BigDecimal getSubtotal(int userId) {
        return jdbc.queryForObject("""
                SELECT COALESCE(SUM(b.price), 0.00)
                FROM cart_items c
                JOIN books b ON b.book_id = c.book_id
                WHERE c.user_id = ?
                """,
                BigDecimal.class,
                userId
        );
    }

    public List<CartBook> getBooks(int userId) {
        return jdbc.query("""
                SELECT b.book_id, b.title, b.price
                FROM cart_items c
                JOIN books b ON b.book_id = c.book_id
                WHERE c.user_id = ?
                ORDER BY b.book_id
                """,
                (row, rowNumber) -> new CartBook(
                        row.getInt("book_id"),
                        row.getString("title"),
                        row.getBigDecimal("price")
                ),
                userId
        );
    }

    public void addBook(int userId, int bookId) {
        jdbc.update("""
                INSERT INTO cart_items (user_id, book_id)
                VALUES (?, ?)
                """,
                userId,
                bookId
        );
    }

    public int removeBook(int userId, int bookId) {
        return jdbc.update("""
                DELETE FROM cart_items
                WHERE user_id = ? AND book_id = ?
                """,
                userId,
                bookId
        );
    }
}