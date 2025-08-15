package org.Agregador.models.dtos.input;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.RequestParam;


@Getter
@Setter
public class QueryParamsHechoInputDTO {
    public String categoria;
    public String fecha_reporte_desde; // ISO-8601
    public String fecha_reporte_hasta; // ISO-8601
    public String fecha_acontecimiento_desde; // ISO-8601
    public String fecha_acontecimiento_hasta; // ISO-8601
    public String lat;
    public String lon;

    public QueryParamsHechoInputDTO(String categoria, String fecha_reporte_desde, String fecha_reporte_hasta, String fecha_acontecimiento_desde, String fecha_acontecimiento_hasta, String lat, String lon) {
        this.categoria = categoria;
        this.fecha_reporte_desde = fecha_reporte_desde;
        this.fecha_reporte_hasta = fecha_reporte_hasta;
        this.fecha_acontecimiento_desde = fecha_acontecimiento_desde;
        this.fecha_acontecimiento_hasta = fecha_acontecimiento_hasta;
        this.lat = lat;
        this.lon = lon;
    }
}
