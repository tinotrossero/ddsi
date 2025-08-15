package org.Agregador.models.repository.impl;

import org.Agregador.models.entities.Usuario.Contribuyente;
import org.Agregador.models.entities.Usuario.Usuario;
import org.Agregador.models.repository.IContribuyenteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ContribuyenteRepository implements IContribuyenteRepository {
    private List<Contribuyente> contribuyentes;
    private final AtomicLong idGenerator = new AtomicLong(1);
    public ContribuyenteRepository(){
        this.contribuyentes = new ArrayList<>();
    }


    @Override
    public void guardar(Contribuyente contribuyente) {
        if(contribuyente.getId()!=null){
            contribuyente.setId(idGenerator.getAndIncrement());
            this.contribuyentes.add(contribuyente);
        }
    }

    @Override
    public void guardar(List<Contribuyente> listaContribuyentes) {
        contribuyentes.addAll(listaContribuyentes);
    }



    @Override
    public List<Contribuyente> buscarATodos() {
        return this.contribuyentes.stream().toList();
    }

    @Override
    public Contribuyente buscarID(Long id) {
        return contribuyentes.stream().filter(contribuyente -> Objects.equals(contribuyente.getId(), id))
                .findFirst()
                .orElse(null);
    }



    @Override
    public void actualizar(Contribuyente contribuyenteActualizado) {
        for (int i = 0; i < contribuyentes.size(); i++) {
            Contribuyente contribuyenteExistente = contribuyentes.get(i);
            if (Objects.equals(contribuyenteExistente.getId(), contribuyenteActualizado.getId())) {
                contribuyentes.set(i, contribuyenteActualizado);
                return;
            }
        }
        throw new NoSuchElementException("No se encontró un usuario con ID: " + contribuyenteActualizado.getId());
    }

    @Override
    public Contribuyente buscarPorUsuario(Long idUsuario){
        return contribuyentes.stream().filter(contribuyente -> Objects.equals(contribuyente.getUsuario().getId(), idUsuario))
                .findFirst()
                .orElse(null);
    }
}
