package __tpa_mi_no_grupo_07.services.impl;

import __tpa_mi_no_grupo_07.models.dtos.input.HechoInputDTO;
import __tpa_mi_no_grupo_07.models.entities.Fuentes.Fuente;
import __tpa_mi_no_grupo_07.models.repository.ICategoriaRepository;
import __tpa_mi_no_grupo_07.models.repository.IHechoRepository;
import __tpa_mi_no_grupo_07.services.IHechoService;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class HechoService implements IHechoService {
    @Autowired
    private IHechoRepository hechosRepository;
    @Autowired
    private ICategoriaRepository categoriaRepository;

    public  void subirHecho(HechoInputDTO hechoInputDTO){
        //var categoria = new Categoria("Categoria de Prueba");

//        hecho.setTitulo(hechoInputDTO.getTitulo());
//        hecho.setDescripcion(hechoInputDTO.getDescripcion());
//        hecho.setCategoria(categoria);
       // categoria.setId(1);
        String titulo = hechoInputDTO.getTitulo();
        String descrp = hechoInputDTO.getDescripcion();
        Ubicacion ubicacion = new Ubicacion (hechoInputDTO.getLatitud(),hechoInputDTO.getLongitud());
        // TODO El imput DTO sabe/conoce el tipo Date?
        LocalDateTime fecha = hechoInputDTO.getFecha();
        Categoria categoria = categoriaRepository.buscarID(hechoInputDTO.getCategoriaId());

       Fuente fuenteDinamica = new Fuente("SOY SINGLETON!!!!!", TipoFuente.DINAMICA);//TODO GET SINGLETON
        // Nos faltaria un singleton o Service Locator??
       var hecho = new Hecho(titulo, descrp, categoria, ubicacion, TipoOrigen.CARGA_CONTRIBUYENTE, fecha, fuenteDinamica);
       hechosRepository.guardar(hecho);
    }

}


//
//
//    public void editarhecho(HechoInputDTO hechoInputDTO){
//        // TODO mas adeante. Validar permisos del usuario. Y validad si quien pide editar el hecho es quien lo creó
//        Integer limite_dias_para_editar = 7;
//        var hecho = hechosRepository.buscarID(hechoInputDTO.getId());
//
//        if(hecho.getfechaDeCarga().plusDays(limite_dias_para_editar) > LocalDateTime.now(){
//            if(hechoInputDTO.getDescripcion()!=null && hechoInputDTO.getDescripcion()!=hecho.getDescripcion()){
//                hecho.setDescripcion(hechoInputDTO.getDescripcion());
//            };
//
//            if(hechoInputDTO.getTitle()!=hecho.getTitle()){
//                hecho.setTitle(hechoInputDTO.setTitle());
//            };
//            if(hechoInputDTO.getCategoria()!=hecho.getCategoria()){
//                hecho.getCategoria(hechoInputDTO.getCategoria());
//            };
//            if(hechoInputDTO.getCategoria()!=hecho.getCategoria()){
//                hecho.getCategoria(hechoInputDTO.getCategoria());
//            };
//
//
//        }
//
//
//
//    }

