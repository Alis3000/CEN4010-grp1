package com.geektext.shoppingcart;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CartService {

    private final CartRepository repository;

    public CartService(CartRepository repository) {
        this.repository = repository;
    }

    public BigDecimal getSubtotal(int userId) {
        requireUser(userId);
        return repository.getSubtotal(userId);
    }

    public List<CartBook> getBooks(int userId) {
        requireUser(userId);
        return repository.getBooks(userId);
    }

    public void addBook(int userId, int bookId) {
        requireUser(userId);
        requirePositive(bookId, "Book ID");

        if (!repository.bookExists(bookId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found"
            );
        }

        try {
            repository.addBook(userId, bookId);
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book is already in the cart"
            );
        }
    }

    public void removeBook(int userId, int bookId) {
        requireUser(userId);
        requirePositive(bookId, "Book ID");

        int removed = repository.removeBook(userId, bookId);

        if (removed == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book is not in the cart"
            );
        }
    }

    private void requireUser(int userId) {
        requirePositive(userId, "User ID");

        if (!repository.userExists(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }
    }

    private void requirePositive(int id, String name) {
        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    name + " must be positive"
            );
        }
    }
}