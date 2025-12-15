package org.ServicioDinamico.services.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class GestorUsuariosService {
    private final WebClient gestorUsuariosWebClient;
    private final Random random;

    public GestorUsuariosService(WebClient.Builder webClientBuilder) {
        this.gestorUsuariosWebClient = webClientBuilder.baseUrl("http://localhost:8083").build();
        this.random = new Random();
    }

    public Mono<List<Long>> obtenerIdsDeAdmins() {
        return gestorUsuariosWebClient
                .get()
                .uri("/api/auth/admins/ids")
                .retrieve()
                .bodyToFlux(Long.class)
                .collectList()
                .onErrorResume(ex -> {
                    System.err.println("Servicio de Gestor de Usuarios no disponible: " + ex.getMessage());
                    return Mono.just(Collections.emptyList());
                });
    }

    public Mono<Long> obtenerAdminIdAlAzar() {
        return obtenerIdsDeAdmins()
                .map(adminIds -> {
                    if (adminIds.isEmpty()) {
                        return null;
                    }
                    int randomIndex = random.nextInt(adminIds.size());
                    return adminIds.get(randomIndex);
                });
    }
}
