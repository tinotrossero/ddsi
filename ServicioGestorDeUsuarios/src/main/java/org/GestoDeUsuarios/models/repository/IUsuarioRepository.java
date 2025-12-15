package org.GestoDeUsuarios.models.repository;

import org.GestoDeUsuarios.models.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUsuarioRepository extends JpaRepository<Usuario, Long> {

    // Method específico para buscar por nombre de usuario
    Optional<Usuario> findByNombreDeUsuario(String username);
}
