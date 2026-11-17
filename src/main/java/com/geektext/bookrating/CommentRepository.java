package com.geektext.bookrating;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CommentRepository {

    private final JdbcTemplate jdbc;

    public CommentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(int userId, int bookId, String comment) {
        jdbc.update("""
                INSERT INTO comments
                    (user_id, book_id, comment_text)
                VALUES (?, ?, ?)
                """,
                userId, bookId, comment);
    }

    public List<BookComment> getComments(int bookId) {
        return jdbc.query("""
                SELECT comment_id, user_id, book_id,
                       comment_text, created_at
                FROM comments
                WHERE book_id = ?
                ORDER BY created_at DESC, comment_id DESC
                """,
                (rs, rowNum) -> new BookComment(
                        rs.getInt("comment_id"),
                        rs.getInt("user_id"),
                        rs.getInt("book_id"),
                        rs.getString("comment_text"),
                        rs.getTimestamp("created_at")
                                .toLocalDateTime()
                ),
                bookId);
    }
}
