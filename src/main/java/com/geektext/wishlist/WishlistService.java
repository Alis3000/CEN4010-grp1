
package com.geektext.wishlist;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class WishlistService {

    private final JdbcTemplate jdbc;

    public WishlistService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Check if a user exists
    public boolean userExists(int userId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE user_id = ?",
                Integer.class,
                userId
        );

        return count != null && count > 0;
    }

    // Check if a book exists
    public boolean bookExists(int bookId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM books WHERE book_id = ?",
                Integer.class,
                bookId
        );

        return count != null && count > 0;
    }

    // Check if a wishlist exists
    public boolean wishlistExists(int wishlistId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM wishlists WHERE wishlist_id = ?",
                Integer.class,
                wishlistId
        );

        return count != null && count > 0;
    }

    // View all wishlists belonging to a user
    public List<Map<String, Object>> getWishlists(int userId) {

        if (!userExists(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        return jdbc.queryForList(
                "SELECT wishlist_id, user_id, name, slot_number " +
                        "FROM wishlists WHERE user_id = ? " +
                        "ORDER BY slot_number",
                userId
        );
    }

    // Create a wishlist with an available slot (1-3)
    public void createWishlist(int userId, String name) {

        if (!userExists(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        if (name == null || name.isBlank()
                || name.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid wishlist name");
        }

        List<Integer> usedSlots = jdbc.queryForList(
                "SELECT slot_number FROM wishlists WHERE user_id = ?",
                Integer.class,
                userId
        );

        for (int slot = 1; slot <= 3; slot++) {

            if (!usedSlots.contains(slot)) {
                try {
                    jdbc.update(
                            "INSERT INTO wishlists " +
                                    "(user_id, name, slot_number) " +
                                    "VALUES (?, ?, ?)",
                            userId, name, slot
                    );
                    return;

                } catch (DuplicateKeyException e) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Wishlist name or slot already exists");
                }
            }
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Maximum of three wishlists reached");
    }

    // View the books saved in a wishlist
    public List<Map<String, Object>> getWishlistBooks(int wishlistId) {

        if (!wishlistExists(wishlistId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Wishlist not found");
        }

        return jdbc.queryForList(
                "SELECT b.book_id, b.title, b.isbn, b.price " +
                        "FROM wishlist_items wi " +
                        "JOIN books b ON wi.book_id = b.book_id " +
                        "WHERE wi.wishlist_id = ? " +
                        "ORDER BY b.title",
                wishlistId
        );
    }

    // Add a book to a wishlist
    public void addBook(int wishlistId, int bookId) {

        if (!wishlistExists(wishlistId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Wishlist not found");
        }

        if (!bookExists(bookId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Book not found");
        }

        try {
            jdbc.update(
                    "INSERT INTO wishlist_items " +
                            "(wishlist_id, book_id) VALUES (?, ?)",
                    wishlistId, bookId
            );

                } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Book already in wishlist");
        }
    }

        // Move a book from a wishlist into its owner's cart.
        @Transactional
        public void moveBookToCart(int wishlistId, int bookId) {
                Integer userId;
                try {
                        userId = jdbc.queryForObject(
                                        "SELECT user_id FROM wishlists WHERE wishlist_id = ?",
                                        Integer.class,
                                        wishlistId
                        );
                } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Wishlist not found");
        }

        int rows = jdbc.update(
                "DELETE FROM wishlist_items " +
                        "WHERE wishlist_id = ? AND book_id = ?",
                wishlistId, bookId
        );

        if (rows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found in wishlist");
        }

                try {
                        jdbc.update(
                                        "INSERT INTO cart_items (user_id, book_id) VALUES (?, ?)",
                                        userId,
                                        bookId
                        );
                } catch (DuplicateKeyException e) {
                        // The book is already in the cart; it is still removed from the wishlist.
                }
    }
}
