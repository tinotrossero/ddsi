package org.Agregador.models.repository;

import org.Agregador.models.entities.Coleccion.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ICategoriaRepository extends JpaRepository<Categoria, Long> {

        // Buscar por tipo
        Optional<Categoria> findByTipo(String tipo);
        boolean existsByTipo(String tipo);

        // findAll() ya reemplaza buscarATodos()
        // findById(id).orElse(null) reemplaza buscarID()
        // save(categoria) reemplaza guardar()
        // delete(categoria) reemplaza borrar()
}
