
package com.geektext.bookrating;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books/{bookId}")
public class FeedbackController {

    private final RatingService service;

    public FeedbackController(RatingService service) {
        this.service = service;
    }

    public record CommentRequest(
            int userId,
            String commentText
    ) {
    }

    @PostMapping("/ratings")
    public ResponseEntity<Void> createRating(
            @PathVariable int bookId,
            @RequestBody BookRating request
    ) {
        service.addRating(
                request.userId(),
                bookId,
                request.rating()
        );

        return ResponseEntity.status(
                HttpStatus.CREATED).build();
    }

    @PostMapping("/comments")
    public ResponseEntity<Void> createComment(
            @PathVariable int bookId,
            @RequestBody CommentRequest request
    ) {
        service.addComment(
                request.userId(),
                bookId,
                request.commentText()
        );

        return ResponseEntity.status(
                HttpStatus.CREATED).build();
    }

    @GetMapping("/comments")
    public List<BookComment> getComments(
            @PathVariable int bookId
    ) {
        return service.getComments(bookId);
    }

    @GetMapping("/ratings/average")
    public Map<String, BigDecimal> getAverageRating(
            @PathVariable int bookId
    ) {
        return Map.of(
                "averageRating",
                service.getAverageRating(bookId)
        );
    }
}
