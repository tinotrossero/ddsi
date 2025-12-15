package org.Agregador.models.repository;

import org.Agregador.models.entities.Usuario.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IContribuyenteRepository extends JpaRepository<Contribuyente, Long> {

    // Buscar por usuario
    Optional<Contribuyente> findByUsuarioId(Long idUsuario);

}
