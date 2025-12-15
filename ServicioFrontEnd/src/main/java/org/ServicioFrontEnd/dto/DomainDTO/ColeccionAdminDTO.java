package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;

import java.util.List;

@Data
public class ColeccionAdminDTO {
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
    String tipoConsenso;
    List<Long> fuentesId;
}
