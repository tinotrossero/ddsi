package org.Agregador.models.entities.SolicitudDeEliminacion;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import java.time.LocalDateTime;
import java.util.ArrayList;

@Getter
@Setter
@Entity
@Table(name = "trazabilidad_solicitud")
public class TrazabilidadSolicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "trazabilidad_id")
    private List<EstadoConFecha> estadosConFechas;

    public TrazabilidadSolicitud() {
        this.estadosConFechas = new ArrayList<>();
    }

    public void agregarEstado(TipoEstado estado, LocalDateTime fecha) {
        estadosConFechas.add(new EstadoConFecha(estado, fecha));
    }


    @Getter
    @Setter
    @Entity
    @Table(name = "estado_con_fecha")
    public static class EstadoConFecha {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private TipoEstado estado;
        private LocalDateTime fecha;

        // Constructor sin argumentos requerido por JPA
        protected EstadoConFecha() {
        }

        public EstadoConFecha(TipoEstado estado, LocalDateTime fecha) {
            this.estado = estado;
            this.fecha = fecha;
        }
    }
}