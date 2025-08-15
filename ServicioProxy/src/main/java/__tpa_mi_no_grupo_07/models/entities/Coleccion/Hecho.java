package __tpa_mi_no_grupo_07.models.entities.Coleccion;


import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
    private Fuente fuente; // En lugar del atributo tipoFuente
    //private TipoFuente tipoFuente;
    private Ubicacion ubicacion;
    private TipoOrigen origen;
    private Boolean eliminado ;
    private List<Etiqueta> etiqueta;
    private LocalDateTime fechaActualizacion;
    private Boolean procesado;
    //private Fuente fuente;

    public Hecho(Long id, String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, LocalDateTime fechaActualizacion, Fuente fuente) {
        this.id = id;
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
    }

    public Hecho(Long id, String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, Fuente fuente) {
        this.id = id;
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
        this.fechaActualizacion = fechaDeCarga;
        this.eliminado = false;
        this.procesado = false;
    }
    public Hecho(Long id, String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = LocalDateTime.now();
        this.origen = origen; 
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaDeCarga;
        this.eliminado = false;
        this.procesado = false;
    }
    public Hecho( String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, Fuente fuente) {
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

    }

   // public TipoFuente getTipoFuente(){
   //    return this.fuente.getTipo();
   // };


//    public Boolean getEliminado(){return eliminado;}
//    public double getLatitud(){return ubicacion.getLatitud();}
//    public double getLongitud(){return ubicacion.getLongitud();}
//    public Long getCategoriaId(){return categoria.getId();}



}
