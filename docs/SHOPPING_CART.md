# Shopping Cart Management

Feature owner: Marie Andre

## Implementation

- CartController: accepts HTTP requests.
- CartService: validates IDs and handles missing records and duplicates.
- CartRepository: runs SQL using JdbcTemplate.
- CartBook: represents book information returned in cart responses.

Uses the existing users, books, and cart_items tables.
Each book can appear once per user's cart.

## Run

Follow docs/SETUP.md to configure the database connection.
Run GeekTextApplication.

The examples below use http://localhost:8081.
Replace the example customer and book IDs with valid test IDs.

## Endpoints

| Method | Path | Successful response |
|---|---|---|
| GET | /api/carts/{userId}/subtotal | 200 with the subtotal |
| POST | /api/carts/{userId}/books/{bookId} | 201 with no body |
| GET | /api/carts/{userId}/books | 200 with a JSON array |
| DELETE | /api/carts/{userId}/books/{bookId} | 204 with no body |

### Get subtotal

```powershell
curl.exe -i http://localhost:8081/api/carts/1/subtotal
```

Example response body:

```json
25.00
```

### Add a book

```powershell
curl.exe -i -X POST http://localhost:8081/api/carts/1/books/3
```

### View cart books

```powershell
curl.exe -i http://localhost:8081/api/carts/1/books
```

Example response body:

```json
[
  {"bookId": 1, "title": "Java Basics", "price": 10.00},
  {"bookId": 2, "title": "Database Fundamentals", "price": 15.00}
]
```

### Remove a book

```powershell
curl.exe -i -X DELETE http://localhost:8081/api/carts/1/books/3
```

Removing a cart entry does not delete the book from the catalog.

## Error responses

- 400: invalid ID, such as zero, a negative number, or nonnumeric input.
- 404: requested user or book does not exist, or the book being removed is absent from the cart.
- 409: book is already in the cart.
- 405: the URL is called using an unsupported HTTP method.

## Verification completed

- Retrieved cart books and subtotal.
- Added a book and verified the updated cart and subtotal.
- Removed the book and verified the original cart and subtotal.
- Confirmed duplicate additions are rejected.
- Confirmed invalid IDs and missing records are rejected.

Empty-cart behavior still needs verification:
- An existing user's empty cart should return [].
- Its subtotal should return 0.00.

## Integration

The team must verify the feature in the combined application against Aiven.

Customer ownership checks must be connected to the team's authentication
approach. A user ID in the URL alone does not authenticate the caller.

HTTPS must be configured for the final deployed API.
