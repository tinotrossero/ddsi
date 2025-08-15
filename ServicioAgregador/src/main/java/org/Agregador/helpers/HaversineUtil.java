package org.Agregador.helpers;

import org.springframework.stereotype.Component;

@Component
public class HaversineUtil {

    private static final int RADIO_TIERRA_KM = 6371;
    //private static final double RADIO_BUSQUEDA_KM = 10.0; // Radio fijo

    public boolean estaDentroDelRadio(double latOrigen, double lonOrigen, double lat, double lon, double radio) {
        double latDist = Math.toRadians(lat - latOrigen);
        double lonDist = Math.toRadians(lon - lonOrigen);

        double a = Math.sin(latDist / 2) * Math.sin(latDist / 2)
                + Math.cos(Math.toRadians(latOrigen)) * Math.cos(Math.toRadians(lat))
                * Math.sin(lonDist / 2) * Math.sin(lonDist / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distancia = RADIO_TIERRA_KM * c;

        return distancia <= radio;
    }

}