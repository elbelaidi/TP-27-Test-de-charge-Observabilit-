package com.tp27.pricingservice.service;

import com.tp27.pricingservice.dto.PricingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Random;

/**
 * Service de tarification simulé.
 * Inclut des delays aléatoires pour simuler des latences réseau
 * et faciliter les tests de resilience (retry, circuit breaker).
 */
@Service
public class PricingService {

    private static final Logger logger = LoggerFactory.getLogger(PricingService.class);

    // Prix de base pour différents livres (par ID)
    private static final Map<Long, BigDecimal> BASE_PRICES = Map.of(
            1L, new BigDecimal("29.99"),
            2L, new BigDecimal("34.99"),
            3L, new BigDecimal("24.99"),
            4L, new BigDecimal("39.99"),
            5L, new BigDecimal("44.99")
    );

    private final Random random = new Random();

    /**
     * Récupère le prix d'un livre.
     * Simule des délais variables pour tester la résilience.
     *
     * @param bookId L'identifiant du livre
     * @return PricingResponse avec le prix
     * @throws RuntimeException si le service est indisponible (20% de chance)
     */
    public PricingResponse getPrice(Long bookId) {
        logger.info("Récupération du prix pour le livre ID: {}", bookId);

        // Simuler un délai de traitement (100-500ms)
        try {
            Thread.sleep(100 + random.nextInt(400));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simuler une défaillance aléatoire (20% de chance)
        if (random.nextInt(100) < 20) {
            logger.warn("Pricing service unavailable for book {}", bookId);
            throw new RuntimeException("Pricing service temporarily unavailable");
        }

        BigDecimal price = BASE_PRICES.getOrDefault(bookId, new BigDecimal("19.99"));
        
        // Ajouter une variation de prix (promotions, etc.)
        if (random.nextBoolean()) {
            price = price.multiply(new BigDecimal("0.9")); // 10% de réduction
        }

        logger.info("Prix retrieved for book {}: {}", bookId, price);
        
        return new PricingResponse(bookId, price, "pricing-service");
    }

    /**
     * Version with custom delay for testing.
     */
    public PricingResponse getPrice(Long bookId, int minDelayMs, int maxDelayMs, double failureRate) {
        logger.info("Récupération du prix pour le livre ID: {} (delay: {}-{}ms, failure: {}%)", 
                bookId, minDelayMs, maxDelayMs, failureRate);

        try {
            Thread.sleep(minDelayMs + random.nextInt(maxDelayMs - minDelayMs));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (random.nextDouble() < failureRate) {
            logger.warn("Pricing service unavailable for book {} (simulated failure)", bookId);
            throw new RuntimeException("Pricing service temporarily unavailable");
        }

        BigDecimal price = BASE_PRICES.getOrDefault(bookId, new BigDecimal("19.99"));
        return new PricingResponse(bookId, price, "pricing-service");
    }
}

