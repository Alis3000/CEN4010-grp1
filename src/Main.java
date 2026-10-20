import Bookstore.Book;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        ArrayList<Book> books = new ArrayList<>();

        books.add(new Book(
                1,
                "The Great Gatsby",
                "F. Scott Fitzgerald",
                "Fiction",
                "9780743273565",
                new BigDecimal("12.99"),
                10,
                "Demo Publisher A",
                150,
                4.2
        ));

        books.add(new Book(
                2,
                "The Hobbit",
                "J.R.R. Tolkien",
                "Fantasy",
                "9780547928227",
                new BigDecimal("14.99"),
                7,
                "Demo Publisher B",
                300,
                4.8
        ));

        books.add(new Book(
                3,
                "1984",
                "George Orwell",
                "Dystopian Fiction",
                "9780451524935",
                new BigDecimal("10.99"),
                12,
                "Demo Publisher A",
                250,
                4.6
        ));

        System.out.println("\nALL BOOKS");
        displayBooks(books);

        // Requirement 1: Retrieve books by genre
        System.out.println("\nBOOKS IN THE FANTASY GENRE");
        displayBooks(getBooksByGenre(books, "Fantasy"));

        // Requirement 2: Retrieve the top 10 sellers
        System.out.println("\nTOP SELLERS");
        displayBooks(getTopSellers(books));

        // Requirement 3: Retrieve books at or above a rating
        System.out.println("\nBOOKS RATED 4.5 OR HIGHER");
        displayBooks(getBooksByMinimumRating(books, 4.5));

        // Requirement 4: Discount all books from a publisher
        discountBooksByPublisher(
                books,
                "Demo Publisher A",
                new BigDecimal("10")
        );

        System.out.println("\nCATALOG AFTER PUBLISHER A'S 10% DISCOUNT");
        displayBooks(books);
    }

    public static List<Book> getBooksByGenre(
            List<Book> books, String genre) {

        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Genre is required.");
        }

        List<Book> matchingBooks = new ArrayList<>();

        for (Book book : books) {
            if (book.getGenre().equalsIgnoreCase(genre.trim())) {
                matchingBooks.add(book);
            }
        }

        return matchingBooks;
    }

    public static List<Book> getTopSellers(List<Book> books) {

        // Copy the catalog so its original order stays unchanged.
        List<Book> sortedBooks = new ArrayList<>(books);

        sortedBooks.sort(
                Comparator.comparingInt(Book::getCopiesSold)
                        .reversed()
                        .thenComparingInt(Book::getBookId)
        );

        int resultCount = Math.min(10, sortedBooks.size());

        return new ArrayList<>(
                sortedBooks.subList(0, resultCount)
        );
    }

    public static List<Book> getBooksByMinimumRating(
            List<Book> books, double minimumRating) {

        if (!Double.isFinite(minimumRating)
                || minimumRating < 0 || minimumRating > 5) {

            throw new IllegalArgumentException(
                    "Rating must be between 0 and 5."
            );
        }

        List<Book> matchingBooks = new ArrayList<>();

        for (Book book : books) {
            if (book.getRating() >= minimumRating) {
                matchingBooks.add(book);
            }
        }

        return matchingBooks;
    }

    public static void discountBooksByPublisher(
            List<Book> books,
            String publisher,
            BigDecimal discountPercent) {

        if (publisher == null || publisher.isBlank()) {
            throw new IllegalArgumentException(
                    "Publisher is required."
            );
        }

        if (discountPercent == null
                || discountPercent.compareTo(BigDecimal.ZERO) < 0
                || discountPercent.compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Discount must be between 0 and 100."
            );
        }

        for (Book book : books) {
            if (book.getPublisher()
                    .equalsIgnoreCase(publisher.trim())) {

                book.applyDiscount(discountPercent);
            }
        }
    }

    public static void displayBooks(List<Book> books) {

        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        for (Book book : books) {
            System.out.println("----------------------------");
            System.out.println("Title: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("Genre: " + book.getGenre());
            System.out.println("Publisher: " + book.getPublisher());
            System.out.println("Price: $" + book.getPrice());
            System.out.println("Copies sold: " + book.getCopiesSold());
            System.out.println("Rating: " + book.getRating());
        }
    }
}