package org.Agregador.models.repository;


import org.Agregador.models.entities.CriteriosPertenencia.CriterioDePertenencia;

public interface ICriterioDePertenenciaRepository {
    public void guardar(CriterioDePertenencia criterioDePertenencia);
    public void borrar(CriterioDePertenencia criterioDePertenencia);
    public CriterioDePertenencia buscarID(Long id);
    public CriterioDePertenencia buscarPorNombre(String normalizado);

}
