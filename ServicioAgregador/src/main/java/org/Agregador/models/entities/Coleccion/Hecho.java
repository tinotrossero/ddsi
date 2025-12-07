package org.Agregador.models.entities.Coleccion;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.Agregador.models.entities.Usuario.Usuario;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="hecho")
public class Hecho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="id_externo", nullable = true)
    private Long idExterno;


    private String titulo;

    @Column(name="descripcion", columnDefinition = "TEXT")
    private String descripcion;


    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "hecho_id") // FK en la tabla contenido_multimedia
    private List<ContenidoMultimedia> contenidosMultimedia;

    @Column(nullable=false)
    private LocalDateTime fechaDelHecho;
    @Column(nullable=false)
    private LocalDateTime fechaDeCarga;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="fuente_id", nullable = false)
    private Fuente fuente;

    @Embedded
    private Ubicacion ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TipoOrigen origen;

    @Column(name="eliminado")
    private Boolean eliminado;

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
    @JoinTable(
            name = "hecho_etiqueta",
            joinColumns = @JoinColumn(name = "hecho_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id")
    )
    private List<Etiqueta> etiqueta;

    @Column(name="fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name="procesado")
    private Boolean procesado;
    // Agrego lista de criterios que cumple

    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "hecho_consenso",
            joinColumns = @JoinColumn(name = "hecho_id"),
            inverseJoinColumns = @JoinColumn(name = "consenso_id")
    )
    private Set<Consenso> tipoConsensos; //SET DADO QUE UN MISMO CONSENSO NO PUEDE APARECER DOS VECES

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name="cantVecesPedidoDetalle")
    private Integer cantVecesPedidoDetalle;


    // CONSTRUCTOR PARA HECHO PROXY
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
        this.cantVecesPedidoDetalle = 0;
    }

    // CONSTRUCTOR PARA HECHO DINAMICO
    public Hecho(Long id, String titulo, String descripcion, Categoria categoria, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, LocalDateTime fechaActualizacion, List<ContenidoMultimedia> contenidosMultimedia, Fuente fuente, Usuario usuario) {
        this.idExterno = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.origen = origen;
        this.etiqueta = new ArrayList<>();
        this.fechaActualizacion = fechaActualizacion;
        this.fechaDeCarga = fechaDeCarga;
        this.eliminado = false;
        this.tipoConsensos = new HashSet<>();
        this.contenidosMultimedia = contenidosMultimedia;
        this.fuente = fuente;
        this.usuario = usuario;
        this.cantVecesPedidoDetalle = 0;
    }

    // CONSTRUCTOR PARA HECHO ESTATICO

      public Hecho(Long id, String titulo, String descr, Categoria categoria, Ubicacion ubicacion, TipoOrigen tipoOrigen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, LocalDateTime fechaActualizacion, Fuente fuente){
        this.idExterno = id;
        this.titulo = titulo;
        this.descripcion = descr;
        this.categoria = categoria;
        this.ubicacion = ubicacion;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = fechaDeCarga;
        this.fuente = fuente;
        this.eliminado = false;
        this.origen = tipoOrigen;
        this.tipoConsensos = new HashSet<>();
        this.fechaActualizacion = fechaActualizacion;
        this.cantVecesPedidoDetalle = 0;
      }


    public Boolean consensuado(Consenso consenso){
        return tipoConsensos.contains(consenso);
    }
    public TipoFuente obtenerTipoFuente(){return this.getFuente().getTipoFuente();}



}