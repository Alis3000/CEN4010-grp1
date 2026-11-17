
package com.geektext.wishlist;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WishlistController {

    private final WishlistService service;

    public WishlistController(WishlistService service) {
        this.service = service;
    }

    // GET: View a user's wishlists
    @GetMapping("/users/{userId}/wishlists")
    public List<Map<String, Object>> getWishlists(
            @PathVariable int userId) {

        validateId(userId);
        return service.getWishlists(userId);
    }

    // POST: Create a wishlist
    @PostMapping("/users/{userId}/wishlists")
    @ResponseStatus(HttpStatus.CREATED)
    public void createWishlist(
            @PathVariable int userId,
            @RequestBody Map<String, String> request) {

        validateId(userId);

        service.createWishlist(userId, request.get("name"));
    }

    // GET: View books in a wishlist
    @GetMapping("/wishlists/{wishlistId}/books")
    public List<Map<String, Object>> getWishlistBooks(
            @PathVariable int wishlistId) {

        validateId(wishlistId);
        return service.getWishlistBooks(wishlistId);
    }

    // POST: Add a book to a wishlist
    @PostMapping("/wishlists/{wishlistId}/books")
    @ResponseStatus(HttpStatus.CREATED)
    public void addBook(
            @PathVariable int wishlistId,
            @RequestBody Map<String, Integer> request) {

        validateId(wishlistId);

        Integer bookId = request.get("bookId");

        if (bookId == null || bookId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid book ID");
        }

        service.addBook(wishlistId, bookId);
    }

    // DELETE: Move a book from a wishlist into the owner's cart.
    @DeleteMapping("/wishlists/{wishlistId}/books/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void moveBookToCart(
            @PathVariable int wishlistId,
            @PathVariable int bookId) {

        validateId(wishlistId);
        validateId(bookId);

        service.moveBookToCart(wishlistId, bookId);
    }

    private void validateId(int id) {
        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ID must be positive");
        }
    }
}
