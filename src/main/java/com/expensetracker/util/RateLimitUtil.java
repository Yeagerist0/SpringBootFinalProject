package com.expensetracker.util;

import com.expensetracker.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class RateLimitUtil {
    
    @Value("${app.rate-limit.capacity}")
    private int capacity;
    
    @Value("${app.rate-limit.refill-tokens}")
    private int refillTokens;
    
    @Value("${app.rate-limit.refill-duration}")
    private int refillDuration;
    
    @Value("${app.rate-limit.enabled}")
    private boolean enabled;
    
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();
    
    public Bucket resolveBucket(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Rate limit key must not be blank");
        }
        return cache.computeIfAbsent(key.trim(), k -> createNewBucket());
    }
    
    private Bucket createNewBucket() {
        int safeCapacity = capacity > 0 ? capacity : 60;
        int safeRefill = refillTokens > 0 ? refillTokens : safeCapacity;
        int safeDuration = refillDuration > 0 ? refillDuration : 60;
        Bandwidth limit = Bandwidth.classic(
                safeCapacity,
                Refill.intervally(safeRefill, Duration.ofSeconds(safeDuration))
        );
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    
    public void checkRateLimit(String key) {
        if (!enabled) {
            return;
        }
        
        Bucket bucket = resolveBucket(key);
        if (!bucket.tryConsume(1)) {
            log.warn("Rate limit exceeded for key: {}", key);
            throw new RateLimitExceededException("Too many requests. Please try again later.");
        }
    }
}
