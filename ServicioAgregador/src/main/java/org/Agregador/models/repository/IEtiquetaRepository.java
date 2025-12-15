package org.Agregador.models.repository;

import org.Agregador.models.entities.Coleccion.ContenidoMultimedia;
import org.Agregador.models.entities.Coleccion.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IEtiquetaRepository extends JpaRepository<Etiqueta, Long> {
}
