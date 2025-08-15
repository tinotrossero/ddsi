package org.ServicioDinamico.models.dtos.input;

import lombok.Getter;
import lombok.Setter;
import org.ServicioDinamico.models.entities.Hechos.*;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class HechoInputDTO {
    
    // ToDo completar cuando este el controller
    public Long Id;
    public String titulo;
    public String descripcion;
    public Long categoriaId;
    public double latitud;
    public double longitud;
    public List<ContenidoMultimediaDTO> contenidosMultimedia;
    public String fechaDelHecho;
    public List<String> etiquetas;

}
