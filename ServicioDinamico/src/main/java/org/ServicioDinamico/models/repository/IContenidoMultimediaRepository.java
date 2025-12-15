package org.ServicioDinamico.models.repository;


import org.ServicioDinamico.models.entities.Hechos.ContenidoMultimedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IContenidoMultimediaRepository extends JpaRepository<ContenidoMultimedia, Long> {
}
