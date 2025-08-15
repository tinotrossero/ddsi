package org.Agregador.models.entities.Coleccion;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class Fuente {
    private TipoFuente tipoFuente;
    private String ruta;
    private Long idInterno;
    private Long idExterno;

    public Fuente(TipoFuente tipoFuente, String ruta){
        this.tipoFuente = tipoFuente;
        this.ruta = ruta;
    }

    public Fuente(TipoFuente tipoFuente, Long idExterno){
        this.tipoFuente = tipoFuente;
        this.idExterno = idExterno;
    }
    public Fuente(TipoFuente tipoFuente){
        this.tipoFuente = tipoFuente;
    }
}
