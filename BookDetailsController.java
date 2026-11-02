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

    
    private static final List<BookDetails> bookDatabase = new ArrayList<>(); //Mock databases 
    private static final List<Author> authorDatabase = new ArrayList<>();

   
    @PostMapping
    public ResponseEntity<Void> createBook(@RequestBody BookDetails book) { //Administrator creates a book
        if (book == null || book.getIsbn() == null || book.getIsbn().isBlank()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST); //HTTP POST: /api/books
        }
        bookDatabase.add(book);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDetails> getBookByIsbn(@PathVariable String isbn) { //Retrieve a book's details by the ISBN
        for (BookDetails book : bookDatabase) {
            if (book.getIsbn().equalsIgnoreCase(isbn)) {
                return new ResponseEntity<>(book, HttpStatus.OK); //HTTP POST: /api/books
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    /**
     * 3. Administrator creates an author[cite: 8].
     * HTTP POST: /api/authors
     */
    @PostMapping("/authors")
    public ResponseEntity<Void> createAuthor(@RequestBody Author author) { //Administrator creates an author
        if (author == null || author.getAuthorId() == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST); //HTTP POST: /api/authors
        }
        authorDatabase.add(author);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

  
    @GetMapping("/authors/{authorId}/books")
    public ResponseEntity<List<BookDetails>> getBooksByAuthor(@PathVariable Long authorId) { //Retrieve a list of books associated with an author
        List<BookDetails> matchingBooks = bookDatabase.stream()
                .filter(b -> b.getAuthorId() != null && b.getAuthorId().equals(authorId)) //HTTP GET: /api/authors/{authorId}/books
                .collect(Collectors.toList());

        if (matchingBooks.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(matchingBooks, HttpStatus.OK);
    }
}