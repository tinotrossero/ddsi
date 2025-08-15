package org.ServicioDinamico.models.entities.Usuario;

public class Administrador {
    private String nombreCompleto;
    private Usuario usuario;

    public Administrador(String nombreCompleto, Usuario usuario) {
        this.nombreCompleto = nombreCompleto;
        this.usuario = usuario;
    }

    /*public void aceptarSolicitud(SolicitudDeEliminacion solicitudDeEliminacion) {
        solicitudDeEliminacion.aceptarEliminacion();

    }




    public void rechazarSolicitudEliminarHecho(SolicitudDeEliminacion solicitudDeElminacion) {
        // Borrar solicitud de eliminacion
        //ESTO NO NULLEA EL OBJETO!!!!!!!!!!!
        solicitudDeElminacion = null;
    }*/
}
