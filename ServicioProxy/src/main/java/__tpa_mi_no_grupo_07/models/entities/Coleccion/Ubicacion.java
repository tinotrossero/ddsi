package __tpa_mi_no_grupo_07.models.entities.Coleccion;

public class Ubicacion {

  private String referencia;
  private double latitud;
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
