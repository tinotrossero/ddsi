package __tpa_mi_no_grupo_07.services.impl;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.repository.IFuenteRepository;
import __tpa_mi_no_grupo_07.models.repository.IHechoRepository;
import __tpa_mi_no_grupo_07.services.IFuenteService;
import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.FuenteDTO;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.AdapterImportadorProxyCatedra;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.ImportadorProxyCatedra;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


@Service
public class FuenteService implements IFuenteService{

    @Autowired
    IHechoRepository hechoRepository;

    @Autowired
    IFuenteRepository fuenteRepository;

    
    WebClient webClient;

    @Override
    public void importarHechosDeFuente(Fuente fuente){
        hechoRepository.guardar(fuente.getImportadorAdapter().importarFuente(fuente, this.webClient));
    }

    @Override
    public Long cargarFuente(String nombre, String ruta){

        Fuente fuente = new Fuente(nombre, ruta);
        fuente.setImportadorAdapter(new AdapterImportadorProxyCatedra(new ImportadorProxyCatedra(fuente.getRuta())));
        var hechos = fuente.getImportadorAdapter().importarFuente(fuente, this.webClient);
        hechoRepository.guardar(hechos);
        fuenteRepository.guardar(fuente);
        return fuente.getId();
    }

    @Override
    public List<HechoDTO> buscarHechos() {
        List<Hecho> hechos = this.hechoRepository.buscarATodos();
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
        return hechoDTO;
    }

    private Fuente DTOToFuente(FuenteDTO fuenteDTO) {
        return new Fuente(
            fuenteDTO.getNombre(),
               fuenteDTO.getRuta());
    }

    

}
