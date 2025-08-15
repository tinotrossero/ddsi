package org.Agregador.models.dtos.input;



import lombok.Getter;

import java.util.List;

@Getter
public class ColeccionInputDTO {
    Long id;
    String titulo;
    String descripcion;
    List<Long> hechosId;
    List<String> criterioDePertenenciaId;
    String longitud;
    String latitud;
    String distanciaMaximaEnKm;
    String tipoCategoria;
    String fecha_inicio;
    String fecha_fin;
    List<Long> fuentesId;

    public ColeccionInputDTO(String titulo, String descripcion, List<Long> hechosId, List<String> criterioDePertenenciaId, String longitud, String latitud, String distanciaMaximaEnKm, String tipoCategoria, String fecha_inicio, String fecha_fin, List<Long> fuentes) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechosId = hechosId;
        this.criterioDePertenenciaId = criterioDePertenenciaId;
        this.longitud = longitud;
        this.latitud = latitud;
        this.distanciaMaximaEnKm = distanciaMaximaEnKm;
        this.tipoCategoria = tipoCategoria;
        this.fecha_inicio = fecha_inicio;
        this.fecha_fin = fecha_fin;
        this.fuentesId = fuentes;
    }

    public ColeccionInputDTO(String titulo, String descripcion, List<Long> hechosId, List<String> criterioDePertenenciaId, String longitud, String latitud, String distanciaMaximaEnKm, String tipoCategoria, String fecha_inicio, String fecha_fin) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechosId = hechosId;
        this.criterioDePertenenciaId = criterioDePertenenciaId;
        this.longitud = longitud;
        this.latitud = latitud;
        this.distanciaMaximaEnKm = distanciaMaximaEnKm;
        this.tipoCategoria = tipoCategoria;
        this.fecha_inicio = fecha_inicio;
        this.fecha_fin = fecha_fin;
    }

    public ColeccionInputDTO(Long id, String titulo, String descripcion) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;

    }
}
