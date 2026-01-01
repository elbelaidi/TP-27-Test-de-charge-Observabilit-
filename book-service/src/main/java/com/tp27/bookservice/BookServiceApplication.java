package main.java.com.tp27.bookservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Point d'entrée de l'application book-service.
 * Gère les opérations sur les livres avec verrouillage DB pour la concurrence.
 */
@SpringBootApplication
@EnableTransactionManagement
public class BookServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookServiceApplication.class, args);
    }
}

