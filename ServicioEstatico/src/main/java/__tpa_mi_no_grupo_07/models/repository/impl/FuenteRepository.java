package __tpa_mi_no_grupo_07.models.repository.impl;

import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import __tpa_mi_no_grupo_07.models.repository.IFuenteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;


@Repository
public class FuenteRepository implements IFuenteRepository{
    private List<Fuente> fuentes;
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    public FuenteRepository(){
        this.fuentes = new ArrayList<>();
    }

    @Override
    public Long guardar(Fuente fuente) {
        fuente.setId(idGenerator.getAndIncrement());
        this.fuentes.add(fuente);
        return fuente.getId();
    }

    @Override
    public void borrar(Fuente fuente) {
        this.fuentes.remove(fuente);
    }

    @Override
    public List<Fuente> buscarATodos() {
        return this.fuentes.stream().map(fuente -> fuente).toList();
    }

}
