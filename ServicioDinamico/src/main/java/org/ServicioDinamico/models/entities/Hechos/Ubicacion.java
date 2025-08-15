package org.ServicioDinamico.models.entities.Hechos;

public class Ubicacion {

  private String referencia;
  private double latitud;
  private double longitud;

  public Ubicacion(double latitud, double longitud) {
    this.latitud = latitud;
    this.longitud = longitud;
  }



  public double getLatitud() {
    return latitud;
  }

  public double getLongitud() {
    return longitud;
  }
}
