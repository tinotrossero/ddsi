package org.Agregador.models.dtos.input;



import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
public class ColeccionInputDTO {
    Long id;
    String titulo;
    String descripcion;
    List<Long> hechosId;
    List<Long> criterioDePertenenciaId;
    String longitud;
    String latitud;
    String distanciaMaximaEnKm;
    String tipoCategoria;
    String fecha_inicio;
    String fecha_fin;
    String tipoConsenso;
    List<Long> fuentesId;

    public ColeccionInputDTO(String titulo, String descripcion, List<Long> hechosId, List<Long> criterioDePertenenciaId, String longitud, String latitud, String distanciaMaximaEnKm, String tipoCategoria, String fecha_inicio, String fecha_fin, List<Long> fuentesId) {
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
        this.fuentesId = fuentesId;
        // this.provincia = provincia;
    }

    public ColeccionInputDTO(String titulo, String descripcion, List<Long> hechosId, List<Long> criterioDePertenenciaId, String longitud, String latitud, String distanciaMaximaEnKm, String tipoCategoria, String fecha_inicio, String fecha_fin) {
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
