package main.java.com.tp27.bookservice.repository;

import com.tp27.bookservice.entity.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour les opérations sur les livres.
 * Inclut des méthodes avec verrouillage pessimiste pour gérer la concurrence.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Trouve un livre par ID avec verrouillage pessimiste (écriture).
     * Utilise SELECT ... FOR UPDATE pour verrouiller la ligne MySQL.
     * Empêche les lectures sales et phantom read.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    /**
     * Trouve un livre par titre.
     */
    Optional<Book> findByTitle(String title);

    /**
     * Vérifie si un livre existe par titre et auteur.
     */
    boolean existsByTitleAndAuthor(String title, String author);
}

