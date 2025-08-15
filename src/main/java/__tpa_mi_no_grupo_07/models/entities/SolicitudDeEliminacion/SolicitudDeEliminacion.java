package __tpa_mi_no_grupo_07.models.entities.SolicitudDeEliminacion;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Usuario.Administrador;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SolicitudDeEliminacion {

    private Long id;
    private Long hecho_id;
    private String descripcion;
    private String solicitante;
    private Administrador adminEncargado;
    //private Estado estado;
    private TipoEstado estado;

    public SolicitudDeEliminacion(Long id, String descripcion, String solicitante) {
        this.hecho_id = id;
        if (descripcion.length() >= 500 ){
            this.descripcion = descripcion;
        }else {
            throw new IllegalArgumentException("La descripción debe tener al menos 500 caracteres.");
        }
        this.solicitante = solicitante;
        //this.estado = new Estado();
        //estado.setEstadoActual(estado.getEstadoActual());
        this.estado = TipoEstado.PENDIENTE;
    }

    /*public void aceptarEliminacion(){
        hecho.setEliminado(true);
        estado.setEstadoActual(TipoEstado.ACEPTADO);
    }
    public void rechazarEliminacion(){
        estado.setEstadoActual(TipoEstado.RECHAZADO);
    }*/

    public TipoEstado getEstadoActual(){return estado;}
}
