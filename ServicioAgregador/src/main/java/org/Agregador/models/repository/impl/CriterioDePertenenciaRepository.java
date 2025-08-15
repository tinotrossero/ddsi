package org.Agregador.models.repository.impl;


import org.Agregador.models.entities.CriteriosPertenencia.CriterioDePertenencia;
import org.Agregador.models.repository.ICriterioDePertenenciaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class CriterioDePertenenciaRepository implements ICriterioDePertenenciaRepository {
    private List<CriterioDePertenencia> criterioDePertenencias;

    public CriterioDePertenenciaRepository(){
        this.criterioDePertenencias = new ArrayList<>();
    }

    @Override
    public void guardar(CriterioDePertenencia criterioDePertenencia) {
        this.criterioDePertenencias.add(criterioDePertenencia);
    }

    @Override
    public void borrar(CriterioDePertenencia criterioDePertenencia) {
        this.criterioDePertenencias.remove(criterioDePertenencia);
    }
    @Override
    public CriterioDePertenencia buscarID(Long id) {
        return criterioDePertenencias.stream().filter(criterioDePertenencia ->
                        Objects.equals(criterioDePertenencia.getId(), id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public CriterioDePertenencia buscarPorNombre(String normalizado) {
        return null;
    }
}
