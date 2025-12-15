package org.Agregador.models.repository;

import org.Agregador.models.entities.Usuario.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IAdministradorRepository extends JpaRepository<Administrador, Long> {

    // Buscar por usuario asociado
    Optional<Administrador> findByUsuarioId(Long idUsuario);

    // Buscar un administrador al azar (MySQL)
    @Query(value = "SELECT * FROM Administrador ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Optional<Administrador> findAlAzar();
}