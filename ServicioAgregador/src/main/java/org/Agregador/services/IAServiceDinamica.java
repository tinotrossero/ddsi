package org.Agregador.services;

import org.Agregador.models.dtos.input.HechoDinamicoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAServiceDinamica {

    public Mono<List<HechoDinamicoDTO>> obtenerHechosDinamica();
    Mono<Void> eliminarHecho(Long id);

}
