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
@Table(name = "estadistica")
public class Estadistica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provincia_mayor_hechos_coleccion")
    private String provinciaMayorHechosColeccion;

    @Column(name = "categoria_mayor_hechos")
    private String categoriaMayorHechos;

    @Column(name = "provincia_mayor_hechos_categoria")
    private String provinciaMayorHechosCategoria;

    @Column(name = "hora_mayor_hechos_categoria")
    private Integer horaMayorHechosCategoria;

    @Column(name = "solicitudes_eliminacion_spam")
    private Long solicitudesEliminacionSpam;

    @Column(name = "fecha_calculo")
    private LocalDateTime fechaCalculo;
}
