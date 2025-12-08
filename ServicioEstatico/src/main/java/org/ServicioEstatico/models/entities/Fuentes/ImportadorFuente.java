package org.ServicioEstatico.models.entities.Fuentes;

import org.ServicioEstatico.models.entities.Coleccion.Hecho;
import java.util.List;


public interface ImportadorFuente {

    public List<Hecho> importarFuente(Fuente fuente);

}