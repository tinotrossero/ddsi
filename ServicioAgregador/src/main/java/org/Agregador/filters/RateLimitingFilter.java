package org.Agregador.filters;

import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final Bucket bucket;

    public RateLimitingFilter(Bucket globalBucket) {
        this.bucket = globalBucket;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Podrías excluir ciertas rutas si querés:
        // if (request.getRequestURI().startsWith("/actuator")) { ... }

        if (bucket.tryConsume(1)) {
            // Hay tokens disponibles → dejo pasar la request
            filterChain.doFilter(request, response);
        } else {
            // Sin tokens → 429 Too Many Requests
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("""
                {
                  "error": "too_many_requests",
                  "message": "Se superó el límite de requests. Intente nuevamente más tarde."
                }
                """);
        }
    }
}
