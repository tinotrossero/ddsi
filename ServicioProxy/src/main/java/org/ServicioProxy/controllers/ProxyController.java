package org.ServicioProxy.controllers;

import java.util.List;

import org.ServicioProxy.models.dtos.Coleccion.QueryParamsHechoInputDTO;
import org.ServicioProxy.models.dtos.Fuente.RutaDTO;
import org.ServicioProxy.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.ServicioProxy.models.dtos.Coleccion.HechoDTO;
import org.ServicioProxy.services.IFuenteService;

@RestController
@CrossOrigin(origins = "http://localhost:8040")
public class ProxyController {


    private final IFuenteService fuenteService;
    private final IHechoService hechoService;

    public ProxyController(IFuenteService fuenteService, IHechoService hechoService) {
        this.fuenteService = fuenteService;
        this.hechoService = hechoService;
    }

//    @GetMapping("/hechos/proxy")
//    public List<HechoDTO> buscarHechos() {
//      return fuenteService.buscarHechos();
//    }

    @GetMapping("/hechos/proxy")
    public List<HechoDTO> obtenerHechosConParam(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String fecha_reporte_desde,
            @RequestParam(required = false) String fecha_reporte_hasta,
            @RequestParam(required = false) String fecha_acontecimiento_desde,
            @RequestParam(required = false) String fecha_acontecimiento_hasta,
            @RequestParam(required = false) String provincia,
            @RequestParam(required = false) String fuente,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "200") Integer size
    )
    {
        QueryParamsHechoInputDTO params = new QueryParamsHechoInputDTO(categoria,
                fecha_reporte_desde,
                fecha_reporte_hasta,
                fecha_acontecimiento_desde,
                fecha_acontecimiento_hasta,
                provincia,
                fuente);
        return hechoService.FiltrarPorParamsPaginados(params, page, size);
    }


    @GetMapping("/hechos/{fuente_id}/fuente")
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
