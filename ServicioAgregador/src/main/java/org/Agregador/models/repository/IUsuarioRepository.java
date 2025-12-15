package org.Agregador.models.repository;

import org.Agregador.models.entities.Usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IUsuarioRepository extends JpaRepository<Usuario, Long> {

    // Method específico para buscar por nombre de usuario
    Usuario findByNombreUsuario(String nombreUsuario);
}