package org.Agregador.models.repository;

import org.Agregador.models.entities.Coleccion.Consenso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IConsensoRepository extends JpaRepository<Consenso, Long> {

    @Query("SELECT c FROM Consenso c WHERE c.tipoConsenso = :tipo")
    Consenso findByTipoConsenso(@Param("tipo") String tipo);

}