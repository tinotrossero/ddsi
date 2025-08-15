package org.Agregador.models.entities.CriteriosPertenencia;


import lombok.Getter;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Coleccion.Ubicacion;

import java.util.List;
@Getter
public class CriterioUbicacion implements CriterioDePertenencia {

  private Long id;
  private final Ubicacion ubicacion;

  private final double distanciaMaximaKm;

  public CriterioUbicacion(Ubicacion ubicacion, double distanciaMaximaKm) {
    this.ubicacion = ubicacion;
    this.distanciaMaximaKm = distanciaMaximaKm;
  }

  @Override
  public List<Hecho> cumpleCriterio(List<Hecho> hechos) {
    return hechos.stream().filter(hecho -> hecho.getUbicacion()
        .estaCerca(this.ubicacion.getLatitud(), this.ubicacion.getLongitud(), this.distanciaMaximaKm)).toList();
  }
}
