package com.geektext.service;

import com.geektext.exception.ResourceNotFoundException;
import com.geektext.model.Book;
import com.geektext.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookService {

    private static final int TOP_SELLER_LIMIT = 10;

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByGenre(String genre) {
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Genre must not be blank.");
        }
        return repository.findByGenre(genre.trim());
    }

    @Transactional(readOnly = true)
    public List<Book> getTopSellers() {
        return repository.findTopSellers(TOP_SELLER_LIMIT);
    }

    @Transactional(readOnly = true)
    public List<Book> getBooksByMinimumRating(double rating) {
        if (Double.isNaN(rating) || rating < 0.0 || rating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 0 and 5.");
        }
        return repository.findByMinimumRating(rating);
    }

    @Transactional
    public void discountBooksByPublisher(String publisher, BigDecimal percent) {
        if (publisher == null || publisher.isBlank()) {
            throw new IllegalArgumentException("Publisher must not be blank.");
        }
        if (percent == null || percent.signum() <= 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Discount percent must be greater than 0 and at most 100.");
        }
        List<Book> books = repository.findByPublisher(publisher.trim());
        if (books.isEmpty()) {
            throw new ResourceNotFoundException("No books found for publisher: " + publisher);
        }
        books.forEach(b -> b.applyDiscount(percent));
        repository.saveAll(books);
    }
}
