package org.Agregador.models.repository;

import org.Agregador.models.entities.Coleccion.Fuente;
import org.Agregador.models.entities.Coleccion.TipoFuente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IFuenteRepository extends JpaRepository<Fuente, Long> {

   // Optional<Fuente> findByRuta(String ruta);

    boolean existsByNombre(String nombre);

    @Query("SELECT f FROM Fuente f WHERE f.id = :id AND f.tipoFuente = :tipoFuente")
    Fuente findFuenteById(Long id, TipoFuente tipoFuente);


    @Query("SELECT f FROM Fuente f WHERE f.idExterno = :idExterno AND f.tipoFuente = :tipoFuente")
    Fuente findByIdExternoAndTipoFuente(Long idExterno, TipoFuente tipoFuente);


    List<Fuente> findByIdIn(List<Long> ids);

    @Query("SELECT f FROM Fuente f WHERE f.id = :id")
    Fuente findyById(Long id); ///???
    Optional<Fuente> findFirstByTipoFuente(TipoFuente tipoFuente);

    @Query("SELECT f FROM Fuente f WHERE f.nombre = :nombre AND f.tipoFuente = :tipoFuente")
    Fuente findFuenteByNombre(@Param("nombre") String nombre, @Param("tipoFuente") TipoFuente tipoFuente);


    // Obtener la fuente dinámica directamente
    default Fuente obtenerFuenteDinamica() {
        return findFirstByTipoFuente(TipoFuente.DINAMICA).orElse(null);
    }
}