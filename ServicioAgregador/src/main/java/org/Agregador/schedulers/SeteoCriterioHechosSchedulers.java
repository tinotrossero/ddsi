package org.Agregador.schedulers;


import org.Agregador.helpers.AgrupadoDeHechos;
import org.Agregador.models.entities.Coleccion.Consenso;
import org.Agregador.models.entities.Coleccion.Fuente;
import org.Agregador.models.entities.Coleccion.GrupoHechos;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.repository.IConsensoRepository;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.models.repository.IHechoRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Component
public class SeteoCriterioHechosSchedulers {


    private final IHechoRepository hechoRepository;

    private final IFuenteRepository fuenteRepository;

    private final IConsensoRepository consensoRepository;

    public SeteoCriterioHechosSchedulers(IHechoRepository hechoRepository, IFuenteRepository fuenteRepository, IConsensoRepository consensoRepository) {
        this.hechoRepository = hechoRepository;
        this.fuenteRepository = fuenteRepository;
        this.consensoRepository = consensoRepository;
    }

    //    @Autowired
//    private IAgregadorService agregadorService;


//    @Scheduled(cron = "0 10 3 * * *") // todos los dias a las 3:10 AM
    @Scheduled(initialDelay = 1000*60, fixedRate = 1000*60*5) //1000 ms = 1 s CADA 5 MIN
    public void refrescarComparacionHechos(){
        List<Hecho> hechos = hechoRepository.findAll();
        List<Fuente> fuentes = fuenteRepository.findAll();
        Consenso multiplesMenciones = consensoRepository.findByTipoConsenso("MULTIPLES_MENCIONES");
        Consenso mayoriaAbsoluta = consensoRepository.findByTipoConsenso("MAYORIA_ABSOLUTA");
        Consenso mayoriaSimple = consensoRepository.findByTipoConsenso("MAYORIA_SIMPLE");

        int cantFuentes = fuentes.size();


        // VACIO TODOS LOS CONSENSOS DE LOS HECHOS, PARA QUE APLIQUE SOLO A LOS ACTUALES
        hechos.forEach(hecho -> {hecho.getTipoConsensos().clear();});


        //Proceso que hecho a hecho, aplica algoritmo para ver en que consenso aplica, se añade/elimina si aplica o no aplica

        //AGRUPO POR HECHOS IGUALES

        List<GrupoHechos>  hechosIgualesAgrupados = new AgrupadoDeHechos().agrupar(hechos);


        //Caso Múltiples menciones:
        for (GrupoHechos grupo : hechosIgualesAgrupados) {
            int cantFuentesDistintas = grupo.getCantFuentesDistintas();
            if (cantFuentesDistintas > 2) {// No aplica multiples menciones
                continue;
            }
            List<Hecho> hechosDelGrupo = grupo.getHechos();
            //Copio titulos del grupo
            Set<String> titulosGrupo = hechosDelGrupo.stream()
                    .map(Hecho::getTitulo)
                    .collect(Collectors.toSet());
            //Busco si hay algun hehco fuera del grupo con el mismo título
            boolean existeOtroConMismoTitulo = hechos.stream()
                    .filter(h -> !hechosDelGrupo.contains(h)) //excluyo el grupo actual
                    .anyMatch(h -> titulosGrupo.contains(h.getTitulo()));
            //Si NO existe ningún otro hecho con mismo titulo fuera del grupo
            if (!existeOtroConMismoTitulo) {
                for (Hecho hecho : hechosDelGrupo) {
                    hecho.getTipoConsensos().add(multiplesMenciones);
                }
            }
        }



        //Caso Mayoria simple:
        for (GrupoHechos grupo : hechosIgualesAgrupados) {
            int cantFuentesDistintas = grupo.getCantFuentesDistintas();
            if (cantFuentesDistintas < (cantFuentes / 2.0)) { // No aplica mayoría simple
                continue;
            }
            // Aplica mayoría simple → se procesa el grupo
            for (Hecho hecho : grupo.getHechos()) {
                hecho.getTipoConsensos().add(mayoriaSimple);
            }
        }


        //Caso Absoluta:
        for (GrupoHechos grupo : hechosIgualesAgrupados) {
            int cantFuentesDistintas = grupo.getCantFuentesDistintas();
            if (cantFuentesDistintas < cantFuentes) { // No aplica mayoría absoluta
                continue;
            }
            // Aplica mayoría simple → se procesa el grupo
            for (Hecho hecho : grupo.getHechos()) {
                hecho.getTipoConsensos().add(mayoriaAbsoluta);
            }
        }


        //Desagrego de grupos a lista de hechos de nuevo
        hechos = hechosIgualesAgrupados.stream()
                .flatMap(grupo -> grupo.getHechos().stream())
                .toList();
        //Actualizamos todos los hechos
        hechoRepository.saveAll(hechos);
    }

}

/*
- Múltiples menciones: dos hechos iguales de fuentes distintas, y que no tengan el mismo título que otro hecho de diferentes atributos
- Mayoria simple: al menos la mitad de fuentes tienen el mismo hecho
- Absoluta: todos las fuentes tienen el mismo hecho


Mismo hecho: dos fuentes distintas tienen un hecho comparable bajo algún criterio q consideremos
Mismo hecho que propongo:
- Opcion A: el algoritmo q hicimos más rango de fecha, categoría y/o ubicación
- Opcion B: misma categoría, misma fecha, ubicación cercana

se podrian usar estos filtros parecidos a los de coleccionService
if(paramsHechoInputDTO.getCategoria() != null){
            //NORMALIZO LA CATEGORIA DE FILTRO
            String categoriaFiltro = this.normalizador.normalizar(paramsHechoInputDTO.getCategoria());
            //FILTRO
            hechos = hechos.stream().filter(hecho ->  hecho.getCategoria().getTipo().equals(categoriaFiltro)).toList();
        }
        if (paramsHechoInputDTO.getFecha_reporte_desde() != null) {
            //CONVERTIR STRING A FECHA
            LocalDateTime fechaReporteDesde = LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_desde());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDeCarga().isAfter(fechaReporteDesde)).toList();
        }
        if (paramsHechoInputDTO.getFecha_reporte_hasta() != null){
            LocalDateTime fechaReporteHasta = LocalDateTime.parse(paramsHechoInputDTO.getFecha_reporte_hasta());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDeCarga().isBefore(fechaReporteHasta)).toList();
        }
        if (paramsHechoInputDTO.getFecha_acontecimiento_desde()!= null){
            LocalDateTime fechaAcontecimientoDesde = LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_desde());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDelHecho().isAfter(fechaAcontecimientoDesde)).toList();
        }
        if (paramsHechoInputDTO.getFecha_acontecimiento_hasta()!= null){
            LocalDateTime fechaAcontecimientoHasta = LocalDateTime.parse(paramsHechoInputDTO.getFecha_acontecimiento_hasta());
            hechos = hechos.stream().filter(hecho -> hecho.getFechaDelHecho().isBefore(fechaAcontecimientoHasta)).toList();
        }
        if (paramsHechoInputDTO.getLon() != null && paramsHechoInputDTO.getLat() != null) {
            double lat = Double.parseDouble(paramsHechoInputDTO.getLat());
            double lon = Double.parseDouble(paramsHechoInputDTO.getLon());
            hechos = hechos.stream().filter(hecho -> this.haversine.estaDentroDelRadio
                    (lat, lon, hecho.getUbicacion().getLatitud(), hecho.getUbicacion().getLongitud())).toList();
        }



 */