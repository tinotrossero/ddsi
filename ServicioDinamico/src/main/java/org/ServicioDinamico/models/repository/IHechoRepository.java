package org.ServicioDinamico.models.repository;

import org.ServicioDinamico.models.entities.Hechos.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, Long> {

    // --- Buscar todos los hechos validados y no eliminados ---
    @Query("SELECT h FROM Hecho h WHERE h.eliminado = false AND h.validado = true")
    List<Hecho> buscarATodos();

    // --- Buscar hechos pendientes de validación (no eliminados y !validado) ---
    @Query("SELECT h FROM Hecho h WHERE h.eliminado = false AND h.validado = false")
    List<Hecho> buscarPendientesValidacion();

    // --- Buscar hechos no procesados ---
    List<Hecho> findByProcesadoFalse();

    // --- Borrado lógico por ID ---
    @Modifying
    @Transactional
    @Query("UPDATE Hecho h SET h.eliminado = true WHERE h.id = :hecho_id")
    void borrarPorID(Long hecho_id);
    // Buscar hechos por idUsuario con query personalizada
    @Query("SELECT h FROM Hecho h WHERE h.idUsuario = :idUsuario AND h.eliminado = false")
    List<Hecho> buscarPorUsuario(Long idUsuario);

    @Query("SELECT h FROM Hecho h WHERE h.idUsuario = :idUsuario AND h.eliminado = false AND DATEDIFF(CURRENT_DATE, h.fechaDeCarga) <= 7")
    List<Hecho> buscarHechosEditablesPorUsuario(Long idUsuario);

    @Query("SELECT h FROM Hecho h WHERE h.idAdminExterno = :adminId AND h.validado = false AND h.eliminado = false")
    List<Hecho> buscarPendientesValidacionPorAdmin(Long adminId);

}
