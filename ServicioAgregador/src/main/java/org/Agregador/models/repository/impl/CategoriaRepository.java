package org.Agregador.models.repository.impl;


import org.Agregador.models.entities.Coleccion.Categoria;
import org.Agregador.models.repository.ICategoriaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CategoriaRepository implements ICategoriaRepository {
  private final List<Categoria> categorias;
  private  final AtomicLong idGenerator = new AtomicLong(1);
  public CategoriaRepository(){
    this.categorias = new ArrayList<>();
  }


  @Override
  public void guardar(Categoria categoria) {
      categoria.setId(idGenerator.getAndIncrement());
      this.categorias.add(categoria);
  }

  @Override
  public void borrar(Categoria categoria) {
        this.categorias.remove(categoria);
  }

  @Override
  public List<Categoria> buscarATodos() {
    return this.categorias;
  }

  @Override
  public Categoria buscarID(Long id) {
    return categorias.stream().filter(c -> Objects.equals(c.getId(), id))
        .findFirst()
        .orElse(null);
  }

  @Override
  public Categoria buscarTipo(String tipo) {
    return categorias.stream().filter(c -> Objects.equals(c.getTipo(), tipo))
        .findFirst()
        .orElse(null);
  }

  @Override
  public Boolean existe(String tipo) {
    return categorias.stream().anyMatch(categoria -> categoria.getTipo().equals(tipo));
  }
}
