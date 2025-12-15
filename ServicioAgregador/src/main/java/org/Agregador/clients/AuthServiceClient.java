package org.Agregador.clients;

import org.Agregador.models.dtos.auth.TokenValidationResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class AuthServiceClient {

    private final WebClient webClient;

    public AuthServiceClient(WebClient.Builder webClientBuilder,
                             @Value("${auth.service.url}") String authServiceUrl) {
        this.webClient = webClientBuilder
                .baseUrl(authServiceUrl)
                .build();
    }

    public TokenValidationResponseDTO validateToken(String token) {
        try {
            return webClient
                    .post()
                    .uri("/auth/validar")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(TokenValidationResponseDTO.class)
                    .block();
        } catch (Exception e) {
            TokenValidationResponseDTO response = new TokenValidationResponseDTO();
            response.setValid(false);
            return response;
        }
    }
}