package com.tp27.pricingservice.controller;

import com.tp27.pricingservice.dto.PricingResponse;
import com.tp27.pricingservice.service.PricingService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller pour le service de tarification.
 * Implémente Resilience4j pour la résilience.
 */
@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private static final Logger logger = LoggerFactory.getLogger(PricingController.class);
    private static final String PRICING_CIRCUIT = "pricingCircuit";

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    /**
     * Endpoint pour récupérer le prix d'un livre.
     * Protégé par CircuitBreaker et Retry.
     */
    @GetMapping("/books/{bookId}/price")
    @CircuitBreaker(name = PRICING_CIRCUIT, fallbackMethod = "getPriceFallback")
    @Retry(name = "pricingRetry")
    public ResponseEntity<PricingResponse> getPrice(@PathVariable Long bookId) {
        logger.info("Requête reçue pour le prix du livre: {}", bookId);
        
        PricingResponse response = pricingService.getPrice(bookId);
        return ResponseEntity.ok(response);
    }

    /**
     * Fallback method pour le CircuitBreaker.
     * Retourne un prix par défaut quand le circuit est ouvert.
     */
    public ResponseEntity<PricingResponse> getPriceFallback(Long bookId, Throwable throwable) {
        logger.warn("Fallback triggered for book {}. Error: {}", bookId, throwable.getMessage());
        
        // Retourner un prix par défaut (fallback)
        PricingResponse fallbackResponse = new PricingResponse(
                bookId, 
                new java.math.BigDecimal("0.00"), 
                "fallback"
        );
        
        return ResponseEntity.ok(fallbackResponse);
    }

    /**
     * Endpoint de santé du service.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\": \"UP\"}");
    }
}

