package com.geektext.bookbrowsing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Book {

    private final int bookId;
    private final String isbn;
    private final String title;
    private final String description;
    private BigDecimal price;
    private final int authorId;
    private final String authorName;
    private final String genre;
    private final String publisher;
    private final int yearPublished;
    private final int copiesSold;

    public Book(int bookId, String isbn, String title, String description, BigDecimal price,
                int authorId, String authorName, String genre, String publisher,
                int yearPublished, int copiesSold) {
        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.description = description;
        this.price = price;
        this.authorId = authorId;
        this.authorName = authorName;
        this.genre = genre;
        this.publisher = publisher;
        this.yearPublished = yearPublished;
        this.copiesSold = copiesSold;
    }

    /** Reduces the price by the given percent (0 < percent <= 100), rounded to cents. */
    public void applyDiscount(BigDecimal percent) {
        BigDecimal fraction = percent.divide(BigDecimal.valueOf(100));
        this.price = price.multiply(BigDecimal.ONE.subtract(fraction))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public int getBookId() { return bookId; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }
    public String getGenre() { return genre; }
    public String getPublisher() { return publisher; }
    public int getYearPublished() { return yearPublished; }
    public int getCopiesSold() { return copiesSold; }
}