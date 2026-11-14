package com.geektext.shoppingcart;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts/{userId}")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping("/subtotal")
    public BigDecimal getSubtotal(
            @PathVariable("userId") int userId) {

        return service.getSubtotal(userId);
    }

    @PostMapping("/books/{bookId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void addBook(
            @PathVariable("userId") int userId,
            @PathVariable("bookId") int bookId) {

        service.addBook(userId, bookId);
    }

    @GetMapping("/books")
    public List<CartBook> getBooks(
            @PathVariable("userId") int userId) {

        return service.getBooks(userId);
    }

    @DeleteMapping("/books/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBook(
            @PathVariable("userId") int userId,
            @PathVariable("bookId") int bookId) {

        service.removeBook(userId, bookId);
    }
}