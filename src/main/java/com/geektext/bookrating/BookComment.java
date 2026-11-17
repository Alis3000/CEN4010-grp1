package com.geektext.bookrating;

import java.time.LocalDateTime;

public record BookComment(
        int commentId,
        int userId,
        int bookId,
        String commentText,
        LocalDateTime createdAt
) {
}
