package org.Agregador.models.repository;

import org.Agregador.models.entities.Coleccion.Coleccion;
import org.Agregador.models.entities.Coleccion.ContenidoMultimedia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IContenidoMultimediaRepository extends JpaRepository<ContenidoMultimedia, Long> {
}
