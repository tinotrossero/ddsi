package org.ServicioEstatico.models.repository;

import org.ServicioEstatico.models.entities.Coleccion.Hecho;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, Long> {
   
    List<Hecho> findByFuenteId(Long fuente_id);
    List<Hecho> findByProcesadoFalse();



    // // public Hecho buscarPor(Long id);
    // public void guardar(Hecho hecho);
    // public void guardar(List<Hecho> listaHechos);
    // public void borrar_por_ID(Long hecho_id);
    // public List<Hecho> buscarATodos();
    // public Hecho buscarID(Long id);
    // public List<Hecho> buscarPorFuente(String fuente_id);
    // public List<Hecho> buscarNoProcesados();
    // public void actualizar(Hecho hechoActualizado);
    // public Boolean buscarPorTipo( TipoFuente tipoFuente);
    // public List<Hecho> devuelveHechos(List<Long> id);

    


}