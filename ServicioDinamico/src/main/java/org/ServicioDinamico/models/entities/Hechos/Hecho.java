package org.ServicioDinamico.models.entities.Hechos;


import lombok.Getter;
import lombok.Setter;
import org.ServicioDinamico.models.entities.Hechos.Ubicacion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class Hecho {
    private Long id;
    private String titulo;
    private String descripcion;
    private Categoria categoria;
    private List<ContenidoMultimedia> contenidosMultimedia;
    private LocalDateTime fechaDelHecho;
    private LocalDateTime fechaDeCarga;
    private Ubicacion ubicacion;
    private TipoOrigen origen;
    private Boolean eliminado ;
    private List<Etiqueta> etiqueta;
    private LocalDateTime fechaActualizacion;
    private Boolean procesado;


    public Hecho(Long id, String titulo, String descripcion, Categoria categoria,List<ContenidoMultimedia> contenidosMultimedia, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.contenidosMultimedia = Objects.requireNonNullElseGet(contenidosMultimedia, ArrayList::new);
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = fechaDeCarga;
        this.origen = origen; 
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaDeCarga;
        this.eliminado = false;
        this.procesado = false;
    }
    public Hecho(Long id, String titulo, String descripcion, Categoria categoria, List<ContenidoMultimedia> contenidosMultimedia, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.contenidosMultimedia = Objects.requireNonNullElseGet(contenidosMultimedia, ArrayList::new);
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = LocalDateTime.now();
        this.origen = origen; 
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaDeCarga;
        this.eliminado = false;
        this.procesado = false;
    }
    public Hecho(String titulo, String descripcion, Categoria categoria,List<ContenidoMultimedia> contenidosMultimedia,  Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho) {
        this.id = null;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.contenidosMultimedia = Objects.requireNonNullElseGet(contenidosMultimedia, ArrayList::new);
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = LocalDateTime.now();
        this.origen = origen;
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaDeCarga;
        this.eliminado = false;
        this.procesado = false;
    }


    public Boolean getEliminado(){return eliminado;}
    public double getLatitud(){return ubicacion.getLatitud();}
    public double getLongitud(){return ubicacion.getLongitud();}
    public Long getCategoriaId(){return categoria.getId();}
}
