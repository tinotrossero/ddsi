package org.ServicioEstadisticas.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Setter
@Getter
@Table(name="hecho")
public class Hecho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "id_interno")
    Long idInterno;
    @Column(name = "coleccion")
    String coleccion;
    @Column(name = "titulo")
    String titulo;
    @Column(name = "descripcion")
    String descripcion;
    @Column(name = "provincia")
    String provincia;
    @Column(name = "categoria")
    String categoria;
    @Column(name="fecha_del_hecho")
    LocalDateTime fechaDelHecho;
    @Column(name="fecha_de_carga")
    LocalDateTime fechaDeCarga;
    @Column(name="fecha_de_actualizacion")
    LocalDateTime fechaDeActualizacion;

    public Hecho(Long idInterno, String coleccion, String titulo, String descripcion, String provincia, String categoria, LocalDateTime fechaDelHecho, LocalDateTime fechaDeCarga, LocalDateTime fechaDeActualizacion) {
        this.idInterno = idInterno;
        this.coleccion = coleccion;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.provincia = provincia;
        this.categoria = categoria;
        this.fechaDelHecho = fechaDelHecho;
        this.fechaDeCarga = fechaDeCarga;
        this.fechaDeActualizacion = fechaDeActualizacion;
    }


}