package org.ServicioDinamico.models.repository.impl;


import org.ServicioDinamico.models.entities.Hechos.Hecho;
import org.ServicioDinamico.models.repository.IHechoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;


@Repository
public class HechoRepository implements IHechoRepository {
    private List<Hecho> hechos;
    //      Esta lista de hechos determina que la persistencia se va a hacer en memoria
    //      Si se tratara de una base de datos habría que tener un atributo que refiera
    //    a la base en que se quiere persistir, con las entidades relacionadas correspondientes.
    private final AtomicLong idGenerator = new AtomicLong(1);
    public HechoRepository(){
        this.hechos = new ArrayList<>();
    }

    //    @Override
//    public Hecho buscarPor(Long id){
//        return this.hechos.stream().
//                filter(hecho -> hecho.getId().equals(id)).
//                findFirst().
//                orElse(null);
//    }


    @Override
    public void guardar(Hecho hecho) {
        if(hecho.getId()!=null){
            hecho.setId(idGenerator.getAndIncrement());
            this.hechos.add(hecho);
        }
    }

    @Override
    public void guardar(List<Hecho> listaHechos) {
        hechos.addAll(listaHechos);
    }

    @Override
    public void borrar_por_ID(Long hecho_id) {
        this.hechos.stream().filter( hecho -> Objects.equals(hecho.getId(), hecho_id)).findFirst()
                .ifPresent( hecho -> {hecho.setEliminado(true);});
    }

    @Override
    public List<Hecho> buscarATodos() {
        return this.hechos.stream().filter(hecho -> !hecho.getEliminado()).toList();
    }

    @Override
    public Hecho buscarID(Long id) {
        return hechos.stream().filter(hecho -> Objects.equals(hecho.getId(), id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Hecho> buscarNoProcesados(){
        return this.hechos.stream().filter(hecho -> Objects.equals(hecho.getProcesado(),false)).toList();
    }

    @Override
    public void actualizar(Hecho hechoActualizado) {
        for (int i = 0; i < hechos.size(); i++) {
            Hecho hechoExistente = hechos.get(i);
            if (Objects.equals(hechoExistente.getId(), hechoActualizado.getId())) {
                hechos.set(i, hechoActualizado);
                return;
            }
        }
        throw new NoSuchElementException("No se encontró un hecho con ID: " + hechoActualizado.getId());
    }
}

