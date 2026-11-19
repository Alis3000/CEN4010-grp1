package com.geektext;

/**
 * Represents a payment credit card associated with a User in the GeekText application.
 * Maps to the credit_cards table in the MySQL database and stores tokenized payment details.
 */
public class CreditCard {
    // Primary and foreign key identifiers
    private Integer cardId;          // Auto-incremented primary key in credit_cards
    private Integer userId;          // Foreign key linking this card to a specific user

    // Cardholder and tokenized payment fields
    private String cardholderName;   // Full name printed on the credit card
    private String cardNumber;       // Raw card number received from JSON to derive paymentToken and lastFour
    private String paymentToken;     // Unique generated token stored instead of the raw card number
    private String lastFour;         // Last 4 digits of the card number for display/verification

    // Card expiration details
    private Integer expirationMonth; // Two-digit expiration month (1-12)
    private Integer expirationYear;  // Four-digit expiration year (e.g., 2028)

    /**
     * Default no-argument constructor required by Spring Boot / Jackson
     * to deserialize incoming JSON request bodies into a CreditCard object.
     */
    public CreditCard() {}

    // ==========================================
    //          GETTERS AND SETTERS
    // ==========================================

    public Integer getCardId() { return cardId; }
    public void setCardId(Integer cardId) { this.cardId = cardId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getCardholderName() { return cardholderName; }
    public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getPaymentToken() { return paymentToken; }
    public void setPaymentToken(String paymentToken) { this.paymentToken = paymentToken; }

    public String getLastFour() { return lastFour; }
    public void setLastFour(String lastFour) { this.lastFour = lastFour; }

    public Integer getExpirationMonth() { return expirationMonth; }
    public void setExpirationMonth(Integer expirationMonth) { this.expirationMonth = expirationMonth; }

    public Integer getExpirationYear() { return expirationYear; }
    public void setExpirationYear(Integer expirationYear) { this.expirationYear = expirationYear; }
}