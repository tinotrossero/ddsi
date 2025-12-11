package org.ServicioFrontEnd.services;

import org.ServicioFrontEnd.dto.DomainDTO.EstadisticasDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class EstadisticasService {

    private final WebClient estadisticasWebClient;
    private final GetTokenService getTokenService = new GetTokenService();

    public EstadisticasService(WebClient.Builder webClientBuilder) {
        this.estadisticasWebClient = webClientBuilder.baseUrl("http://localhost:8050").build();
    }

    public Mono<EstadisticasDTO> obtenerEstadisticas(String coleccion, String categoria) {
        return estadisticasWebClient
                .get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/api/estadisticas");
                    if (coleccion != null && !coleccion.isEmpty()) {
                        uriBuilder.queryParam("coleccion", coleccion);
                    }
                    if (categoria != null && !categoria.isEmpty()) {
                        uriBuilder.queryParam("categoria", categoria);
                    }
                    return uriBuilder.build();
                })
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToMono(EstadisticasDTO.class);
    }
}