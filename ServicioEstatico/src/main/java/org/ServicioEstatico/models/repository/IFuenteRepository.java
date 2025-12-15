package org.ServicioEstatico.models.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.ServicioEstatico.models.entities.Fuentes.Fuente;


@Repository
public interface IFuenteRepository extends JpaRepository<Fuente, Long> {
    // public Long guardar(Fuente fuente);
    // public void borrar(Fuente fuente);
    // public List<Fuente> buscarATodos();
    // public Fuente buscarPorID(Long id);

    Fuente findFuenteByRuta(String ruta);
    Fuente findFuenteById(Long id);
    
}
