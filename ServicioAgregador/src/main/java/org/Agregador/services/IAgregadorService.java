package org.Agregador.services;


import org.Agregador.models.dtos.output.HechoOutputDTO;
import org.Agregador.models.entities.Coleccion.Coleccion;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public interface IAgregadorService {

//  public List<HechoOutputDTO> buscarHechos();

 // public List<HechoOutputDTO> obtenerHechosDeColeccion(Coleccion coleccion);

 // public HechoOutputDTO buscarHechoPorID(Long hecho_id);

  public Mono<Void> refrescarColecciones();

 // void eliminarHecho(Long hechoId);
}
