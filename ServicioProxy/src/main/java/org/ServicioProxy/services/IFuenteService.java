package org.ServicioProxy.services;

import java.util.List;

import org.ServicioProxy.models.dtos.Fuente.RutaDTO;

import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;
import org.ServicioProxy.models.entities.Coleccion.Hecho;
import org.ServicioProxy.models.entities.Fuentes.Fuente;

public interface IFuenteService {

     void importarHechosDeFuente(Fuente fuente);
     Long cargarFuente(String nombre, String ruta);
     void borrarHechos(List<HechoDTO> hechos);
     List<Hecho> buscarHechos();
     List<HechoDTO> buscarHechosDeFuente(String fuente_id);
     void borrarHecho(Long hecho_id);
     void borrarFuente(Long fuente_id);
     List<Long> cargarFuentes(List<RutaDTO> rutas);

}
