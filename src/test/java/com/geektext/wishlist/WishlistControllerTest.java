package com.geektext.wishlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class WishlistControllerTest {

    @Test
    void rejectsNonPositiveWishlistAndBookIds() {
        WishlistService service = mock(WishlistService.class);
        WishlistController controller = new WishlistController(service);

        ResponseStatusException wishlistException = assertThrows(
                ResponseStatusException.class,
                () -> controller.getWishlistBooks(0));
        ResponseStatusException bookException = assertThrows(
                ResponseStatusException.class,
                () -> controller.addBook(1, Map.of("bookId", 0)));

        assertEquals(HttpStatus.BAD_REQUEST, wishlistException.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, bookException.getStatusCode());
        verifyNoInteractions(service);
    }
}