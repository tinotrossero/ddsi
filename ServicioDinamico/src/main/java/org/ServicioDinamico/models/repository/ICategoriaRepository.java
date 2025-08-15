package org.ServicioDinamico.models.repository;

import org.ServicioDinamico.models.entities.Hechos.Categoria;
import java.util.List;

public interface ICategoriaRepository {
    public void guardar(Categoria categoria);
    public void borrar(Categoria categoria);
    public List<Categoria> buscarATodos();
    public Categoria buscar_por_ID(Long id);
    public Categoria buscarTipo(String tipo);
}

