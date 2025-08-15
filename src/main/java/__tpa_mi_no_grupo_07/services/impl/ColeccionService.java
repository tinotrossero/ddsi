package __tpa_mi_no_grupo_07.services.impl;

import __tpa_mi_no_grupo_07.models.dtos.input.ColeccionInputDTO;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Coleccion;
import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.entities.CriteriosPertenencia.CriterioDePertenencia;
import __tpa_mi_no_grupo_07.models.repository.IColeccionesRepository;
import __tpa_mi_no_grupo_07.models.repository.ICriterioDePertenenciaRepository;
import __tpa_mi_no_grupo_07.models.repository.IHechoRepository;
import __tpa_mi_no_grupo_07.services.IColeccionService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class ColeccionService implements IColeccionService {
    @Autowired
    private IColeccionesRepository coleccionesRepository;
    @Autowired
    private ICriterioDePertenenciaRepository criterioDePertenenciaRepository;
    @Autowired
    private IHechoRepository hechoRepository;
    @Override
    public void crearColeccion(ColeccionInputDTO coleccionInputDTO){
        List<Hecho> hechos = this.hechoRepository.buscarATodos();
        Coleccion coleccion = this.dtoToColeccion(coleccionInputDTO);
        coleccion.agregarHechos(hechos);
        coleccionesRepository.guardar(coleccion);
    }

    private Coleccion dtoToColeccion(ColeccionInputDTO coleccionInputDTO) {
        String titulo = coleccionInputDTO.getTitulo();
        String descrip = coleccionInputDTO.getDescripcion();
        List<Long> hechosId = coleccionInputDTO.getHechosId();
        Long criterioId = coleccionInputDTO.getCriterioDePertenenciaId();
        CriterioDePertenencia criterio = criterioDePertenenciaRepository.buscarID(criterioId);

        Coleccion coleccion = new Coleccion(titulo, descrip, hechosId, criterio);
        return coleccion;
    }
}
