package main.java.com.tp27.bookservice.dto;

import java.math.BigDecimal;

/**
 * DTO pour les réponses d'emprunt.
 */
public class BorrowResponse {

    private Long bookId;
    private String title;
    private Integer stockLeft;
    private BigDecimal price;
    private String priceSource;
    private String message;

    public BorrowResponse() {
    }

    public BorrowResponse(Long bookId, String title, Integer stockLeft, BigDecimal price, String priceSource) {
        this.bookId = bookId;
        this.title = title;
        this.stockLeft = stockLeft;
        this.price = price;
        this.priceSource = priceSource;
    }

    // Static factory methods
    public static BorrowResponse success(Long bookId, String title, Integer stockLeft, BigDecimal price, String source) {
        BorrowResponse response = new BorrowResponse(bookId, title, stockLeft, price, source);
        response.setMessage("Emprunt réussi");
        return response;
    }

    public static BorrowResponse conflict(Long bookId, String title) {
        BorrowResponse response = new BorrowResponse();
        response.setBookId(bookId);
        response.setTitle(title);
        response.setMessage("Stock épuisé - emprunt impossible");
        return response;
    }

    public static BorrowResponse error(Long bookId, String message) {
        BorrowResponse response = new BorrowResponse();
        response.setBookId(bookId);
        response.setMessage(message);
        return response;
    }

    // Getters and Setters
    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getStockLeft() {
        return stockLeft;
    }

    public void setStockLeft(Integer stockLeft) {
        this.stockLeft = stockLeft;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getPriceSource() {
        return priceSource;
    }

    public void setPriceSource(String priceSource) {
        this.priceSource = priceSource;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

