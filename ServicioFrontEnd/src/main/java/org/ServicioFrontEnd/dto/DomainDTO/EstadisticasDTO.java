package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;

@Data
public class EstadisticasDTO {
    private String provinciaMayorHechosColeccion;
    private String categoriaMayorHechos;
    private String provinciaMayorHechosCategoria;
    private Integer horaMayorHechosCategoria;
    private Long solicitudesEliminacionSpam;
}
