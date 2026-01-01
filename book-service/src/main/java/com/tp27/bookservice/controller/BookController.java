package main.java.com.tp27.bookservice.controller;

import com.tp27.bookservice.dto.BookRequest;
import com.tp27.bookservice.dto.BorrowResponse;
import com.tp27.bookservice.entity.Book;
import com.tp27.bookservice.service.BookService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * REST Controller pour les opérations sur les livres.
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * Crée un nouveau livre.
     */
    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody BookRequest request) {
        logger.info("Création d'un livre: {}", request.getTitle());
        Book book = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(book);
    }

    /**
     * Récupère tous les livres.
     */
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        logger.info("Récupération de tous les livres");
        List<Book> books = bookService.getAllBooks();
        return ResponseEntity.ok(books);
    }

    /**
     * Récupère un livre par son ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        logger.info("Récupération du livre ID: {}", id);
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Emprunte un livre (version réactive avec pricing).
     */
    @PostMapping("/{id}/borrow")
    public Mono<ResponseEntity<BorrowResponse>> borrowBook(@PathVariable Long id) {
        logger.info("Requête d'emprunt pour le livre ID: {}", id);
        return bookService.borrowBook(id)
                .map(response -> {
                    if (response.getMessage().contains("épuisé")) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                    }
                    return ResponseEntity.ok(response);
                });
    }

    /**
     * Emprunte un livre (version synchrone sans pricing - pour tests simples).
     */
    @PostMapping("/{id}/borrow-sync")
    public ResponseEntity<BorrowResponse> borrowBookSync(@PathVariable Long id) {
        logger.info("Requête d'emprunt synchrone pour le livre ID: {}", id);
        BorrowResponse response = bookService.borrowBookSync(id);
        
        if (response.getMessage().contains("épuisé")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
        return ResponseEntity.ok(response);
    }

    /**
     * Récupère le statut du stock d'un livre.
     */
    @GetMapping("/{id}/stock")
    public ResponseEntity<Book> getStockStatus(@PathVariable Long id) {
        logger.info("Vérification du stock pour le livre ID: {}", id);
        return bookService.getStockStatus(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Met à jour le stock d'un livre (pour les tests).
     */
    @PutMapping("/{id}/stock")
    public ResponseEntity<Book> updateStock(@PathVariable Long id, @RequestParam Integer stock) {
        logger.info("Mise à jour du stock pour le livre ID: {} -> {}", id, stock);
        return bookService.updateStock(id, stock)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

