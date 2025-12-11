package org.Agregador.models.repository;

import org.Agregador.models.entities.SolicitudDeEliminacion.SolicitudDeEliminacion;
import org.Agregador.models.entities.SolicitudDeEliminacion.TipoEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ISolicitudEliminacionRepository extends JpaRepository<SolicitudDeEliminacion, Long> {

  @Query("SELECT s FROM SolicitudDeEliminacion s WHERE s.estado = :estado")
  List<SolicitudDeEliminacion> findByTipoEstado(@Param("estado") TipoEstado estado);

  @Query("SELECT s FROM SolicitudDeEliminacion s WHERE s.adminId = :adminId AND s.estado = :estado")
  List<SolicitudDeEliminacion> findByAdminIdAndEstado(@Param("adminId") Long adminId, @Param("estado") TipoEstado estado);

  @Query("SELECT COUNT(s) FROM SolicitudDeEliminacion s WHERE s.estado = 'RECHAZADO'")
  Long countRechazadas();
}