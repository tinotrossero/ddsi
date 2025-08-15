package __tpa_mi_no_grupo_07.models.dtos.Coleccion;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;


@Data
public class HechoDTO {

    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private String fecha_hecho;
    private String created_at;
    private String updated_at;
    private String fuente_id;

}
