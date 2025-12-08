package org.ServicioEstatico.models.entities.Coleccion;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class ContenidoMultimedia {

    @Column(name = "ruta", nullable = false)
    String ruta;

    @Enumerated(EnumType.STRING)
    TipoMultimedia tipo;
}
