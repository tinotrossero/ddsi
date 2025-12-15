package org.ServicioDinamico.models.entities.Hechos;


import jakarta.persistence.*;
import lombok.*;
import org.ServicioDinamico.models.entities.Usuario.Usuario;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "hecho_historial")
public class HechoHistorial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación con el hecho original
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hecho_id", nullable = false)
    private Hecho hecho;

    @Column(name="titulo")
    private String titulo;

    @Column(name="descripcion")
    private String descripcion;

    @Column(name="fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

//    // Relación con Usuario TODO, no se como se resuelve en tu controller @Bruno
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "usuario_id", nullable = false)
//    private Usuario usuario;
}