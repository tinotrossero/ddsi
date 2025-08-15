package org.Agregador.models.repository.impl;

import org.Agregador.models.entities.Coleccion.Fuente;
import org.Agregador.models.repository.IFuenteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class FuenteRepository implements IFuenteRepository {
    private final List<Fuente> fuentes;
    private  final AtomicLong idGenerator = new AtomicLong(1);

    public FuenteRepository(){this.fuentes = new ArrayList<>();}
    @Override
    public Fuente obtenerFuentePorId(Long id){
        return fuentes.stream().filter(fuente -> fuente.getIdExterno().equals(id)).findFirst().orElse(null);
    }


    @Override
    public void guardar(Fuente fuente){
        fuente.setIdInterno(idGenerator.getAndIncrement());
        this.fuentes.add(fuente);
    }

    @Override
    public Fuente obtenerFuentePorRuta(String ruta) {
        return fuentes.stream().filter(fuente -> fuente.getRuta().equals(ruta)).findFirst().orElse(null);
    }
    @Override
    public List<Fuente> buscarATodos() {
        return this.fuentes;
    }

    @Override
    public Boolean existeFuente(Long id){
        return fuentes.stream().anyMatch(fuente -> fuente.getIdExterno().equals(id));
    }

    @Override
    public Boolean existe(String ruta){return fuentes.stream().anyMatch(fuente -> fuente.getRuta().matches(ruta));}

    @Override
    public List<Fuente> obtenerFuentes(List<Long> fuentesId) {
       return fuentes.stream().filter(fuente -> fuentesId.contains(fuente.getIdInterno())).toList();
    }
}