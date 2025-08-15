package org.Agregador.models.repository;



import org.Agregador.models.dtos.input.QueryParamsHechoInputDTO;
import org.Agregador.models.entities.Coleccion.Coleccion;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Coleccion.TipoFuente;

import java.util.List;

public interface IColeccionesRepository{
    public void guardar(Coleccion coleccion);
    public void borrar(Coleccion coleccion);
    public List<Coleccion> buscarATodos();
    public Coleccion buscarID(Long id);
    public void actualizarColeccion(Coleccion coleccion);
    public Coleccion buscarPorHandle(String handle);
    ;
}
