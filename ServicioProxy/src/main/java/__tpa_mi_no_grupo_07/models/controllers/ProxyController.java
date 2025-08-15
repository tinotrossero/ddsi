package __tpa_mi_no_grupo_07.models.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.Fuente.FuenteDTO;
import __tpa_mi_no_grupo_07.services.IFuenteService;

@RestController
@CrossOrigin(origins = "http://localhost:8082")
public class ProxyController {
    @Autowired
    private IFuenteService fuenteService;

    @GetMapping("/hechos")
    public List<HechoDTO> buscarHechos() {
      return fuenteService.buscarHechos();
    }
    @GetMapping("/hechos/{fuente_id}")
    public List<HechoDTO> buscarHechosDeFuente(@PathVariable String fuente_id) {
      return fuenteService.buscarHechosDeFuente(fuente_id);
    }
  
    @DeleteMapping("/hechos/{hecho_id}")
    public boolean eliminarHecho(@PathVariable String hecho_id) {
        fuenteService.borrarHecho(hecho_id);
      return true;
    }

    @PostMapping("/fuentes")
    public Long cargarFuente(@RequestParam String nombre, @RequestParam String ruta) {
      return fuenteService.cargarFuente(nombre, ruta);
    }
}
