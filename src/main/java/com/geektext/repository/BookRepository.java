package com.geektext.repository;

import com.geektext.model.Book;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BookRepository {

    private static final String SELECT_BOOKS = """
            SELECT b.book_id, b.isbn, b.title, b.description, b.price, b.genre,
                   b.publisher, b.year_published, b.copies_sold,
                   a.author_id, a.first_name, a.last_name
            FROM books b
            JOIN authors a ON a.author_id = b.author_id
            """;

    private final JdbcTemplate jdbc;

    private final RowMapper<Book> bookMapper = (rs, rowNum) -> new Book(
            rs.getInt("book_id"),
            rs.getString("isbn"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getBigDecimal("price"),
            rs.getInt("author_id"),
            rs.getString("first_name") + " " + rs.getString("last_name"),
            rs.getString("genre"),
            rs.getString("publisher"),
            rs.getInt("year_published"),
            rs.getInt("copies_sold"));

    public BookRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Book> findByGenre(String genre) {
        return jdbc.query(
                SELECT_BOOKS + " WHERE LOWER(b.genre) = LOWER(?) ORDER BY b.title",
                bookMapper, genre);
    }

    public List<Book> findTopSellers(int limit) {
        return jdbc.query(
                SELECT_BOOKS + " ORDER BY b.copies_sold DESC, b.book_id ASC LIMIT ?",
                bookMapper, limit);
    }

    // The books table has no rating column, so average the ratings table per book.
    // Books with no ratings are not returned.
    public List<Book> findByMinimumRating(double rating) {
        return jdbc.query(
                SELECT_BOOKS + """
                        JOIN (SELECT book_id, AVG(rating * 1.0) AS avg_rating
                              FROM ratings
                              GROUP BY book_id) r ON r.book_id = b.book_id
                        WHERE r.avg_rating >= ?
                        ORDER BY r.avg_rating DESC, b.title
                        """,
                bookMapper, rating);
    }

    public List<Book> findByPublisher(String publisher) {
        return jdbc.query(
                SELECT_BOOKS + " WHERE LOWER(b.publisher) = LOWER(?)",
                bookMapper, publisher);
    }

    /** Saves the (discounted) price of each book. Only the price column is updated. */
    public void saveAll(List<Book> books) {
        jdbc.batchUpdate(
                "UPDATE books SET price = ? WHERE book_id = ?",
                books, books.size(),
                (ps, book) -> {
                    ps.setBigDecimal(1, book.getPrice());
                    ps.setInt(2, book.getBookId());
                });
    }
}