package main.java.com.tp27.bookservice.repository;

import com.tp27.bookservice.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour les opérations sur les emprunts.
 */
@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    /**
     * Trouve tous les emprunts actifs pour un livre.
     */
    List<BorrowRecord> findByBookIdAndStatus(Long bookId, BorrowRecord.BorrowStatus status);

    /**
     * Compte les emprunts actifs pour un livre.
     */
    long countByBookIdAndStatus(Long bookId, BorrowRecord.BorrowStatus status);
}

