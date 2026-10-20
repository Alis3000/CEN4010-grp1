package Bookstore;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Book {

    private int bookId;
    private String title;
    private String author;
    private String genre;
    private String isbn;
    private BigDecimal price;
    private int stockQuantity;

    // New information required for your feature
    private String publisher;
    private int copiesSold;
    private double rating;

    public Book(int bookId, String title, String author, String genre,
                String isbn, BigDecimal price, int stockQuantity,
                String publisher, int copiesSold, double rating) {

        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.isbn = isbn;
        this.price = price.setScale(2, RoundingMode.HALF_UP);
        this.stockQuantity = stockQuantity;
        this.publisher = publisher;
        this.copiesSold = copiesSold;
        this.rating = rating;
    }

    public int getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getIsbn() {
        return isbn;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getCopiesSold() {
        return copiesSold;
    }

    public double getRating() {
        return rating;
    }

    public void applyDiscount(BigDecimal discountPercent) {

        if (discountPercent == null
                || discountPercent.compareTo(BigDecimal.ZERO) < 0
                || discountPercent.compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Discount must be between 0 and 100."
            );
        }

        BigDecimal multiplier = BigDecimal.ONE.subtract(
                discountPercent.movePointLeft(2)
        );

        price = price.multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
