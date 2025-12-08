package org.ServicioEstatico.models.entities.Coleccion;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Ubicacion {

  @Column(name = "ubicacion_referencia", nullable = true)
  private String referencia;

  @Column(name = "latitud", nullable = false)
  private double latitud;

  @Column(name = "longitud", nullable = false)
  private double longitud;

  public Ubicacion(double latitud, double longitud) {
    this.latitud = latitud;
    this.longitud = longitud;
  }

  public boolean estaCerca(double otraLatitud, double otraLongitud, double distanciaMaximaKm) {
    double radioTierra = 6371; // Radio de la Tierra en kilómetros

    double dLat = Math.toRadians(otraLatitud - this.latitud);
    double dLon = Math.toRadians(otraLongitud - this.longitud);

    double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
        Math.cos(Math.toRadians(this.latitud)) * Math.cos(Math.toRadians(otraLatitud)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2);

    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    double distancia = radioTierra * c;

    return distancia <= distanciaMaximaKm;
  }

  public double getLatitud() {
    return latitud;
  }

  public double getLongitud() {
    return longitud;
  }
}
