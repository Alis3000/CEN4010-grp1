package com.geektext.shoppingcart;

import java.math.BigDecimal;

public class CartBook {

    private final int bookId;
    private final String title;
    private final BigDecimal price;

    public CartBook(int bookId, String title, BigDecimal price) {
        this.bookId = bookId;
        this.title = title;
        this.price = price;
    }

    public int getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getPrice() {
        return price;
    }
}