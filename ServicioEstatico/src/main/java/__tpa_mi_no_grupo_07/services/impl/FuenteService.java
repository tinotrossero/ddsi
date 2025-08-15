package __tpa_mi_no_grupo_07.services.impl;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.repository.IFuenteRepository;
import __tpa_mi_no_grupo_07.models.repository.impl.FuenteRepository;
import __tpa_mi_no_grupo_07.models.repository.impl.HechoRepository;
import __tpa_mi_no_grupo_07.services.IFuenteService;
import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.FuenteDTO;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.AdapterImportadorCSV;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.ImportadorCSV;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.TipoFuente;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


@Service
public class FuenteService implements IFuenteService{

    @Autowired
    HechoRepository hechoRepository;

    @Autowired
    IFuenteRepository fuenteRepository;

    
    WebClient webClient;

    @Override
    public void importarHechosDeFuente(Fuente fuente){
        List<Hecho> hechos = fuente.getImportadorAdapter().importarFuente(fuente);
        hechoRepository.guardar(hechos);
    }

    @Override
    public Long cargarFuente(String nombre, String ruta){
        Fuente fuente = new Fuente(nombre, ruta);
        fuente.setImportadorAdapter(new AdapterImportadorCSV());
        hechoRepository.guardar(fuente.importarFuente());
        return fuenteRepository.guardar(fuente);
    }

    @Override
    public List<HechoDTO> buscarHechos() {
        var hechos = this.hechoRepository.buscarATodos();
        return hechos.stream().map(this::hechoToDTO).toList();
    }

    @Override
    public List<HechoDTO> buscarHechosDeFuente(String fuente_id) {
        var hechos = this.hechoRepository.buscarPorFuente(fuente_id);
        return hechos.stream().map(this::hechoToDTO).toList();
    }

    @Override
    public void borrarHechos(List<HechoDTO> hechos){
        hechos.forEach(hecho -> hechoRepository.borrar_por_ID(hecho.getId()));
    }
    
    @Override
    public void borrarHecho(String hecho_id){
        hechoRepository.borrar_por_ID(Long.parseLong(hecho_id));
    }


    private HechoDTO hechoToDTO(Hecho hecho) {
        var hechoDTO = new HechoDTO();
        hechoDTO.setId(hecho.getId());
        hechoDTO.setCategoria(hecho.getCategoria().getTipo());
        hechoDTO.setFecha_hecho(hecho.getFechaDelHecho().toString());
        hechoDTO.setDescripcion(hecho.getDescripcion());
        hechoDTO.setLatitud(hecho.getUbicacion().getLatitud());
        hechoDTO.setLongitud(hecho.getUbicacion().getLongitud());
        hechoDTO.setTitulo(hecho.getTitulo());
        hechoDTO.setCreated_at(hecho.getFechaDeCarga().toString());
        hechoDTO.setUpdated_at(hecho.getFechaActualizacion().toString());
        hechoDTO.setFuente_id(hecho.getFuente().getId().toString());
        return hechoDTO;
    }

    public Fuente DTOToFuente(FuenteDTO fuenteDTO) {
        Fuente fuente = new Fuente(
            fuenteDTO.getNombre(),
                fuenteDTO.getRuta());
        return fuente;
    }

    @Override
    public List<Long> buscarFuentes() {
        return this.fuenteRepository.buscarATodos().stream().map(fuente -> fuente.getId()).toList();
    }
}
