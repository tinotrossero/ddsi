package org.Agregador.models.entities.CriteriosPertenencia;


import lombok.Getter;
import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.ArrayList;
import java.util.List;
@Getter
public class CriterioCompuesto implements CriterioDePertenencia {

  private Long id;
  private List<CriterioDePertenencia> criterios = new ArrayList<>();

  @Override
  public List<Hecho> cumpleCriterio(List<Hecho> hechos) {
    for (CriterioDePertenencia criterio : criterios) {
      hechos = criterio.cumpleCriterio(hechos);
    }
    return hechos;
  }

  public void addCriterio(CriterioDePertenencia criterio) {
    criterios.add(criterio);
  }
}
