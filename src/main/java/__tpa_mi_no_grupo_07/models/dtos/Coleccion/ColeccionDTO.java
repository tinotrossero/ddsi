package __tpa_mi_no_grupo_07.models.dtos.Coleccion;


import lombok.Data;

import java.util.List;

@Data
public class ColeccionDTO {
    // private String id;
    private List<String> hechos;
    private String titulo;
    private String descripcion;
    private String fuente;
    private String criterioDePertenencia;

}
