package org.ServicioFrontEnd.services;

import jakarta.servlet.http.HttpServletRequest;
import org.ServicioFrontEnd.dto.DomainDTO.ColeccionDTO;
import org.ServicioFrontEnd.dto.DomainDTO.FuenteDTO;
import org.ServicioFrontEnd.dto.DomainDTO.ColeccionAdminDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import org.springframework.http.HttpMethod;


import java.util.List;

@Service
public class FuenteService {

    private final WebClient fuenteWebClient;
    private final GetTokenService getTokenService = new GetTokenService();

    public FuenteService(WebClient.Builder webClientBuilder) {
        this.fuenteWebClient = webClientBuilder.baseUrl("http://localhost:8001").build();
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
    public Mono<List<FuenteDTO>> obtenerFuentes() {
        return fuenteWebClient
                .get()
                .uri("/api/publico/fuentes")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToFlux(FuenteDTO.class)
                .collectList();
    }

    public Mono<Void> cargarFuentes(FuenteDTO fuenteDTO){
        return fuenteWebClient
                .post()
                .uri("/fuentes")
                .bodyValue(fuenteDTO)
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Void> eliminarFuente(Long idFuente){
        return fuenteWebClient
                .method(HttpMethod.DELETE)
                .uri("/fuentes/{idColeccion}", idFuente)
                .retrieve()
                .bodyToMono(Void.class);
    }

//        //DEEPSEEK
//    public Mono<ColeccionAdminDTO> obtenerColeccionAdminPorId(Long id) {
//        return coleccionWebClient
//                .get()
//                .uri("/admin/colecciones/{id}", id)
//                .retrieve()
//                .bodyToMono(ColeccionAdminDTO.class);
//    }
//
//    /*
//    public Mono<ColeccionAdminDTO> actualizarColeccionAdmin(ColeccionAdminDTO coleccionDTO) {
//        return coleccionWebClient
//                .put()
//                .uri("/admin/colecciones/{id}", coleccionDTO.getId())
//                .contentType(MediaType.APPLICATION_JSON)
//                .bodyValue(coleccionDTO)
//                .retrieve()
//                .bodyToMono(ColeccionAdminDTO.class);
//    }
//    */




}
