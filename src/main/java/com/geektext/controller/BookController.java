
package com.geektext.controller;

import com.geektext.dto.DiscountRequest;
import com.geektext.model.Book;
import com.geektext.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    /** GET /api/books/genre/{genre} -> list of books in that genre */
    @GetMapping("/genre/{genre}")
    public List<Book> getBooksByGenre(@PathVariable String genre) {
        return service.getBooksByGenre(genre);
    }

    /** GET /api/books/top-sellers -> top 10 by copies sold, descending */
    @GetMapping("/top-sellers")
    public List<Book> getTopSellers() {
        return service.getTopSellers();
    }

    /** GET /api/books/rating/{rating} -> books with rating >= value */
    @GetMapping("/rating/{rating}")
    public List<Book> getBooksByMinimumRating(@PathVariable double rating) {
        return service.getBooksByMinimumRating(rating);
    }

    /** PATCH /api/books/discount  body: {"publisher":"...","discountPercent":10} -> 204 No Content */
    @PatchMapping("/discount")
    public ResponseEntity<Void> discountBooksByPublisher(@Valid @RequestBody DiscountRequest request) {
        service.discountBooksByPublisher(request.publisher(), request.discountPercent());
        return ResponseEntity.noContent().build();
    }
}
