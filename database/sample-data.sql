-- Geek Text fictional starter data
-- Run ONCE after schema.sql on a NEW, empty database.
-- Do not rerun on the populated shared Aiven database.
-- Run the complete script in the same connection/session.
-- If an error occurs, stop and run ROLLBACK.

USE geek_text;

START TRANSACTION;

-- Fictional author
INSERT INTO authors (
    first_name, last_name, biography, publisher
)
VALUES (
    'Alex',
    'Morgan',
    'Fictional author used for project testing.',
    'Geek Text Press'
);

SET @author_id = LAST_INSERT_ID();

-- Sample books
INSERT INTO books (
    isbn, title, description, price, author_id,
    genre, publisher, year_published, copies_sold
)
VALUES
(
    '9780000000002',
    'Java Basics',
    'An introduction to Java programming.',
    10.00, @author_id, 'Programming',
    'Geek Text Press', 2025, 120
),
(
    '9780000000019',
    'Database Fundamentals',
    'An introduction to relational databases and SQL.',
    15.00, @author_id, 'Databases',
    'Geek Text Press', 2025, 85
),
(
    '9780000000026',
    'Spring Boot Essentials',
    'An introduction to building REST APIs.',
    20.00, @author_id, 'Programming',
    'Geek Text Press', 2026, 60
);

SET @java_book_id = (
    SELECT book_id FROM books WHERE isbn = '9780000000002'
);

SET @database_book_id = (
    SELECT book_id FROM books WHERE isbn = '9780000000019'
);

SET @spring_book_id = (
    SELECT book_id FROM books WHERE isbn = '9780000000026'
);

-- Demo user: this placeholder is NOT a usable password hash.
-- Application registration must generate real password hashes.
INSERT INTO users (
    username, password_hash, first_name, last_name, email
)
VALUES (
    'cart_demo',
    '!DEMO_ACCOUNT_LOGIN_DISABLED',
    'Demo',
    'User',
    'cart_demo@example.com'
);

SET @user_id = LAST_INSERT_ID();

-- Cart: subtotal should be 25.00
INSERT INTO cart_items (user_id, book_id)
VALUES
    (@user_id, @java_book_id),
    (@user_id, @database_book_id);

-- Wishlist
INSERT INTO wishlists (user_id, name, slot_number)
VALUES (@user_id, 'Read Later', 1);

SET @wishlist_id = LAST_INSERT_ID();

INSERT INTO wishlist_items (wishlist_id, book_id)
VALUES (@wishlist_id, @spring_book_id);

-- Fictional purchase for rating/comment testing
INSERT INTO purchases (user_id, book_id, quantity, unit_price)
VALUES (@user_id, @java_book_id, 1, 10.00);

INSERT INTO ratings (user_id, book_id, rating)
VALUES (@user_id, @java_book_id, 5);

INSERT INTO comments (user_id, book_id, comment_text)
VALUES (
    @user_id,
    @java_book_id,
    'A helpful introduction to Java.'
);

-- Fictional payment reference; cannot process payments
INSERT INTO credit_cards (
    user_id, cardholder_name, payment_token,
    last_four, expiration_month, expiration_year
)
VALUES (
    @user_id,
    'Demo User',
    'demo_token_cart_001',
    '4242',
    12,
    2030
);

COMMIT;

-- Verify the sample cart subtotal
SELECT
    u.username,
    COALESCE(SUM(b.price), 0.00) AS subtotal
FROM users u
LEFT JOIN cart_items c ON c.user_id = u.user_id
LEFT JOIN books b ON b.book_id = c.book_id
WHERE u.user_id = @user_id
GROUP BY u.user_id, u.username;
