package org.ServicioProxy.services.impl;

import org.ServicioProxy.models.dtos.Fuente.RutaDTO;
import org.ServicioProxy.models.entities.Coleccion.Hecho;
import org.ServicioProxy.models.repository.IFuenteRepository;
import org.ServicioProxy.models.repository.IHechoRepository;
import org.ServicioProxy.services.IFuenteService;
import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;
import org.ServicioProxy.models.dtos.Fuente.FuenteDTO;
import org.ServicioProxy.models.entities.Fuentes.AdapterImportadorProxyCatedra;
import org.ServicioProxy.models.entities.Fuentes.Fuente;
import org.ServicioProxy.models.entities.Fuentes.ImportadorProxyCatedra;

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
        System.out.println("ESTOY POR CARGAR LA FUENTE:" + ruta);
        Fuente fuente = new Fuente(nombre, ruta);
        fuenteRepository.guardar(fuente);
        System.out.println("CARGUE LA FUENTE:" + ruta);
        fuente.setImportadorAdapter(new AdapterImportadorProxyCatedra(new ImportadorProxyCatedra(fuente.getRuta())));
        var hechos = fuente.getImportadorAdapter().importarFuente(fuente, this.webClient);
        hechos.forEach(hecho -> hecho.setFuente(fuente));
        hechoRepository.guardar(hechos);
        System.out.println("CANTIDAD DE HECHOS:" + (long) hechoRepository.buscarATodos().size());
        return fuente.getId();
    }

    @Override
    public List<Hecho> buscarHechos() {
        return this.hechoRepository.buscarATodos();
    }

    @Override
    public List<HechoDTO> buscarHechosDeFuente(String fuente_id) {
        var hechos = this.hechoRepository.buscarPorFuente(Long.valueOf(fuente_id));
        return hechos.stream().map(this::hechoToDTO).toList();
    }

    @Override
    public void borrarHechos(List<HechoDTO> hechos){
        hechos.forEach(hecho -> hechoRepository.borrar_por_ID(hecho.getId()));
    }

    @Override
    public void borrarHecho(Long hecho_id){
        hechoRepository.borrar_por_ID(hecho_id);
    }


    
    @Override
    public List<Long> cargarFuentes(List<RutaDTO> rutas) {
        System.out.println("ESTOY EN CARGAR FUENTES:" +
                rutas.stream()
                        .findFirst()
                        .map(RutaDTO::getNombre)   // acá pedís el atributo
                        .orElse(null));
        return rutas.stream().map(ruta -> this.cargarFuente(ruta.getNombre(), ruta.getNombre())).toList();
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

    @Override
    public void borrarFuente(Long fuente_id) {
        var fuente = this.fuenteRepository.buscar_por_ID(fuente_id);
        var hechos = this.hechoRepository.buscarPorFuente(fuente_id);
        hechos.forEach(hecho -> hechoRepository.borrar_por_ID(hecho.getId()));

        fuenteRepository.borrar(fuente);
    }

    

}
