package org.Agregador.models.entities.Coleccion;


import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class Hecho {
    private Long id;
    private Long idExterno;
    private String titulo;
    private String descripcion;
    private Categoria categoria;
    private List<ContenidoMultimedia> contenidosMultimedia;
    private LocalDateTime fechaDelHecho;
    private LocalDateTime fechaDeCarga;
    private Fuente fuente;
    // El hecho tiene que saber de qué fuente viene. En caso de ser eliminado (soft-delete)
    // La instancia de fuente tiene que saber que ese Hecho no debe volver a ser enviado al Agregador.
    private Ubicacion ubicacion;
    private TipoOrigen origen;
    private Boolean eliminado;
    private List<Etiqueta> etiqueta;
    private LocalDateTime fechaActualizacion;
    private Boolean procesado;
    // Agrego lista de criterios que cumple
    private Set<TipoConsenso> tipoConsensos; //SET DADO QUE UN MISMO CONSENSO NO PUEDE APARECER DOS VECES

    public Hecho(String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, LocalDateTime fechaActualizacion, Fuente fuente, List<ContenidoMultimedia> contMM) {
        this.id = null;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        // this.tipoFuente = tipoFuente;
        this.fuente = fuente;
        this.fechaDeCarga = fechaDeCarga;
        this.origen = origen;
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaActualizacion;
        this.eliminado = false;
        this.procesado = false;
        this.tipoConsensos = new HashSet<>();
        this.contenidosMultimedia = contMM;
    }


    public Hecho(Long idExterno, String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, Fuente fuente) {
        this.idExterno =  idExterno;
        this.id = null;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = LocalDateTime.now();
        this.origen = origen;
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaDeCarga;
        this.fuente = fuente;
        this.eliminado = false;
        this.tipoConsensos = new HashSet<>();
        this.contenidosMultimedia = new ArrayList<>();
    }

    public Hecho(Long idExterno, String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, LocalDateTime fechaActualizacion, Fuente fuente) {
        this.idExterno =  idExterno;
        this.id = null;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaActualizacion;
        this.fechaDeCarga = fechaDeCarga;
        this.fuente = fuente;
        this.eliminado = false;
        this.tipoConsensos = new HashSet<>();
        this.contenidosMultimedia = new ArrayList<>();
    }

    public Hecho( String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, Fuente fuente, List<ContenidoMultimedia> contenidosMultimedia) {
        this.id = null;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = LocalDateTime.now();
        this.origen = origen;
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaDeCarga;
        this.fuente = fuente;
        this.eliminado = false;
        this.tipoConsensos = new HashSet<>();
        this.contenidosMultimedia = contenidosMultimedia;
    }

    public Boolean consensuado(TipoConsenso consenso){
        return tipoConsensos.contains(consenso);
    }




}