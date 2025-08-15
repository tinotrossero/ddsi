package org.Agregador.models.entities.CriteriosPertenencia;

import lombok.Getter;
import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.List;
@Getter
public class CriterioTitulo implements CriterioDePertenencia {

  private Long id;
  private String titulo;

  public CriterioTitulo(String titulo) {
    this.titulo = titulo;
  }

  @Override
  public List<Hecho> cumpleCriterio(List<Hecho> hechos) {
    return hechos.stream().filter(hecho -> hecho.getTitulo().equals(this.titulo)).toList();
  }
}
