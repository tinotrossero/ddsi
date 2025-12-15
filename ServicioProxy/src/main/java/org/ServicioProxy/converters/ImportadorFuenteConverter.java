package org.ServicioProxy.converters;


import org.ServicioProxy.models.entities.Fuentes.ImportadorFuente;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ImportadorFuenteConverter implements AttributeConverter<ImportadorFuente, String> {

    @Override
    public String convertToDatabaseColumn(ImportadorFuente importadorAdapter) {
        if (importadorAdapter == null) {
            return null;
        }
        return importadorAdapter.getClass().getName();
    }

    @Override
    public ImportadorFuente convertToEntityAttribute(String nombre_clase) {
        if (nombre_clase == null || nombre_clase.isEmpty()) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName(nombre_clase);
            if (ImportadorFuente.class.isAssignableFrom(clazz)) {
                return (ImportadorFuente) clazz.getDeclaredConstructor().newInstance();
            } else {
                throw new IllegalArgumentException("La clase " + nombre_clase + " no implementa ImportadorFuente");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al convertir a ImportadorFuente: " + e.getMessage(), e);
        }


    }



}
