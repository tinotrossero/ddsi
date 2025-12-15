package org.ServicioEstatico.services;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import org.ServicioEstatico.models.dtos.Coleccion.HechoDTO;
import org.ServicioEstatico.models.dtos.Fuente.FuenteDTO;
import org.ServicioEstatico.models.dtos.Fuente.RutaDTO;
import org.ServicioEstatico.models.entities.Fuentes.Fuente;

public interface IFuenteService {

    void importarHechosDeFuente(Fuente fuente);

    public Long cargarFuente(String nombreFuente, String rutaArchivo);
    
    public List<Long> cargarFuentes(List<RutaDTO> rutas);

    public List<HechoDTO> buscarHechos();

    public List<HechoDTO> buscarHechosDeFuente(String fuente_id);

    public void borrarHechos(List<HechoDTO> hechos);


    public void borrarHecho(Long hecho_id);

    public void borrarFuente(Long fuente_id);

    public Fuente DTOToFuente(FuenteDTO fuente);

    public List<Long> buscarFuentes();

    public String persistirArchivoFuente(MultipartFile file);



    
}
