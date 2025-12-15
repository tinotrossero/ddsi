package org.Agregador.services.impl;

import org.Agregador.models.dtos.input.HechoDinamicoDTO;
import org.Agregador.services.IAServiceDinamica;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;

@Service
public class AServiceDinamica implements IAServiceDinamica {
    private final WebClient dinamicaWebClient;

    public AServiceDinamica(WebClient.Builder webClientBuilder) {
        System.out.println(">>> Spring está creando AServiceDinamica con WebClientBuilder: " + webClientBuilder);
        this.dinamicaWebClient = webClientBuilder.baseUrl("http://localhost:8030").build();
    }


    @Override
//    public Mono<List<HechoDinamicoDTO>> obtenerHechosDinamica() {
//        System.out.println(">>> Iniciando request a dinamica");
//        return dinamicaWebClient
//                .get()
//                .uri("http://localhost:8030/hechos/dinamica")
//                .retrieve()
//                .bodyToFlux(HechoDinamicoDTO.class)
//                .doOnSubscribe(sub -> System.out.println(">>> Suscripción iniciada"))
//                .doOnError(err -> System.err.println(">>> ERROR al consumir dinamica: " + err.getMessage()))
//                //.doOnNext(dto -> System.out.println("Recibido: " + dto.getId()))
//                .collectList();
//    }
    public Mono<List<HechoDinamicoDTO>> obtenerHechosDinamica() {
        return dinamicaWebClient
                .get()
                .uri("http://localhost:8030/hechos/dinamica")
                .retrieve()
                .bodyToFlux(HechoDinamicoDTO.class)
                .collectList()
//                .doOnSubscribe(sub -> System.out.println("Intentando conectar al servicio de hechos estáticos..."))
//                .doOnError(ex -> System.err.println("⚠️ Error al conectar con hechos estáticos: " + ex.getMessage()))
                .onErrorResume(ex -> {
                    System.err.println("Servicio de hechos dinámicos no disponible, devolviendo lista vacía.");
                    return Mono.just(Collections.emptyList());
                });
    }

    @Override
    public Mono<Void> eliminarHecho(Long id) {
        return dinamicaWebClient
                .method(HttpMethod.DELETE)
                .uri("http://localhost:8030/hecho")
                .bodyValue(id)
                .retrieve()
                .bodyToMono(Void.class);
    }


}
