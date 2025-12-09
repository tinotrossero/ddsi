package org.ServicioFrontEnd.services;

import org.ServicioFrontEnd.dto.DomainDTO.ColeccionDTO;
import org.ServicioFrontEnd.dto.DomainDTO.HechoDTO;
import org.ServicioFrontEnd.dto.DomainDTO.SolicitudEliminacionDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.logging.Logger;

@Service
public class SolicitudEdicionService {
  private final WebClient solicitudWebClient;
  private final GetTokenService getTokenService = new GetTokenService();

  public SolicitudEdicionService(WebClient.Builder webClientBuilder) {
    this.solicitudWebClient = webClientBuilder.baseUrl("http://localhost:8030").build();
  }

  public Mono<List<HechoDTO>> obtenerSolicitudesPendientes(){
    return solicitudWebClient
        .get()
        .uri("/hechos/pendiente_validacion")
        .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
        .retrieve()
        .bodyToFlux(HechoDTO.class)
        .collectList();
  }

  public Mono<Void> enviarSolicitud(SolicitudEliminacionDTO solicitud){
    return solicitudWebClient
        .post() // Metodo: POST
        .uri("/solicitudEdicion") // TODO: PATH a crear en DINAMICO
        .body(Mono.just(solicitud), SolicitudEliminacionDTO.class)
        .retrieve()
        .toBodilessEntity()
        .then();
  }




  public Mono<Void> aceptarSolicitudEdicion(Long solicitudId) {
    return solicitudWebClient
        .patch()
        .uri("/hecho/{id}/aprobar", solicitudId)
        .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
        .retrieve()
        .toBodilessEntity()
        .then();
  }

  //SI SE RECHAZA LA SOLICITUD LE DEBERIA LLEGAR UNA ALERTA AL USUARIO?
  /*public Mono<Void> rechazarSolicitudEdicion(Long solicitudId) {
    return solicitudWebClient
        .post()
        .uri("/api/admin/solicitudes/eliminacion/{id}/rechazar", solicitudId)
        .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
        .retrieve()
        .toBodilessEntity()
        .then();
  }*/

}
