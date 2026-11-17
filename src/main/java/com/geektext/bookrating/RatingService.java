
package com.geektext.bookrating;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RatingService {

    private final RatingRepository ratings;
    private final CommentRepository comments;
    private final JdbcTemplate jdbc;

    public RatingService(
            RatingRepository ratings,
            CommentRepository comments,
            JdbcTemplate jdbc
    ) {
        this.ratings = ratings;
        this.comments = comments;
        this.jdbc = jdbc;
    }

    private boolean exists(String table, String column, int id) {
        String sql = "SELECT COUNT(*) FROM " + table +
                     " WHERE " + column + " = ?";

        Integer count = jdbc.queryForObject(
                sql, Integer.class, id);

        return count != null && count > 0;
    }

    private void validateUserAndBook(int userId, int bookId) {
        if (userId <= 0 || bookId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User ID and book ID must be positive");
        }

        if (!exists("users", "user_id", userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        if (!exists("books", "book_id", bookId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Book not found");
        }
    }

    private void validatePurchase(int userId, int bookId) {
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*) FROM purchases
                WHERE user_id = ? AND book_id = ?
                """,
                Integer.class, userId, bookId);

        if (count == null || count == 0) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User must purchase this book first");
        }
    }

    public void addRating(
            int userId, int bookId, int rating
    ) {
        validateUserAndBook(userId, bookId);
        validatePurchase(userId, bookId);

        if (rating < 1 || rating > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rating must be between 1 and 5");
        }

        try {
            ratings.save(userId, bookId, rating);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User has already rated this book");
        }
    }

    public void addComment(
            int userId, int bookId, String comment
    ) {
        validateUserAndBook(userId, bookId);
        validatePurchase(userId, bookId);

        if (comment == null || comment.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Comment cannot be empty");
        }

        comments.save(userId, bookId, comment.trim());
    }

    public List<BookComment> getComments(int bookId) {
        validateBook(bookId);
        return comments.getComments(bookId);
    }

    public BigDecimal getAverageRating(int bookId) {
        validateBook(bookId);
        return ratings.getAverageRating(bookId);
    }

    private void validateBook(int bookId) {
        if (bookId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Book ID must be positive");
        }

        if (!exists("books", "book_id", bookId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Book not found");
        }
    }
}
