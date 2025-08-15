package org.Agregador.models.repository;

import org.Agregador.models.entities.Coleccion.Categoria;

import java.util.List;

public interface ICategoriaRepository {
        public void guardar(Categoria categoria);
        public void borrar(Categoria categoria);
        public List<Categoria> buscarATodos();
        public Categoria buscarID(Long id);
        public Categoria buscarTipo(String tipo);
        public Boolean existe(String tipo);
}
