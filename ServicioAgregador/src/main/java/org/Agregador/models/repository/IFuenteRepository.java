package org.Agregador.models.repository;

import org.Agregador.models.entities.Coleccion.Coleccion;
import org.Agregador.models.entities.Coleccion.Fuente;

import java.util.List;

public interface IFuenteRepository {
    public Fuente obtenerFuentePorId(Long id);
    public Fuente obtenerFuentePorRuta(String ruta);
    public Boolean existeFuente(Long id);
    public List<Fuente> buscarATodos();
    public void guardar(Fuente fuente);
    public Boolean existe(String ruta);
    public List<Fuente> obtenerFuentes(List<Long> fuentesId);

}
