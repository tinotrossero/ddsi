package org.Agregador.services.impl;

import org.Agregador.models.dtos.input.EstaticoJsonHechosResponseDTO;
import org.Agregador.models.dtos.input.HechoInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.services.IAServiceEstatica;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;


@Service
public class AServiceEstatica implements IAServiceEstatica {

//    @Autowired
//    public IHechoRepository hechoRepository;
//    @Autowired
//    public ICategoriaRepository categoriaRepository;
    private WebClient estaticaWebClient;

    public AServiceEstatica(WebClient.Builder webClientBuilder) {
        this.estaticaWebClient = webClientBuilder.baseUrl("http://localhost:8082").build();
        //TODO ¿CUÁL SERÍA LA URL DE LA API QUE EXPONE LA FUENTE ESTÁTICA?
    }

    @Override
    public Mono<List<HechoInputDTO>> obtenerHechosEstatica() {
        return estaticaWebClient
                .get()
                .uri("/hechos")
                .retrieve()
                .bodyToMono(EstaticoJsonHechosResponseDTO.class)
                .map(EstaticoJsonHechosResponseDTO::getHechos);
    }

    @Override
    public List<HechoOutputDTO> buscarHechos() {
        return null;
    }

    @Override
    public HechoOutputDTO buscarHechoPorID(Long hecho_id) {
        return null;
    }


}
