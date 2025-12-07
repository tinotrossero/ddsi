package __tpa_mi_no_grupo_07.services.impl;

import __tpa_mi_no_grupo_07.models.entities.Coleccion.Hecho;
import __tpa_mi_no_grupo_07.models.repository.IFuenteRepository;
import __tpa_mi_no_grupo_07.models.repository.IHechoRepository;
import __tpa_mi_no_grupo_07.services.IFuenteService;
import lombok.Value;
import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.FuenteDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.RutaDTO;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.AdapterImportadorCSV;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;


import java.util.List;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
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
        List<Hecho> hechos = fuente.getImportadorAdapter().importarFuente(fuente);

        hechos.forEach(h -> {
            h.setProcesado(false);
            h.setEliminado(false);
            h.setFuente(fuente);
        });
        hechoRepository.saveAll(hechos);
    }

    @Override
    public String persistirArchivoFuente(MultipartFile file){
         String baseCsvDir = System.getProperty("user.dir") + "/ServicioEstatico/src/main/resources/csv/";
            try {
                String path = baseCsvDir + file.getOriginalFilename();
                file.transferTo(new java.io.File(path));
                return baseCsvDir + file.getOriginalFilename();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        
    }

    @Override
    public Long cargarFuente(String nombreFuente, String rutaArchivo) {
        //TODO AGREGAR IF DE SI NO ESTA CARGADA
        Fuente fuente = new Fuente(nombreFuente, rutaArchivo);
        fuente.setImportadorAdapter(new AdapterImportadorCSV());

        Fuente fuenteGuardada = fuenteRepository.save(fuente);

        List<Hecho> hechos = fuenteGuardada.importarFuente();
        hechos.forEach(h -> {
            h.setProcesado(false);
            h.setEliminado(false);     // opcional
            h.setFuente(fuenteGuardada);
        });

        hechoRepository.saveAll(hechos);
        return fuenteGuardada.getId();
    }

    @Override
    public List<Long> cargarFuentes(List<RutaDTO> rutas) {
        String baseCsvDir = System.getProperty("user.dir") + "/ServicioEstatico/src/main/resources/csv/";
        return rutas.stream()
            .map(ruta -> this.cargarFuente(ruta.getNombre(),baseCsvDir + ruta.getNombre()))
            .toList();
    }

    @Override
    public List<HechoDTO> buscarHechos() {
        List<Hecho> hechos = hechoRepository.findByProcesadoFalse();
        if (hechos.isEmpty()) {
            return List.of();
        }
        hechos.forEach(h -> h.setProcesado(true));
        hechoRepository.saveAll(hechos);
        System.out.println("hecho id en SERVICE " + hechos.get(0).getId());
        return hechos.stream().map(this::hechoToDTO).toList();
    }

    @Override
    public List<HechoDTO> buscarHechosDeFuente(String fuente_id) {
        var hechos = hechoRepository.findByFuenteId(Long.parseLong(fuente_id));
        return hechos.stream().map(this::hechoToDTO).toList();
    }

    @Override
    public void borrarHechos(List<HechoDTO> hechos){
        hechos.forEach(hecho -> hechoRepository.findById(hecho.getId()));
    }


    @Override
    public void borrarHecho(Long hecho_id){
        hechoRepository.deleteById(hecho_id);
    }

    @Override
    public void borrarFuente(Long fuente_id){
        
        var fuente = fuenteRepository.findById(fuente_id);
        var hechos = hechoRepository.findByFuenteId(fuente_id);

        // hechos.forEach(hecho -> hechoRepository.borrar_por_ID(hecho.getId()));

        hechoRepository.deleteAll(hechos);
        
        fuenteRepository.deleteById(fuente_id);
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
        hechoDTO.setFuente_id(hecho.getFuente().getId());
        hechoDTO.setId(hecho.getId());
        hechoDTO.setDescripcion(hecho.getDescripcion());
        return hechoDTO;
    }

    public Fuente DTOToFuente(FuenteDTO fuenteDTO) {
        return new Fuente(
            fuenteDTO.getNombre(),
                fuenteDTO.getRuta());
    }

    @Override
    public List<Long> buscarFuentes() {
        return fuenteRepository.findAll().stream().map(Fuente::getId).toList();
    }
}
