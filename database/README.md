# Geek Text Shared Database

This folder documents the team's shared MySQL database.

The live database is hosted on Aiven. These SQL files recreate
the initial structure and fictional sample data in a new database.

## Files

- schema.sql: Creates the 10 shared tables.
- sample-data.sql: Inserts fictional starter records.

## Connecting to the existing shared database

Use the server details, your individual database username and password,
and the CA certificate supplied by Marie.

Database name: geek_text

Use SSL with server identity verification.

Do not rerun schema.sql or sample-data.sql against the existing shared
database. The tables and sample records are already present.

Do not commit database passwords or private connection settings.

## Creating a separate development database

Use MySQL 8.0.16 or later.

1. Connect to a development server with no existing geek_text tables.
2. Run schema.sql using an account permitted to create the database.
3. Run sample-data.sql once, in a single connection/session.
4. Confirm the demo user's cart subtotal is 25.00.

These are initialization scripts, not migration scripts.
They do not upgrade an existing database.

## Feature responsibilities

| Owner | Feature | Main tables |
|---|---|---|
| Cree | Book browsing and sorting | books, ratings |
| Fariha | Book details | books, authors |
| Colleen | Profile management | users, credit_cards |
| Marie | Shopping cart | cart_items |
| Zade | Ratings and comments | ratings, comments, purchases |
| Johnny | Wishlists | wishlists, wishlist_items |

Each owner remains responsible for their Java implementation,
API routes, validation, and feature testing.

## Shared design decisions

- user_id and book_id are shared identifiers across features.
- A user's cart contains at most one entry for each book.
- Each user can have up to three wishlists with distinct names.
- Wishlist creation must assign an available slot_number from 1 to 3.
- Each user can submit one rating per book, from 1 to 5.
- Comments and ratings have separate tables and timestamps.
- Purchase eligibility must be checked by the API before accepting
  a rating or comment; the database does not enforce this check.
- Moving a wishlist book to the cart should use a transaction.
- The profile API must hash passwords and never return password hashes.
- The demo user's password field is a non-login placeholder.
- Saved cards use payment tokens and last-four digits.
  The sample token is fictional; payment processing is not implemented.
- Email update restrictions and other feature rules belong in the API.

## Coordinating changes

Discuss changes to shared fields before applying them.
Record future schema changes in separate SQL migration files and
update this documentation.

Do not delete other teammates' test data or recreate shared tables.

## Starter data

The initial data contains:

- 1 user
- 1 author
- 3 books
- 2 cart items
- 1 wishlist and 1 wishlist item
- 1 purchase
- 1 rating
- 1 comment
- 1 fictional saved card
