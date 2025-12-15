package org.ServicioFrontEnd.services;

import jakarta.servlet.http.HttpServletRequest;
import org.ServicioFrontEnd.dto.DomainDTO.CategoriaDTO;
import org.ServicioFrontEnd.dto.DomainDTO.CriterioDTO;
import org.ServicioFrontEnd.dto.DomainDTO.FuenteDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class AuxService {
    private final WebClient auxWebClient;
    private final GetTokenService getTokenService = new GetTokenService();

    AuxService(WebClient.Builder webClientBuilder) {
        this.auxWebClient = webClientBuilder.baseUrl("http://localhost:8001").build();
    }
    // public Mono<List<FuenteDTO>> obtenerFuentes(){
    //    // TODO
    //     return null;
    // }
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

    public Mono<List<CriterioDTO>> obtenerCriterios(){
        return auxWebClient
                .get()
                .uri("criterio-de-pertenencia")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToFlux(CriterioDTO.class)
                .collectList();
    }
    public Mono<List<CategoriaDTO>> obtenerCategorias(){
        return auxWebClient
                .get()
                .uri("/categorias")
                .header("Authorization", "Bearer " + getTokenService.getAccessToken("accessToken"))
                .retrieve()
                .bodyToFlux(CategoriaDTO.class)
                .collectList();
    }

}
