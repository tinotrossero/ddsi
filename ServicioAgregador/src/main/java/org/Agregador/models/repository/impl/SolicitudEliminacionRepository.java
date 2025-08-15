package org.Agregador.models.repository.impl;


import org.Agregador.models.entities.Coleccion.Categoria;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.entities.SolicitudDeEliminacion.TipoEstado;
import org.Agregador.models.repository.ISolicitudEliminacionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;


@Repository
public class SolicitudEliminacionRepository implements ISolicitudEliminacionRepository {
  private List<SolicitudDeEliminacion> solicitudes;

  private  final AtomicLong idGenerator = new AtomicLong(1);


  public SolicitudEliminacionRepository(){
    this.solicitudes = new ArrayList<>();
  }

  @Override
  public void guardar(SolicitudDeEliminacion solicitud) {
    solicitud.setId(idGenerator.getAndIncrement());
    this.solicitudes.add(solicitud);
  }

  @Override
  public void borrar(SolicitudDeEliminacion solicitud) {
    this.solicitudes.remove(solicitud);
  }

  @Override
  public List<SolicitudDeEliminacion> buscarATodos() {
    return this.solicitudes;
  }

  @Override
  public SolicitudDeEliminacion buscarID(Long id) {
    return solicitudes.stream().filter(s -> Objects.equals(s.getId(), id))
        .findFirst()
        .orElse(null);
  }

  @Override
  public void actualizar(SolicitudDeEliminacion solicitudActualzada) {
    for (int i = 0; i < solicitudes.size(); i++) {
      SolicitudDeEliminacion solicitudExistente = solicitudes.get(i);
      if (Objects.equals(solicitudExistente.getId(), solicitudActualzada.getId())) {
        solicitudes.set(i, solicitudActualzada);
        return;
      }
    }
    throw new NoSuchElementException("No se encontró un hecho con ID: " + solicitudActualzada.getId());
  }

  public void eliminarPorId(Long id) {
    solicitudes.removeIf(solicitud -> Objects.equals(solicitud.getId(), id));
  }

  public List<SolicitudDeEliminacion> buscarPorEstado(TipoEstado tipoEstado) {
    return solicitudes.stream()
            .filter(solicitud -> tipoEstado.equals(solicitud.getEstado()))
            .collect(Collectors.toList());
  }
}
