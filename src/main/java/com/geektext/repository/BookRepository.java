package com.geektext.repository;

import com.geektext.model.Book;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Integer> {

    @Query("SELECT b FROM Book b WHERE LOWER(b.genre) = LOWER(:genre) ORDER BY b.title")
    List<Book> findByGenre(@Param("genre") String genre);

    @Query("SELECT b FROM Book b ORDER BY b.copiesSold DESC, b.bookId ASC")
    List<Book> findAllByCopiesSold(Pageable pageable);

    default List<Book> findTopSellers(int limit) {
        return findAllByCopiesSold(PageRequest.of(0, limit));
    }

    @Query("SELECT b FROM Book b WHERE b.rating >= :rating ORDER BY b.rating DESC, b.title")
    List<Book> findByMinimumRating(@Param("rating") double rating);

    @Query("SELECT b FROM Book b WHERE LOWER(b.publisher) = LOWER(:publisher)")
    List<Book> findByPublisher(@Param("publisher") String publisher);
}
