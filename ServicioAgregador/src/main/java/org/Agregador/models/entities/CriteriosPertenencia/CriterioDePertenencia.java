package org.Agregador.models.entities.CriteriosPertenencia;



import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.List;

public interface CriterioDePertenencia {
  public Long getId();
  public List<Hecho> cumpleCriterio(List<Hecho> hechos);

}
