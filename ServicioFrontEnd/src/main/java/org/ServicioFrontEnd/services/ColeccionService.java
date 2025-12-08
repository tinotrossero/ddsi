package org.ServicioFrontEnd.services;

import jakarta.servlet.http.HttpServletRequest;
import org.ServicioFrontEnd.dto.DomainDTO.ColeccionDTO;
import org.ServicioFrontEnd.dto.DomainDTO.ColeccionAdminDTO;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import org.springframework.http.HttpMethod;

import java.util.List;

@Service
public class ColeccionService {

    private final WebClient coleccionWebClient;
    private final GetTokenService  getTokenService = new  GetTokenService();

    public ColeccionService(WebClient.Builder webClientBuilder) {
        this.coleccionWebClient = webClientBuilder.baseUrl("http://localhost:8001").build();
    }

//    private String getAccessToken() {
//        try {
//            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
//            HttpServletRequest request = attributes.getRequest();
//            String token = (String) request.getSession().getAttribute("accessToken");
//            return token != null ? token : "";
//        } catch (Exception e) {
//            return "";
//        }
//    }

    public Mono<List<ColeccionDTO>> obtenerColecciones() {
        return coleccionWebClient
                .get()
                .uri("/api/publico/colecciones")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToFlux(ColeccionDTO.class)
                .collectList();
    }

    public Mono<Void> crearColeccion(ColeccionAdminDTO coleccionAdminDTO){
        return coleccionWebClient
                .post()
                .uri("/api/admin/coleccion")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .bodyValue(coleccionAdminDTO)
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<ColeccionAdminDTO> obtenerColeccion(Long idColeccion){
        return coleccionWebClient
                .get()
                .uri("/coleccion/{idColeccion}", idColeccion)
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToMono(ColeccionAdminDTO.class);
    }

    public Mono<Void> eliminarColeccion(Long idColeccion){
        return coleccionWebClient
                .method(HttpMethod.DELETE)
                .uri("/coleccion/{idColeccion}", idColeccion)
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Void> editarColeccion(ColeccionAdminDTO coleccionDTO){
        return coleccionWebClient
                .method(HttpMethod.PATCH)
                .uri("/coleccion")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .bodyValue(coleccionDTO)
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Void> agregarFuente(Long idCol, Long idIntFuente){
        return coleccionWebClient
                .post()
                .uri("/colecciones/{idCol}/agregarFuente/{idIntFuente}", idCol, idIntFuente)
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Void> eliminarFuente(Long idCol, Long idIntFuente){
        return coleccionWebClient
                .post()
                .uri("/colecciones/{idCol}/eliminarFuente/{idIntFuente}", idCol, idIntFuente)
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Void> cambiarConsenso(Long idCol, String algo_consenso){
        return coleccionWebClient
                .post()
                .uri("/colecciones/{identificador}/cambiarConsenso/{algo_consenso}", idCol, algo_consenso)
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToMono(Void.class);
    }

    /**
     * Obtener la colección con más hechos
     */
    public Mono<ColeccionDTO> obtenerColeccionConMasHechos(){
        return coleccionWebClient
                .get()
                .uri("/api/publico/colecciones/top")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToMono(ColeccionDTO.class);
    }

}