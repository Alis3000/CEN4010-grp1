package geektext;

import java.math.BigDecimal;
import java.math.RoundingMode;


public class BookDetails { //Book Details feature for admin creation and ISBN lookups.
    private String isbn;
    private String title;
    private String description;
    private BigDecimal price;
    private String author;
    private String genre;
    private String publisher;
    private int yearPublished;
    private int copiesSold;
    private Long authorId; 

    public BookDetails(String isbn, String title, String description, BigDecimal price, 
                       String author, String genre, String publisher, int yearPublished, int copiesSold, Long authorId) {
        this.isbn = isbn;
        this.title = title;
        this.description = description;
        this.price = price != null ? price.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        this.author = author;
        this.genre = genre;
        this.publisher = publisher;
        this.yearPublished = yearPublished;
        this.copiesSold = copiesSold;
        this.authorId = authorId;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getYearPublished() {
        return yearPublished;
    }

    public int getCopiesSold() {
        return copiesSold;
    }

    public Long getAuthorId() {
        return authorId;
    }
}
