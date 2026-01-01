package main.java.com.tp27.bookservice.service;

import com.tp27.bookservice.dto.BorrowResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Service client pour appeler pricing-service.
 * Intègre Resilience4j pour la résilience (CircuitBreaker, Retry, Fallback).
 */
@Service
public class PricingClient {

    private static final Logger logger = LoggerFactory.getLogger(PricingClient.class);
    private static final String PRICING_SERVICE = "pricingService";

    private final WebClient webClient;
    private final String pricingServiceUrl;

    public PricingClient(
            WebClient.Builder webClientBuilder,
            @Value("${pricing.service.url:http://localhost:8082}") String pricingServiceUrl) {
        this.pricingServiceUrl = pricingServiceUrl;
        this.webClient = webClientBuilder.baseUrl(pricingServiceUrl).build();
        logger.info("PricingClient initialized with URL: {}", pricingServiceUrl);
    }

    /**
     * Récupère le prix d'un livre depuis pricing-service.
     * Protégé par CircuitBreaker et Retry.
     *
     * @param bookId L'identifiant du livre
     * @return Le prix du livre, ou BigDecimal.ZERO si le circuit est ouvert
     */
    @CircuitBreaker(name = PRICING_SERVICE, fallbackMethod = "getPriceFallback")
    @Retry(name = PRICING_SERVICE)
    public Mono<PricingResult> getPrice(Long bookId) {
        logger.info("Appel pricing-service pour le livre {}", bookId);
        
        return webClient.get()
                .uri("/api/pricing/books/{bookId}/price", bookId)
                .retrieve()
                .bodyToMono(PricingResponseDto.class)
                .timeout(Duration.ofSeconds(5))
                .map(response -> new PricingResult(response.getPrice(), response.getSource()))
                .doOnSuccess(result -> logger.info("Prix reçu pour livre {}: {} ({})", 
                        bookId, result.price, result.source))
                .doOnError(error -> logger.error("Erreur lors de l'appel pricing-service pour livre {}: {}", 
                        bookId, error.getMessage()));
    }

    /**
     * Fallback méthode quand le CircuitBreaker est ouvert ou une erreur critique survient.
     */
    public Mono<PricingResult> getPriceFallback(Long bookId, Throwable throwable) {
        logger.warn("Fallback déclenché pour le livre {}. Erreur: {}", bookId, throwable.getMessage());
        // Retourner un prix par défaut (fallback)
        return Mono.just(new PricingResult(BigDecimal.ZERO, "fallback"));
    }

    /**
     * Résultat de la tarification.
     */
    public static class PricingResult {
        public final BigDecimal price;
        public final String source;

        public PricingResult(BigDecimal price, String source) {
            this.price = price;
            this.source = source;
        }
    }

    /**
     * DTO interne pour la réponse du pricing-service.
     */
    private static class PricingResponseDto {
        private Long bookId;
        private BigDecimal price;
        private String currency;
        private String source;
        private long timestamp;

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
}

