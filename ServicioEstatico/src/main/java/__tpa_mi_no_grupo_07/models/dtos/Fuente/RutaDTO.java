package __tpa_mi_no_grupo_07.models.dtos.Fuente;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class RutaDTO {
    private String nombre;
    private String ruta;
    private MultipartFile archivo;
}
