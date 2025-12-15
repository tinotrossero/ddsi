package org.ServicioProxy.models.repository;

import org.ServicioProxy.models.entities.Fuentes.Fuente;

public interface IFuenteRepository {
  public void guardar(Fuente fuente);
  public void borrar(Fuente fuente);
  public Fuente buscar_por_ID(Long fuente_id);
}
