package __tpa_mi_no_grupo_07.services.impl;

import __tpa_mi_no_grupo_07.services.IFuenteService;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;

import java.util.List;

import org.springframework.stereotype.Service;


@Service
public class FuenteService implements IFuenteService{

    @Override
    public List<Hecho> importarHechosDeFuente(Fuente fuente){
        return fuente.getImportadorAdapter().importarFuente(fuente);
    }

}
