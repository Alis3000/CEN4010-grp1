-- Geek Text shared database structure
-- Intended for a NEW, empty database on MySQL 8.0.16 or later.
-- The shared Aiven database already contains these tables.
-- This script does not delete or replace existing tables.

CREATE DATABASE IF NOT EXISTS geek_text
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE geek_text;

-- USER PROFILES
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(255),
    home_address VARCHAR(500)
);

-- AUTHORS
CREATE TABLE authors (
    author_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    biography TEXT,
    publisher VARCHAR(200) NOT NULL
);

-- BOOK CATALOG
CREATE TABLE books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(13) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    author_id INT NOT NULL,
    genre VARCHAR(100) NOT NULL,
    publisher VARCHAR(200) NOT NULL,
    year_published SMALLINT NOT NULL,
    copies_sold INT NOT NULL DEFAULT 0,

    CONSTRAINT chk_books_price CHECK (price >= 0),
    CONSTRAINT chk_books_copies_sold CHECK (copies_sold >= 0),

    CONSTRAINT fk_books_author
        FOREIGN KEY (author_id) REFERENCES authors(author_id)
);

-- SHOPPING CART
CREATE TABLE cart_items (
    user_id INT NOT NULL,
    book_id INT NOT NULL,

    PRIMARY KEY (user_id, book_id),

    CONSTRAINT fk_cart_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT fk_cart_book
        FOREIGN KEY (book_id) REFERENCES books(book_id)
);

-- WISHLISTS
CREATE TABLE wishlists (
    wishlist_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    slot_number TINYINT NOT NULL,

    CONSTRAINT uq_wishlist_name UNIQUE (user_id, name),
    CONSTRAINT uq_wishlist_slot UNIQUE (user_id, slot_number),
    CONSTRAINT chk_wishlist_slot
        CHECK (slot_number BETWEEN 1 AND 3),

    CONSTRAINT fk_wishlist_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE wishlist_items (
    wishlist_id INT NOT NULL,
    book_id INT NOT NULL,

    PRIMARY KEY (wishlist_id, book_id),

    CONSTRAINT fk_wishlist_item_list
        FOREIGN KEY (wishlist_id) REFERENCES wishlists(wishlist_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_wishlist_item_book
        FOREIGN KEY (book_id) REFERENCES books(book_id)
);

-- RATINGS
CREATE TABLE ratings (
    rating_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    rating TINYINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_user_book_rating UNIQUE (user_id, book_id),
    CONSTRAINT chk_rating_range CHECK (rating BETWEEN 1 AND 5),

    CONSTRAINT fk_rating_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT fk_rating_book
        FOREIGN KEY (book_id) REFERENCES books(book_id)
);

-- COMMENTS
CREATE TABLE comments (
    comment_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    comment_text TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_comment_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT fk_comment_book
        FOREIGN KEY (book_id) REFERENCES books(book_id)
);

-- PURCHASE RECORDS
CREATE TABLE purchases (
    purchase_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    purchased_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_purchase_quantity CHECK (quantity > 0),
    CONSTRAINT chk_purchase_price CHECK (unit_price >= 0),

    CONSTRAINT fk_purchase_user
        FOREIGN KEY (user_id) REFERENCES users(user_id),

    CONSTRAINT fk_purchase_book
        FOREIGN KEY (book_id) REFERENCES books(book_id),

    INDEX idx_purchase_user_book (user_id, book_id)
);

-- SAVED PAYMENT REFERENCES
-- Store payment tokens, not full card numbers or CVVs.
CREATE TABLE credit_cards (
    card_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    cardholder_name VARCHAR(200) NOT NULL,
    payment_token VARCHAR(255) NOT NULL UNIQUE,
    last_four CHAR(4) NOT NULL,
    expiration_month TINYINT NOT NULL,
    expiration_year SMALLINT NOT NULL,

    CONSTRAINT chk_card_month
        CHECK (expiration_month BETWEEN 1 AND 12),

    CONSTRAINT fk_card_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
);
