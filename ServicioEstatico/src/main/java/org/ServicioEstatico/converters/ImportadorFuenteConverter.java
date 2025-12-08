package org.ServicioEstatico.converters;


import org.ServicioEstatico.models.entities.Fuentes.ImportadorFuente;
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
    public ImportadorFuente convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName(dbData);
            if (ImportadorFuente.class.isAssignableFrom(clazz)) {
                return (ImportadorFuente) clazz.getDeclaredConstructor().newInstance();
            } else {
                throw new IllegalArgumentException("La clase " + dbData + " no implementa ImportadorFuente");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error al convertir a ImportadorFuente: " + e.getMessage(), e);
        }
        
        
    }



}
