package __tpa_mi_no_grupo_07.models.entities.Coleccion;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Categoria {
    private Long id;
    private String tipo;

    public Categoria(String tipo){this.tipo = tipo;}
    public Categoria(Long id,String tipo){
        this.tipo = tipo;
        this.id = id;
    }
}
