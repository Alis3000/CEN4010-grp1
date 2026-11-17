package geektext;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookDetailsController {

    private final JdbcTemplate jdbcTemplate;

    public BookDetailsController(JdbcTemplate jdbcTemplate) { // Constructor based to align with shared database template
        this.jdbcTemplate = jdbcTemplate;
    }


    private final RowMapper<BookDetails> bookRowMapper = (rs, rowNum) -> new BookDetails( // RowMapper to match BookDetails with schema columns
            rs.getString("isbn"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getBigDecimal("price"),
            null,                   // author name string in case needed, or fetched with authorId
            rs.getString("genre"),
            rs.getString("publisher"),
            rs.getInt("year_published"),
            rs.getInt("copies_sold"),
            rs.getLong("author_id")
    );

    @PostMapping
    public ResponseEntity<Void> createBook(@RequestBody BookDetails book) { //To allow administrator to create a new book record in the database

        if (book == null || book.getIsbn() == null || book.getIsbn().isBlank()) {// Validate payload and required ISBN field
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        String sql = "INSERT INTO books (isbn, title, description, price, author_id, genre, publisher, year_published, copies_sold) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"; // SQL insert statement to match with schema.sql columns

        try {
            jdbcTemplate.update(sql,
                    book.getIsbn(),
                    book.getTitle(),
                    book.getDescription(),
                    book.getPrice(),
                    book.getAuthorId(),
                    book.getGenre(),
                    book.getPublisher(),
                    book.getYearPublished(),
                    book.getCopiesSold()
            );
            return new ResponseEntity<>(HttpStatus.CREATED);
        } catch (Exception e) {// Returns 400 Error Request in case of database constraint violation (like duplicate ISBN)
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDetails> getBookByIsbn(@PathVariable String isbn) {//To retrieve specific book details matching provided ISBN

        String sql = "SELECT * FROM books WHERE isbn = ?";
        try {
            BookDetails book = jdbcTemplate.queryForObject(sql, bookRowMapper, isbn);
            return new ResponseEntity<>(book, HttpStatus.OK);
        } catch (Exception e) {// Returns 404 Not Found if no book matches given ISBN
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/authors")
    public ResponseEntity<Void> createAuthor(@RequestBody Author author) {
        if (author == null || author.getFirstName() == null || author.getLastName() == null) {//Allows administrator to create a new author in database
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }// Validate required author fields

        String sql = "INSERT INTO authors (first_name, last_name, biography, publisher) VALUES (?, ?, ?, ?)";
        try {
            jdbcTemplate.update(sql,
                    author.getFirstName(),
                    author.getLastName(),
                    author.getBiography(),
                    author.getPublisher()
            );
            return new ResponseEntity<>(HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/authors/{authorId}/books")
    public ResponseEntity<List<BookDetails>> getBooksByAuthor(@PathVariable Long authorId) {//Retrieves list of all books associated with a specified author ID
        String sql = "SELECT * FROM books WHERE author_id = ?";
        List<BookDetails> matchingBooks = jdbcTemplate.query(sql, bookRowMapper, authorId);

        if (matchingBooks.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(matchingBooks, HttpStatus.OK);
    }
}