package org.ServicioFrontEnd.services;

import org.ServicioFrontEnd.dto.DomainDTO.HechoDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class SolicitudEdicionService {

  private final WebClient solicitudWebClient;
  private final GetTokenService getTokenService = new GetTokenService();

  public SolicitudEdicionService(WebClient.Builder webClientBuilder) {
    this.solicitudWebClient = webClientBuilder.baseUrl("http://localhost:8030").build();
  }

  public Mono<List<HechoDTO>> obtenerSolicitudesPendientes() {
    return solicitudWebClient
            .get()
            .uri("/hechos/pendiente_validacion")
            .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
            .retrieve()
            .bodyToFlux(HechoDTO.class)
            .collectList();
  }

  public Mono<Void> aceptarSolicitudEdicion(Long hechoId) {
    return solicitudWebClient
            .patch()
            .uri("/hecho/{id}/aprobar", hechoId)
            .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
            .retrieve()
            .toBodilessEntity()
            .then();
  }

  public Mono<Void> rechazarSolicitudEdicion(Long hechoId) {
    return solicitudWebClient
            .patch() // o post(), según cómo definan la API en el backend
            .uri("/hecho/{id}/rechazar", hechoId)   // <-- ajustá este path si tu backend usa otro
            .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
            .retrieve()
            .toBodilessEntity()
            .then();
  }
}
