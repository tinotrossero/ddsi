package org.ServicioProxy.controllers;

import java.util.List;

import org.ServicioProxy.models.dtos.Fuente.RutaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;
import org.ServicioProxy.services.IFuenteService;

@RestController
@CrossOrigin(origins = "http://localhost:8040")
public class ProxyController {


    private final IFuenteService fuenteService;

    public ProxyController(IFuenteService fuenteService) {
        this.fuenteService = fuenteService;
    }

    @GetMapping("/hechos/proxy")
    public List<HechoDTO> buscarHechos() {
      return fuenteService.buscarHechos();
    }

    @GetMapping("/hechos/{fuente_id}")
    public List<HechoDTO> buscarHechosDeFuente(@PathVariable String fuente_id) {
      return fuenteService.buscarHechosDeFuente(fuente_id);
    }
  
    @DeleteMapping("/hechos")
    public boolean eliminarHecho(@RequestBody Long hecho_id) {
        fuenteService.borrarHecho(hecho_id);
      return true;
    }

//    @PostMapping("/fuentes")
//    public Long cargarFuente(@RequestParam String nombre, @RequestParam String ruta) {
//      return fuenteService.cargarFuente(nombre, ruta);
//    }

    // MANU-- 29-08
    @PostMapping("/fuentes")
    public List<Long> cargarFuente(@RequestBody List<RutaDTO> rutas) {
        return fuenteService.cargarFuentes(rutas);
    }

    @DeleteMapping("/fuentes/{fuente_id}")
    public boolean eliminarFuente(@PathVariable Long fuente_id) {
        fuenteService.borrarFuente(fuente_id);
      return true;
    }
}
