package org.Agregador.models.entities.SolicitudDeEliminacion;

import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.Date;
import java.util.List;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TrazabilidadSolicitud {

    private List<EstadoConFecha> estadosConFechas;

    public TrazabilidadSolicitud() {
        this.estadosConFechas = new ArrayList<>();
    }

    public void agregarEstado(TipoEstado estado, LocalDateTime fecha) {
        estadosConFechas.add(new EstadoConFecha(estado, fecha));
    }

    public List<EstadoConFecha> getEstadosConFechas() {
        return estadosConFechas;
    }

    public static class EstadoConFecha {
        private TipoEstado estado;
        private LocalDateTime fecha;

        public EstadoConFecha(TipoEstado estado, LocalDateTime fecha) {
            this.estado = estado;
            this.fecha = fecha;
        }

        public TipoEstado getEstado() {
            return estado;
        }

        public LocalDateTime getFecha() {
            return fecha;
        }

        public void setEstado(TipoEstado estado) {
            this.estado = estado;
        }

        public void setFecha(LocalDateTime fecha) {
            this.fecha = fecha;
        }
    }
}