package com.tp27.pricingservice.dto;

import java.math.BigDecimal;

/**
 * DTO pour les réponses de tarification.
 */
public class PricingResponse {

    private Long bookId;
    private BigDecimal price;
    private String currency;
    private String source;
    private long timestamp;

    public PricingResponse() {
        this.currency = "EUR";
        this.timestamp = System.currentTimeMillis();
    }

    public PricingResponse(Long bookId, BigDecimal price, String source) {
        this();
        this.bookId = bookId;
        this.price = price;
        this.source = source;
    }

    // Getters and Setters
    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}

