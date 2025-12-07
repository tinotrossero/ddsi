package org.ServicioFrontEnd.services;

import org.ServicioFrontEnd.dto.DomainDTO.ColeccionDTO;
import org.ServicioFrontEnd.dto.DomainDTO.SolicitudEliminacionDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.logging.Logger;

@Service
public class SolicitudEliminacionService {
    private final WebClient solicitudWebClient;
    private final GetTokenService getTokenService = new GetTokenService();

    public SolicitudEliminacionService(WebClient.Builder webClientBuilder) {
        this.solicitudWebClient = webClientBuilder.baseUrl("http://localhost:8001").build();
    }

    public Mono<List<SolicitudEliminacionDTO>> obtenerSolicitudesPendientes(){
        return solicitudWebClient
                .get()
                .uri("/api/admin/solicitudes/pendientes")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToFlux(SolicitudEliminacionDTO.class)
                .collectList();
    }

    public Mono<Void> enviarSolicitud(SolicitudEliminacionDTO solicitud){
        return solicitudWebClient
                .post() // Método: POST
                .uri("api/publico/solicitud") // Path: /solicitud
                .body(Mono.just(solicitud), SolicitudEliminacionDTO.class)
                .retrieve()
                .toBodilessEntity()
                .then();
    }




    public Mono<Void> aceptarSolicitudEliminacion(Long solicitudId) {
        return solicitudWebClient
                .post()
                .uri("/api/admin/solicitudes/eliminacion/{id}/aceptar", solicitudId)
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .toBodilessEntity()
                .then();
    }

    public Mono<Void> rechazarSolicitudEliminacion(Long solicitudId) {
        return solicitudWebClient
                .post()
                .uri("/api/admin/solicitudes/eliminacion/{id}/rechazar", solicitudId)
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .toBodilessEntity()
                .then();
    }


}
