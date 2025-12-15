package org.ServicioProxy.converters;

import org.ServicioProxy.models.entities.Fuentes.ImportadorFuente;

public class ImportadorFuenteFileUtil {
    public static String toText(ImportadorFuente fuente) {
        if (fuente == null) {
            return "";
        }
        return fuente.getClass().getName();
    }

    public static ImportadorFuente fromText(String nombreClase) {
        if (nombreClase == null || nombreClase.isEmpty()) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName(nombreClase);
            if (ImportadorFuente.class.isAssignableFrom(clazz)) {
                return (ImportadorFuente) clazz.getDeclaredConstructor().newInstance();
            } else {
                throw new IllegalArgumentException("La clase " + nombreClase + " no implementa ImportadorFuente");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al convertir a ImportadorFuente: " + e.getMessage(), e);
        }
    }
}
