package org.Agregador.models.repository;

import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.entities.SolicitudDeEliminacion.TipoEstado;

import java.util.List;

public interface ISolicitudEliminacionRepository {

  public void guardar(SolicitudDeEliminacion solicitud);
  public void borrar(SolicitudDeEliminacion solicitud);
  public List<SolicitudDeEliminacion> buscarATodos();
  public SolicitudDeEliminacion buscarID(Long id);
  public void actualizar(SolicitudDeEliminacion solicitudActualzada);
  public void eliminarPorId(Long id);
  public List<SolicitudDeEliminacion> buscarPorEstado(TipoEstado tipoEstado);
}
