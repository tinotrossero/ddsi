package org.ServicioDinamico.models.entities.Hechos;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.ServicioDinamico.models.entities.Hechos.Ubicacion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
    @Column(name="titulo")
    private String titulo;

    @Column(name="descripcion", columnDefinition = "TEXT")
    private String descripcion;

//    @ManyToOne(fetch = FetchType.EAGER)
//    @JoinColumn(name = "categoria_id")
    @Column
    private String categoria;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "hecho_id")
    private List<ContenidoMultimedia> contenidosMultimedia;

    @Column(nullable=false)
    private LocalDateTime fechaDelHecho;

    @Column(nullable=false)
    private LocalDateTime fechaDeCarga;

    @Embedded
    private Ubicacion ubicacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TipoOrigen origen;

    @Column(name="eliminado")
    private Boolean eliminado ;

    @Column(name="validado")
    private Boolean validado;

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

    @Column(name="idUsuario")
    private Long idUsuario;

    @Column(name="id_admin_externo")
    private Long idAdminExterno;

    public Hecho(Long id, String titulo, String descripcion,String categoria, List<ContenidoMultimedia> contenidosMultimedia, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, Long idUsuario) {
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
        this.validado = true;
        this.eliminado = false;
        this.procesado = false;
        this.idUsuario = idUsuario;
    }
    public Hecho(Long id, String titulo, String descripcion, String categoria, List<ContenidoMultimedia> contenidosMultimedia, Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, Long idUsuario) {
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
        this.validado = true;
        this.eliminado = false;
        this.procesado = false;
        this.idUsuario = idUsuario;
    }
    public Hecho(String titulo, String descripcion,String categoria, List<ContenidoMultimedia> contenidosMultimedia,  Ubicacion ubicacion, TipoOrigen origen, LocalDateTime fechaDelHecho, Long idUsuario) {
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
        this.validado = true;
        this.eliminado = false;
        this.procesado = false;
        this.idUsuario = idUsuario;
    }

    // CONSTRUCTOR PARA TESTEO CON AGREGADOR
//    public Hecho(String titulo, String descripcion){
//        this.titulo = titulo;
//        this.descripcion = descripcion;
//
//        // Categoria dummy
//        //this.categoria = new Categoria("Dummy");
//
//        // Ubicacion dummy
//        this.ubicacion = new Ubicacion(-34.6037, -58.3816); // Ejemplo: Buenos Aires
//        this.ubicacion.setReferencia("Ubicación dummy");
//
//        // Fecha
//        this.fechaDelHecho = LocalDateTime.now();
//        this.fechaDeCarga = LocalDateTime.now();
//        this.fechaActualizacion = this.fechaDeCarga;
//
//        // Contenidos y etiquetas vacíos
//        this.contenidosMultimedia = new ArrayList<>();
//        this.etiqueta = new ArrayList<>();
//
//        // Origen dummy
//        this.origen = TipoOrigen.CARGA_MANUAL;
//
//        // Flags
//        this.validado = true;
//        this.eliminado = false;
//        this.procesado = false;
//    }


}
