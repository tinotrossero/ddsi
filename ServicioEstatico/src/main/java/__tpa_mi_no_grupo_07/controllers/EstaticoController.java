package __tpa_mi_no_grupo_07.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.RutaDTO;
import __tpa_mi_no_grupo_07.services.IFuenteService;

@RestController
@CrossOrigin(origins = "http://localhost:8020")
public class EstaticoController{

  @Autowired
  private final IFuenteService fuenteService;

    public EstaticoController(IFuenteService fuenteService){
        this.fuenteService = fuenteService;
    }

    @GetMapping("/hechos/estatica")
    public List<HechoDTO> buscarHechos() {
//        System.out.println(">>> Spring está en el CONTROLLER.");
//        System.out.println("id en controller: "+ fuenteService.buscarHechos().get(0).getId());
      //  System.out.println(">>> Recibiendo request a /hechos");

        return fuenteService.buscarHechos();
    }

    @GetMapping("/hechos/{fuente_id}")
    public List<HechoDTO> buscarHechosDeFuente(@PathVariable String fuente_id) {
      return fuenteService.buscarHechosDeFuente(fuente_id);
    }



    //CON ESTE ENDOPOINT, AGREGADOR ARRANCA A CREAR E IMPORTAR FUENTES
    @PostMapping("/fuentes")
    public List<Long> cargarFuentes(@RequestBody List<RutaDTO> rutas) {
    return fuenteService.cargarFuentes(rutas);
    }


    //ESTE ES PARA CARGAR CSV DESDE FRONT
    @PostMapping("/fuente")
    public Long cargarFuente(@RequestParam("file") MultipartFile file, @RequestParam("nombreFuente") String nombreFuente) {
      String rutaArchivo = fuenteService.persistirArchivoFuente(file);
       return fuenteService.cargarFuente(nombreFuente,rutaArchivo);
    }

    @GetMapping("/fuentes")
    public List<Long> buscarFuentes() {
      return fuenteService.buscarFuentes();
    }

    @DeleteMapping("/hechos")
    public boolean eliminarHecho(@RequestBody Long hecho_id) {
        fuenteService.borrarHecho(hecho_id);
      return true;
    }


    @DeleteMapping("/fuentes/{fuente_id}")
    public boolean eliminarFuente(@PathVariable Long fuente_id) {
        fuenteService.borrarFuente(fuente_id);
      return true;
    }


}
