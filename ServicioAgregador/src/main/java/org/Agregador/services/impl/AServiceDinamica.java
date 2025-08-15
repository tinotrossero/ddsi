package org.Agregador.services.impl;

import org.Agregador.models.dtos.input.DinamicoJsonHechosResponseDTO;
import org.Agregador.models.dtos.input.HechoInputDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class AServiceDinamica {

//    @Autowired
//    public IHechoRepository hechoRepository;
//    @Autowired
//    public ICategoriaRepository categoriaRepository;
    private final WebClient dinamicaWebClient;


    public AServiceDinamica(WebClient.Builder webClientBuilder) {
        // TODO
        this.dinamicaWebClient = webClientBuilder.baseUrl("http://localhost:8081").build();
    }

    public Mono<List<HechoInputDTO>> obtenerHechosDinamica() {
        return dinamicaWebClient
                .get()
                .uri("/hechos")
                .retrieve()
                .bodyToMono(DinamicoJsonHechosResponseDTO.class)
                .map(DinamicoJsonHechosResponseDTO::getHechos);
    }


}
