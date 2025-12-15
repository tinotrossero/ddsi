package org.Agregador.models.entities.Coleccion;

import jakarta.persistence.Embeddable;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class Ubicacion {
    private String referencia;
    private Double latitud;
    private Double longitud;
    private String provincia;


    public Ubicacion() {}

    public Ubicacion(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Ubicacion(Double latitud, Double longitud, String provincia) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.provincia = provincia;
    }

    // Y en el constructor que acepta provincia, asegurar que nunca sea null
    public Ubicacion(Double latitud, Double longitud, String referencia, String provincia) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.referencia = referencia;
        this.provincia = provincia;
    }

//    private String obtenerProvincia(Double lat, Double lon, boolean usarAPI) {
//        if (lat == null || lon == null) {
//            return "Desconocida";
//        }
//        if (usarAPI) {
//            try {
//                String provinciaAPI = obtenerProvinciaDesdeCoordenadas(lat, lon);
//                if (provinciaAPI != null && !provinciaAPI.isEmpty()) {
//                    return provinciaAPI;
//                }
//            } catch (Exception e) {
//                System.err.println("API no disponible, usando método aproximado");
//            }
//        }
//
//        return obtenerProvinciaAproximada(lat, lon);
//    }

    //    private String obtenerProvinciaDesdeCoordenadas(Double lat, Double lon) throws Exception {
//        String urlString = String.format(java.util.Locale.US,
//                "https://apis.datos.gob.ar/georef/api/ubicacion?lat=%f&lon=%f",
//                lat, lon
//        );
//
//        URL url = new URL(urlString);
//        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//        conn.setRequestMethod("GET");
//        conn.setConnectTimeout(3000);
//        conn.setReadTimeout(3000);
//
//        int status = conn.getResponseCode();
//        if (status != 200) {
//            throw new Exception("Error en la API, status: " + status);
//        }
//
//        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
//        String inputLine;
//        StringBuilder content = new StringBuilder();
//        while ((inputLine = in.readLine()) != null) {
//            content.append(inputLine);
//        }
//        in.close();
//        conn.disconnect();
//
//        JSONObject obj = new JSONObject(content.toString());
//        JSONObject ubicacion = obj.optJSONObject("ubicacion");
//        if (ubicacion != null) {
//            JSONObject provinciaObj = ubicacion.optJSONObject("provincia");
//            if (provinciaObj != null) {
//                return provinciaObj.optString("nombre", "Desconocida");
//            }
//        }
//
//        return "Desconocida";
//    }
    public void calcularProvincia(){
        this.provincia = this.obtenerProvinciaAproximada(this.latitud,this.longitud);
    }
    private String obtenerProvinciaAproximada(Double lat, Double lon) {
        if (lat == null || lon == null) return "Desconocida";

        // Primero verificamos si está dentro de Argentina
        if (!estaEnArgentina(lat, lon)) {
            return "Desconocida";
        }

        // Ciudad Autónoma de Buenos Aires
        if (lat >= -34.705 && lat <= -34.520 && lon >= -58.530 && lon <= -58.335)
            return "Ciudad Autónoma de Buenos Aires";

        // Buenos Aires
        if (lat >= -41.000 && lat <= -33.000 && lon >= -63.000 && lon <= -56.000)
            return "Buenos Aires";

        // Córdoba
        if (lat >= -35.000 && lat <= -29.000 && lon >= -65.500 && lon <= -61.500)
            return "Córdoba";

        // Santa Fe
        if (lat >= -34.000 && lat <= -28.000 && lon >= -62.500 && lon <= -58.500)
            return "Santa Fe";

        // Mendoza
        if (lat >= -37.000 && lat <= -32.000 && lon >= -70.000 && lon <= -66.500)
            return "Mendoza";

        // San Juan
        if (lat >= -32.000 && lat <= -29.500 && lon >= -69.500 && lon <= -67.000)
            return "San Juan";

        // San Luis
        if (lat >= -36.000 && lat <= -32.000 && lon >= -67.500 && lon <= -65.500)
            return "San Luis";

        // La Rioja
        if (lat >= -30.500 && lat <= -28.000 && lon >= -68.500 && lon <= -66.500)
            return "La Rioja";

        // Jujuy
        if (lat >= -24.500 && lat <= -21.500 && lon >= -66.500 && lon <= -64.500)
            return "Jujuy";

        // Salta
        if (lat >= -26.000 && lat <= -22.000 && lon >= -66.500 && lon <= -62.500)
            return "Salta";

        // Tucumán
        if (lat >= -28.000 && lat <= -26.000 && lon >= -66.000 && lon <= -64.500)
            return "Tucumán";

        // Catamarca
        if (lat >= -29.000 && lat <= -25.500 && lon >= -68.500 && lon <= -66.000)
            return "Catamarca";

        // La Pampa
        if (lat >= -39.500 && lat <= -35.500 && lon >= -67.500 && lon <= -63.500)
            return "La Pampa";

        // Río Negro
        if (lat >= -42.000 && lat <= -38.000 && lon >= -71.000 && lon <= -62.500)
            return "Río Negro";

        // Chubut
        if (lat >= -46.000 && lat <= -42.000 && lon >= -71.500 && lon <= -63.500)
            return "Chubut";

        // Santa Cruz
        if (lat >= -52.000 && lat <= -46.000 && lon >= -72.500 && lon <= -65.500)
            return "Santa Cruz";

        // Tierra del Fuego
        if (lat >= -55.000 && lat <= -52.500 && lon >= -68.500 && lon <= -64.500)
            return "Tierra del Fuego, Antártida e Islas del Atlántico Sur";

        // Santiago del Estero
        if (lat >= -30.000 && lat <= -25.500 && lon >= -64.500 && lon <= -61.500)
            return "Santiago del Estero";

        // Formosa
        if (lat >= -26.500 && lat <= -21.500 && lon >= -62.500 && lon <= -57.500)
            return "Formosa";

        // Chaco
        if (lat >= -28.000 && lat <= -24.500 && lon >= -63.500 && lon <= -58.500)
            return "Chaco";

        // Corrientes
        if (lat >= -30.500 && lat <= -27.000 && lon >= -59.500 && lon <= -55.500)
            return "Corrientes";

        // Misiones - MEJORADO con límites más precisos
        if (lat >= -28.000 && lat <= -25.500 && lon >= -56.500 && lon <= -53.500) {
            // Para el resto de Misiones
            return "Misiones";
        }

        // Entre Ríos
        if (lat >= -34.000 && lat <= -30.500 && lon >= -60.500 && lon <= -57.500)
            return "Entre Ríos";

        // Neuquén
        if (lat >= -41.000 && lat <= -36.000 && lon >= -71.500 && lon <= -68.000)
            return "Neuquén";

        return "Desconocida";
    }

    private boolean estaEnArgentina(Double lat, Double lon) {
        // Límites aproximados de Argentina
        return lat >= -55.0 && lat <= -21.0 && lon >= -73.0 && lon <= -53.0;
    }

    public boolean estaCerca(Double otraLatitud, Double otraLongitud, Double distanciaMaximaKm) {
        if (this.latitud == null || this.longitud == null || otraLatitud == null || otraLongitud == null) {
            return false;
        }

        double radioTierra = 6371;
        double dLat = Math.toRadians(otraLatitud - this.latitud);
        double dLon = Math.toRadians(otraLongitud - this.longitud);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(this.latitud)) * Math.cos(Math.toRadians(otraLatitud)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distancia = radioTierra * c;

        return distancia <= distanciaMaximaKm;
    }
}