package org.ServicioEstadisticas.clients;

import org.ServicioEstadisticas.models.dtos.auth.TokenValidationResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class AuthServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceClient.class);
    private final WebClient webClient;

    public AuthServiceClient(WebClient.Builder webClientBuilder,
                             @Value("${auth.service.url}") String authServiceUrl) {
        this.webClient = webClientBuilder
                .baseUrl(authServiceUrl)
                .build();
        logger.info("AuthServiceClient inicializado con URL: {}", authServiceUrl);
    }

    public TokenValidationResponseDTO validateToken(String token) {
        try {
            logger.info("Enviando request de validación a /auth/validar");
            TokenValidationResponseDTO response = webClient
                    .post()
                    .uri("/auth/validar")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(TokenValidationResponseDTO.class)
                    .block();
            logger.info("Respuesta recibida del servicio de auth: {}", response);
            return response;
        } catch (Exception e) {
            logger.error("Error validando token contra servicio de auth: {}", e.getMessage(), e);
            TokenValidationResponseDTO response = new TokenValidationResponseDTO();
            response.setValid(false);
            return response;
        }
    }
}