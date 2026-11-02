package geektext;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/books")
public class BookDetailsController {

    // Mock databases for demonstration in this branch
    private static final List<BookDetails> bookDatabase = new ArrayList<>();
    private static final List<Author> authorDatabase = new ArrayList<>();

    /**
     * 1. Administrator creates a book[cite: 8].
     * HTTP POST: /api/books
     */
    @PostMapping
    public ResponseEntity<Void> createBook(@RequestBody BookDetails book) {
        if (book == null || book.getIsbn() == null || book.getIsbn().isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        bookDatabase.add(book);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    /**
     * 2. Retrieve a book's details by the ISBN[cite: 8].
     * HTTP GET: /api/books/isbn/{isbn}
     */
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDetails> getBookByIsbn(@PathVariable String isbn) {
        for (BookDetails book : bookDatabase) {
            if (book.getIsbn().equalsIgnoreCase(isbn)) {
                return new ResponseEntity<>(book, HttpStatus.OK);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    /**
     * 3. Administrator creates an author[cite: 8].
     * HTTP POST: /api/authors
     */
    @PostMapping("/authors")
    public ResponseEntity<Void> createAuthor(@RequestBody Author author) {
        if (author == null || author.getAuthorId() == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        authorDatabase.add(author);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    /**
     * 4. Retrieve a list of books associated with an author[cite: 8].
     * HTTP GET: /api/authors/{authorId}/books
     */
    @GetMapping("/authors/{authorId}/books")
    public ResponseEntity<List<BookDetails>> getBooksByAuthor(@PathVariable Long authorId) {
        List<BookDetails> matchingBooks = bookDatabase.stream()
                .filter(b -> b.getAuthorId() != null && b.getAuthorId().equals(authorId))
                .collect(Collectors.toList());

        if (matchingBooks.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(matchingBooks, HttpStatus.OK);
    }
}