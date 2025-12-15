package org.ServicioEstadisticas.models.dtos.output;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EstadisticasDTO {
    private String provinciaMayorHechosColeccion;
    private String categoriaMayorHechos;
    private String provinciaMayorHechosCategoria;
    private Integer horaMayorHechosCategoria;
    private Long solicitudesEliminacionSpam;
}
