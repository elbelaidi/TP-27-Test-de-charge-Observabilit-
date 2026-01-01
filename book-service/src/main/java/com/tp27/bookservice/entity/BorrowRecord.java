package main.java.com.tp27.bookservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité représentant un emprunt de livre.
 */
@Entity
@Table(name = "borrow_records")
public class BorrowRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long bookId;

    @Column(name = "borrowed_at")
    private LocalDateTime borrowedAt;

    @Column(name = "returned_at")
    private LocalDateTime returnedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BorrowStatus status = BorrowStatus.ACTIVE;

    public BorrowRecord() {
    }

    public BorrowRecord(Long bookId) {
        this.bookId = bookId;
        this.borrowedAt = LocalDateTime.now();
        this.status = BorrowStatus.ACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        if (borrowedAt == null) {
            borrowedAt = LocalDateTime.now();
        }
    }

    public enum BorrowStatus {
        ACTIVE,
        RETURNED
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDateTime getBorrowedAt() {
        return borrowedAt;
    }

    public void setBorrowedAt(LocalDateTime borrowedAt) {
        this.borrowedAt = borrowedAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }

    public BorrowStatus getStatus() {
        return status;
    }

    public void setStatus(BorrowStatus status) {
        this.status = status;
    }
}

