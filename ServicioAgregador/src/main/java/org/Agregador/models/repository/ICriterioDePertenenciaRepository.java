package org.Agregador.models.repository;

import org.Agregador.models.entities.CriteriosPertenencia.CriterioCompuesto;
import org.Agregador.models.entities.CriteriosPertenencia.CriterioPertenencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICriterioDePertenenciaRepository extends JpaRepository<CriterioPertenencia, Long> {
   // Optional<CriterioPertenencia> findByTipo(String nombreCriterio);
    @Query(value = "SELECT * FROM CriterioDePertenencia c WHERE c.tipo = :tipo", nativeQuery = true)
    Optional<CriterioPertenencia> findByTipo(@Param("tipo") String tipo);

    @Query("SELECT cc FROM CriterioCompuesto cc WHERE cc.id = :id")
    Optional<CriterioCompuesto> esCompuesto(@Param("id") Long id);

    @Query("SELECT cc FROM CriterioCompuesto cc WHERE cc.id = :id ")
    CriterioCompuesto obtenerCriterioCompuesto(@Param("id") Long id);
//    @Query
//    List<String>

}