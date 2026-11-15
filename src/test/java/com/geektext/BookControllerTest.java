
package com.geektext;

import com.geektext.model.Book;
import com.geektext.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // rolls back the discount test so other tests see the original data
class BookControllerTest {

    @Autowired MockMvc mvc;
    @Autowired BookRepository repository;

    @Test
    void genre_isCaseInsensitive_andFiltersCorrectly() throws Exception {
        mvc.perform(get("/api/books/genre/programming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[?(@.genre != 'Programming')]").isEmpty());
    }

    @Test
    void genre_unknown_returnsEmptyList() throws Exception {
        mvc.perform(get("/api/books/genre/Cooking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void topSellers_returnsTenInDescendingOrder() throws Exception {
        mvc.perform(get("/api/books/top-sellers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].copiesSold").value(95000));
    }

    @Test
    void rating_returnsOnlyBooksAtOrAboveValue() throws Exception {
        mvc.perform(get("/api/books/rating/4.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.rating < 4.5)]").isEmpty())
                .andExpect(jsonPath("$.length()").value(7));
    }

    @Test
    void rating_outOfRange_returns400() throws Exception {
        mvc.perform(get("/api/books/rating/6"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/books/rating/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void discount_updatesAllBooksForPublisher() throws Exception {
        mvc.perform(patch("/api/books/discount")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"publisher\":\"Prentice Hall\",\"discountPercent\":25}"))
                .andExpect(status().isNoContent());

        List<Book> books = repository.findByPublisher("Prentice Hall");
        assertEquals(0, new BigDecimal("30.00").compareTo(books.get(0).getPrice()));
    }

    @Test
    void discount_invalidInputs() throws Exception {
        mvc.perform(patch("/api/books/discount").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"publisher\":\"Prentice Hall\",\"discountPercent\":150}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/books/discount").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"publisher\":\"\",\"discountPercent\":10}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/books/discount").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"publisher\":\"Nobody Press\",\"discountPercent\":10}"))
                .andExpect(status().isNotFound());
    }
}
