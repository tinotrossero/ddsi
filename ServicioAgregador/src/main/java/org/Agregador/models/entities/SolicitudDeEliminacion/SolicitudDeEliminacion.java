package org.Agregador.models.entities.SolicitudDeEliminacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "solicitud_de_eliminacion")
public class SolicitudDeEliminacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hecho_id", nullable = false)
    private Long hecho_id;

    @Column(name = "descripcion", nullable = false, length = 1000)
    private String descripcion;

    @Column(name = "nombre_usuario")
    private String nombreUsuario;

    @Column(name = "admin_id")
    private Long adminId;

    @Enumerated(EnumType.STRING)
    private TipoEstado estado;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "trazabilidad_id")
    private TrazabilidadSolicitud trazabilidadSolicitud;

    // Constructor sin argumentos requerido por JPA
    protected SolicitudDeEliminacion() {
    }

    public SolicitudDeEliminacion(Long id_hecho, String descripcion, String nombreUsuario) {
        this.hecho_id = id_hecho;
        if (descripcion.length() >= 500 && descripcion.length() <= 1000) {
            this.descripcion = descripcion;
        } else {
            throw new IllegalArgumentException("La descripción debe tener entre 500 y 1000 caracteres.");
        }
        this.nombreUsuario = nombreUsuario;
        this.trazabilidadSolicitud = new TrazabilidadSolicitud();
        this.cambiarEstado(TipoEstado.PENDIENTE);
    }


    public TipoEstado getEstadoActual(){return estado;}

    public void cambiarEstado(TipoEstado estadoNuevo) {
        if (estadoNuevo == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser null");
        }
        if (this.estado == estadoNuevo) {
            return; // ya está en ese estado, no hace nada
        }
        this.estado = estadoNuevo;
        this.trazabilidadSolicitud.agregarEstado(estadoNuevo, LocalDateTime.now());
    }
}