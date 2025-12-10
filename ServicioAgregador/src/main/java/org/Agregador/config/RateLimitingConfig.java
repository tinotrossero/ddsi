package org.Agregador.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RateLimitingConfig {

    @Value("${ratelimit.capacity}")
    private long capacity;

    @Value("${ratelimit.refill-per-minute}")
    private long refillPerMinute;

    @Bean
    public Bucket globalBucket() {
        // 100 tokens por minuto, ventana deslizante
        Refill refill = Refill.greedy(refillPerMinute, Duration.ofMinutes(1));
        Bandwidth limit = Bandwidth.classic(capacity, refill);

        return Bucket4j.builder()
                .addLimit(limit)
                .build();
    }
}

