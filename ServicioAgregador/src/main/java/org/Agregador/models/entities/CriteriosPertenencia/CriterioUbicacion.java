package org.Agregador.models.entities.CriteriosPertenencia;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Coleccion.Ubicacion;

import java.util.List;

@Entity
@Getter
@NoArgsConstructor
@DiscriminatorValue("ubicacion")
public class CriterioUbicacion extends CriterioPertenencia {

  @Embedded
  private Ubicacion ubicacion;

  @Column
  private double distanciaMaximaKm;



  public CriterioUbicacion(Ubicacion ubicacion, double distanciaMaximaKm) {
    this.ubicacion = ubicacion;
    this.distanciaMaximaKm = distanciaMaximaKm;
  }

  @Override
  public List<Hecho> cumpleCriterio(List<Hecho> hechos) {
    return hechos.stream()
            .filter(hecho -> hecho.getUbicacion()
                    .estaCerca(this.ubicacion.getLatitud(), this.ubicacion.getLongitud(), this.distanciaMaximaKm))
            .toList();
  }

  @Override
  public Boolean cumpleCriterio(Hecho hecho) {
    return hecho.getUbicacion()
            .estaCerca(this.ubicacion.getLatitud(), this.ubicacion.getLongitud(), this.distanciaMaximaKm);
  }

    @Override
    public void aniadirDescripcion() {
        this.descripcion = "Lugar: " + ubicacion.getProvincia();
    }
}
