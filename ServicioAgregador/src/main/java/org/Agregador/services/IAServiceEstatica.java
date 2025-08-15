package org.Agregador.services;

import org.Agregador.models.dtos.input.HechoInputDTO;
import org.Agregador.models.dtos.output.HechoOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAServiceEstatica {
    public List<HechoOutputDTO> buscarHechos();

    public HechoOutputDTO buscarHechoPorID(Long hecho_id);
    public Mono<List<HechoInputDTO>> obtenerHechosEstatica();
}
