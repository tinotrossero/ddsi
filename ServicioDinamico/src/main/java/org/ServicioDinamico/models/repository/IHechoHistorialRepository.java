package org.ServicioDinamico.models.repository;


import org.ServicioDinamico.models.entities.Hechos.HechoHistorial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IHechoHistorialRepository extends JpaRepository<HechoHistorial, Long> {

    // --- Buscar historial de un hecho en orden cronológico ---
    @Query("SELECT hh FROM HechoHistorial hh WHERE hh.hecho.id = :hechoId ORDER BY hh.fechaActualizacion ASC")
    List<HechoHistorial> buscarPorHechoOrdenado(Long hechoId);

    // --- Buscar historial de un hecho en orden cronológico descendente (últimos cambios primero) ---
    @Query("SELECT hh FROM HechoHistorial hh WHERE hh.hecho.id = :hechoId ORDER BY hh.fechaActualizacion DESC")
    List<HechoHistorial> buscarPorHechoDesc(Long hechoId);

    // --- Buscar historial de modificaciones hechas por un usuario ---
    // TODO: Descomentar cuando se agregue el campo usuario a HechoHistorial
    // @Query("SELECT hh FROM HechoHistorial hh WHERE hh.usuario.id = :usuarioId ORDER BY hh.fechaActualizacion DESC")
    // List<HechoHistorial> buscarPorUsuario(Long usuarioId);

    // --- Buscar todos los historiales dentro de los últimos X días (útil para ventana de 7 días) ---
    @Query("SELECT hh FROM HechoHistorial hh WHERE hh.fechaActualizacion >= CURRENT_TIMESTAMP - :dias DAY ORDER BY hh.fechaActualizacion DESC")
    List<HechoHistorial> buscarUltimosDias(int dias);

    HechoHistorial findTopByHecho_IdOrderByFechaActualizacionDesc(Long hechoId);


}
