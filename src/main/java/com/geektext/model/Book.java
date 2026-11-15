package com.geektext.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int bookId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private String genre;

    @Column(nullable = false, unique = true)
    private String isbn;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private int stockQuantity;

    @Column(nullable = false)
    private String publisher;

    private int copiesSold;

    private double rating;

    @Column(length = 2000)
    private String description;      // used by Feature 4

    private Integer yearPublished;   // used by Feature 4

    protected Book() { } // required by JPA

    public Book(int bookId, String title, String author, String genre, String isbn,
                BigDecimal price, int stockQuantity, String publisher,
                int copiesSold, double rating) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.isbn = isbn;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.publisher = publisher;
        this.copiesSold = copiesSold;
        this.rating = rating;
    }

    /** Reduces the price by the given percent (0 < percent <= 100), rounded to cents. */
    public void applyDiscount(BigDecimal percent) {
        BigDecimal fraction = percent.divide(BigDecimal.valueOf(100));
        this.price = price.multiply(BigDecimal.ONE.subtract(fraction))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public String getIsbn() { return isbn; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public String getPublisher() { return publisher; }
    public int getCopiesSold() { return copiesSold; }
    public double getRating() { return rating; }
    public String getDescription() { return description; }
    public Integer getYearPublished() { return yearPublished; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public void setCopiesSold(int copiesSold) { this.copiesSold = copiesSold; }
    public void setRating(double rating) { this.rating = rating; }
    public void setDescription(String description) { this.description = description; }
    public void setYearPublished(Integer yearPublished) { this.yearPublished = yearPublished; }
}
