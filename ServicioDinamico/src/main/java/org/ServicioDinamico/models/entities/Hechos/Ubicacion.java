package org.ServicioDinamico.models.entities.Hechos;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Embeddable
public class Ubicacion {

    private String referencia;
    private Double latitud;
    private Double longitud;

    // Constructor sin argumentos requerido por JPA
    public Ubicacion() {
    }

    // Constructor para crear una nueva ubicación
    public Ubicacion(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }
}
