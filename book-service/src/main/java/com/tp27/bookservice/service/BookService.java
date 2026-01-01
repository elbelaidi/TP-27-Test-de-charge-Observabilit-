package main.java.com.tp27.bookservice.service;

import com.tp27.bookservice.dto.BookRequest;
import com.tp27.bookservice.dto.BorrowResponse;
import com.tp27.bookservice.entity.Book;
import com.tp27.bookservice.entity.BorrowRecord;
import com.tp27.bookservice.repository.BookRepository;
import com.tp27.bookservice.repository.BorrowRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

/**
 * Service principal pour la gestion des livres.
 * Gère les emprunts avec verrouillage DB pour garantir la cohérence du stock.
 */
@Service
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final PricingClient pricingClient;

    public BookService(BookRepository bookRepository, 
                       BorrowRecordRepository borrowRecordRepository,
                       PricingClient pricingClient) {
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.pricingClient = pricingClient;
    }

    /**
     * Crée un nouveau livre.
     */
    @Transactional
    public Book createBook(BookRequest request) {
        logger.info("Création d'un nouveau livre: {}", request.getTitle());
        
        Book book = new Book(request.getTitle(), request.getAuthor(), request.getStock());
        return bookRepository.save(book);
    }

    /**
     * Récupère tous les livres.
     */
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * Récupère un livre par son ID.
     */
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    /**
     * Emprunte un livre avec verrouillage DB.
     * Utilise SELECT ... FOR UPDATE pour garantir la cohérence du stock
     * même sous forte concurrence (plusieurs instances book-service).
     *
     * @param bookId L'identifiant du livre à emprunter
     * @return BorrowResponse avec le résultat de l'emprunt
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Mono<BorrowResponse> borrowBook(Long bookId) {
        logger.info("Tentative d'emprunt pour le livre ID: {}", bookId);

        // Récupérer le livre avec verrouillage pessimiste
        return bookRepository.findByIdForUpdate(bookId)
                .flatMap(book -> {
                    // Vérifier le stock
                    if (book.getStock() <= 0) {
                        logger.warn("Livre {} - Stock épuisé", bookId);
                        return Mono.just(BorrowResponse.conflict(bookId, book.getTitle()));
                    }

                    // Décrémenter le stock de manière atomique
                    book.setStock(book.getStock() - 1);
                    bookRepository.save(book);
                    
                    // Enregistrer l'emprunt
                    BorrowRecord record = new BorrowRecord(bookId);
                    borrowRecordRepository.save(record);
                    
                    logger.info("Livre {} emprunté avec succès. Stock restant: {}", 
                            bookId, book.getStock());

                    // Récupérer le prix (avec resilience)
                    return pricingClient.getPrice(bookId)
                            .map(pricingResult -> BorrowResponse.success(
                                    bookId, 
                                    book.getTitle(), 
                                    book.getStock(),
                                    pricingResult.price,
                                    pricingResult.source));
                })
                .switchIfEmpty(Mono.just(BorrowResponse.error(bookId, "Livre non trouvé")));
    }

    /**
     * Version synchrone de borrowBook pour les tests simples.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BorrowResponse borrowBookSync(Long bookId) {
        logger.info("Emprunt synchrone pour le livre ID: {}", bookId);

        Optional<Book> bookOpt = bookRepository.findByIdForUpdate(bookId);
        
        if (bookOpt.isEmpty()) {
            return BorrowResponse.error(bookId, "Livre non trouvé");
        }

        Book book = bookOpt.get();

        if (book.getStock() <= 0) {
            logger.warn("Livre {} - Stock épuisé", bookId);
            return BorrowResponse.conflict(bookId, book.getTitle());
        }

        // Décrémenter le stock de manière atomique
        book.setStock(book.getStock() - 1);
        bookRepository.save(book);
        
        // Enregistrer l'emprunt
        BorrowRecord record = new BorrowRecord(bookId);
        borrowRecordRepository.save(record);
        
        logger.info("Livre {} emprunté avec succès. Stock restant: {}", 
                bookId, book.getStock());

        // Retourner la réponse sans prix (pour les tests simples)
        return BorrowResponse.success(bookId, book.getTitle(), book.getStock(), null, "sync");
    }

    /**
     * Récupère l'état du stock d'un livre.
     */
    public Optional<Book> getStockStatus(Long bookId) {
        return bookRepository.findById(bookId);
    }

    /**
     * Met à jour le stock d'un livre (pour les tests).
     */
    @Transactional
    public Optional<Book> updateStock(Long bookId, Integer newStock) {
        return bookRepository.findById(bookId)
                .map(book -> {
                    book.setStock(newStock);
                    return bookRepository.save(book);
                });
    }
}

