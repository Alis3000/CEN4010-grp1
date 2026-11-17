package com.geektext.wishlist;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class WishlistServiceTest {

    private static final String WISHLIST_OWNER_QUERY =
            "SELECT user_id FROM wishlists WHERE wishlist_id = ?";
    private static final String REMOVE_WISHLIST_ITEM_QUERY =
            "DELETE FROM wishlist_items WHERE wishlist_id = ? AND book_id = ?";
    private static final String ADD_CART_ITEM_QUERY =
            "INSERT INTO cart_items (user_id, book_id) VALUES (?, ?)";
    private static final String USER_EXISTS_QUERY =
            "SELECT COUNT(*) FROM users WHERE user_id = ?";
    private static final String USER_WISHLISTS_QUERY =
            "SELECT wishlist_id, user_id, name, slot_number "
                    + "FROM wishlists WHERE user_id = ? ORDER BY slot_number";
    private static final String WISHLIST_SLOTS_QUERY =
            "SELECT slot_number FROM wishlists WHERE user_id = ?";
    private static final String CREATE_WISHLIST_QUERY =
            "INSERT INTO wishlists (user_id, name, slot_number) VALUES (?, ?, ?)";
    private static final String WISHLIST_EXISTS_QUERY =
            "SELECT COUNT(*) FROM wishlists WHERE wishlist_id = ?";
    private static final String BOOK_EXISTS_QUERY =
            "SELECT COUNT(*) FROM books WHERE book_id = ?";
    private static final String ADD_WISHLIST_ITEM_QUERY =
            "INSERT INTO wishlist_items (wishlist_id, book_id) VALUES (?, ?)";

    private static final int WISHLIST_ID = 8;
    private static final int USER_ID = 2;
    private static final int BOOK_ID = 25;

    @Mock
    private JdbcTemplate jdbc;

    private WishlistService service;

    @BeforeEach
    void setUp() {
        service = new WishlistService(jdbc);
    }

    @Test
    void moveBookToCartAddsToOwnersCartAndRemovesWishlistItem() {
        when(jdbc.queryForObject(WISHLIST_OWNER_QUERY, Integer.class, WISHLIST_ID))
                .thenReturn(USER_ID);
        when(jdbc.update(REMOVE_WISHLIST_ITEM_QUERY, WISHLIST_ID, BOOK_ID))
                .thenReturn(1);
        when(jdbc.update(ADD_CART_ITEM_QUERY, USER_ID, BOOK_ID)).thenReturn(1);

        service.moveBookToCart(WISHLIST_ID, BOOK_ID);

        InOrder calls = inOrder(jdbc);
        calls.verify(jdbc).queryForObject(
                WISHLIST_OWNER_QUERY, Integer.class, WISHLIST_ID);
        calls.verify(jdbc).update(REMOVE_WISHLIST_ITEM_QUERY, WISHLIST_ID, BOOK_ID);
        calls.verify(jdbc).update(ADD_CART_ITEM_QUERY, USER_ID, BOOK_ID);
    }

    @Test
    void moveBookToCartRemovesWishlistItemWhenAlreadyInCart() {
        when(jdbc.queryForObject(WISHLIST_OWNER_QUERY, Integer.class, WISHLIST_ID))
                .thenReturn(USER_ID);
        when(jdbc.update(REMOVE_WISHLIST_ITEM_QUERY, WISHLIST_ID, BOOK_ID))
                .thenReturn(1);
        when(jdbc.update(ADD_CART_ITEM_QUERY, USER_ID, BOOK_ID))
                .thenThrow(new DuplicateKeyException("already in cart"));

        assertDoesNotThrow(() -> service.moveBookToCart(WISHLIST_ID, BOOK_ID));

        verify(jdbc).update(REMOVE_WISHLIST_ITEM_QUERY, WISHLIST_ID, BOOK_ID);
    }

    @Test
    void moveBookToCartReturnsNotFoundWhenBookIsNotInWishlist() {
        when(jdbc.queryForObject(WISHLIST_OWNER_QUERY, Integer.class, WISHLIST_ID))
                .thenReturn(USER_ID);
        when(jdbc.update(REMOVE_WISHLIST_ITEM_QUERY, WISHLIST_ID, BOOK_ID))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.moveBookToCart(WISHLIST_ID, BOOK_ID));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(jdbc, never()).update(ADD_CART_ITEM_QUERY, USER_ID, BOOK_ID);
    }

    @Test
    void createWishlistRejectsUserWithThreeWishlists() {
        when(jdbc.queryForObject(USER_EXISTS_QUERY, Integer.class, USER_ID)).thenReturn(1);
        when(jdbc.queryForList(WISHLIST_SLOTS_QUERY, Integer.class, USER_ID))
                .thenReturn(List.of(1, 2, 3));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createWishlist(USER_ID, "Fourth list"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(jdbc, never()).update(eq(CREATE_WISHLIST_QUERY), eq(USER_ID),
                eq("Fourth list"), anyInt());
    }

    @Test
    void createWishlistMapsDuplicateNameToConflict() {
        when(jdbc.queryForObject(USER_EXISTS_QUERY, Integer.class, USER_ID)).thenReturn(1);
        when(jdbc.queryForList(WISHLIST_SLOTS_QUERY, Integer.class, USER_ID))
                .thenReturn(List.of());
        when(jdbc.update(CREATE_WISHLIST_QUERY, USER_ID, "Favorites", 1))
                .thenThrow(new DuplicateKeyException("duplicate wishlist name"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createWishlist(USER_ID, "Favorites"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void addBookMapsDuplicateWishlistItemToConflict() {
        when(jdbc.queryForObject(WISHLIST_EXISTS_QUERY, Integer.class, WISHLIST_ID))
                .thenReturn(1);
        when(jdbc.queryForObject(BOOK_EXISTS_QUERY, Integer.class, BOOK_ID)).thenReturn(1);
        when(jdbc.update(ADD_WISHLIST_ITEM_QUERY, WISHLIST_ID, BOOK_ID))
                .thenThrow(new DuplicateKeyException("duplicate wishlist item"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addBook(WISHLIST_ID, BOOK_ID));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

        @Test
        void getWishlistsReturnsRowsForExistingUser() {
                List<Map<String, Object>> wishlists = List.of(
                                Map.of("wishlist_id", 4, "user_id", USER_ID,
                                                "name", "Favorites", "slot_number", 1));
                when(jdbc.queryForObject(USER_EXISTS_QUERY, Integer.class, USER_ID)).thenReturn(1);
                when(jdbc.queryForList(USER_WISHLISTS_QUERY, USER_ID)).thenReturn(wishlists);

                assertEquals(wishlists, service.getWishlists(USER_ID));
        }

        @Test
        void moveBookToCartReturnsNotFoundWhenWishlistDoesNotExist() {
                when(jdbc.queryForObject(WISHLIST_OWNER_QUERY, Integer.class, WISHLIST_ID))
                                .thenThrow(new EmptyResultDataAccessException(1));

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> service.moveBookToCart(WISHLIST_ID, BOOK_ID));

                assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
                verify(jdbc, never()).update(REMOVE_WISHLIST_ITEM_QUERY, WISHLIST_ID, BOOK_ID);
        }
}