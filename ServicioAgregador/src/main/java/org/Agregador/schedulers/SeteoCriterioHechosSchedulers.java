package org.Agregador.schedulers;

import org.Agregador.helpers.AgrupadoDeHechos;
import org.Agregador.models.entities.Coleccion.*;
import org.Agregador.models.repository.IConsensoRepository;
import org.Agregador.models.repository.IFuenteRepository;
import org.Agregador.models.repository.IHechoRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Component
public class SeteoCriterioHechosSchedulers {

    private final IHechoRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;
    private final IConsensoRepository consensoRepository;

    private static final Logger logger = Logger.getLogger(SeteoCriterioHechosSchedulers.class.getName());

    public SeteoCriterioHechosSchedulers(IHechoRepository hechoRepository,
                                         IFuenteRepository fuenteRepository,
                                         IConsensoRepository consensoRepository) {
        this.hechoRepository = hechoRepository;
        this.fuenteRepository = fuenteRepository;
        this.consensoRepository = consensoRepository;
    }

    // @Scheduled(cron = "0 10 3 * * *") // todos los dias a las 3:10 AM
    @Scheduled(initialDelay = 1000 * 60, fixedRate = 1000 * 60 * 5) // 1000 ms = 1 s → cada 5 min
    public void refrescarComparacionHechos() {

        List<Hecho> hechos = hechoRepository.findAll();
        List<Fuente> fuentes = fuenteRepository.findAll();
        //ELIMINO LA PROXY
        fuentes = fuentes.stream().filter(fuente -> !fuente.getTipoFuente().equals(TipoFuente.PROXY)).toList();

        Consenso multiplesMenciones = consensoRepository.findByTipoConsenso("MULTIPLES_MENCIONES");
        Consenso mayoriaAbsoluta = consensoRepository.findByTipoConsenso("MAYORIA_ABSOLUTA");
        Consenso mayoriaSimple = consensoRepository.findByTipoConsenso("MAYORIA_SIMPLE");

        int cantFuentes = fuentes.size();
        logger.info(">>> Arrancó seteo criterio de colecciones");

        // Vacío todos los consensos de los hechos, para recalcular desde cero
        hechos.forEach(hecho -> hecho.getTipoConsensos().clear());

        // Agrupo hechos iguales según tu helper
        List<GrupoHechos> hechosIgualesAgrupados = new AgrupadoDeHechos().agrupar(hechos);

        // Umbrales según definiciones
        int minimoMultiples = 3; // MULTIPLES_MENCIONES: al menos 3 fuentes distintas
        int minimoMayoriaSimple = (int) Math.ceil(cantFuentes / 2.0); // MAYORIA_SIMPLE: al menos la mitad
        int minimoMayoriaAbsoluta = (int) Math.ceil(cantFuentes * 2.0 / 3.0); // MAYORIA_ABSOLUTA: al menos 2/3

        for (GrupoHechos grupo : hechosIgualesAgrupados) {
            int cantFuentesDistintas = grupo.getCantFuentesDistintas();
            List<Hecho> hechosDelGrupo = grupo.getHechos();

            // ------------------ MULTIPLES_MENCIONES ------------------
            boolean aplicaMultiples = false;
            if (cantFuentesDistintas >= minimoMultiples) {
                // Copio títulos del grupo
                Set<String> titulosGrupo = hechosDelGrupo.stream()
                        .map(Hecho::getTitulo)
                        .collect(Collectors.toSet());

                // Busco si hay algún hecho fuera del grupo con el mismo título
                boolean existeOtroConMismoTitulo = hechos.stream()
                        .filter(h -> !hechosDelGrupo.contains(h)) // excluyo el grupo actual
                        .anyMatch(h -> titulosGrupo.contains(h.getTitulo()));

                // Solo aplica si NO hay otros hechos externos con el mismo título
                aplicaMultiples = !existeOtroConMismoTitulo;
            }

            // ------------------ MAYORIA_SIMPLE ------------------
            boolean aplicaMayoriaSimple = cantFuentesDistintas >= minimoMayoriaSimple;

            // ------------------ MAYORIA_ABSOLUTA ------------------
            boolean aplicaMayoriaAbsoluta = cantFuentesDistintas >= minimoMayoriaAbsoluta;

            // Seteo TODOS los consensos que apliquen
            for (Hecho hecho : hechosDelGrupo) {
                if (aplicaMultiples && multiplesMenciones != null) {
                    hecho.getTipoConsensos().add(multiplesMenciones);
                }
                if (aplicaMayoriaSimple && mayoriaSimple != null) {
                    hecho.getTipoConsensos().add(mayoriaSimple);
                }
                if (aplicaMayoriaAbsoluta && mayoriaAbsoluta != null) {
                    hecho.getTipoConsensos().add(mayoriaAbsoluta);
                }
            }
        }

        // Desagrego de grupos a lista de hechos de nuevo
        hechos = hechosIgualesAgrupados.stream()
                .flatMap(grupo -> grupo.getHechos().stream())
                .toList();

        // Actualizo todos los hechos
        hechoRepository.saveAll(hechos);
        logger.info(">>> Termino seteo criterio de colecciones");
    }
}

/*
Definiciones usadas:

- MULTIPLES_MENCIONES:
  "El hecho se considera válido cuando es mencionado por al menos 3 fuentes diferentes."
  Implementación:
  - cantFuentesDistintas >= 3
  - y que no exista otro hecho fuera del grupo con el mismo título.

- MAYORIA_SIMPLE:
  "Al menos la mitad de las fuentes contienen el mismo hecho."
  Implementación:
  - cantFuentesDistintas >= ceil(cantFuentes / 2)

- MAYORIA_ABSOLUTA:
  "El hecho se considera válido cuando al menos dos tercios de las fuentes coinciden."
  Implementación:
  - cantFuentesDistintas >= ceil(2 * cantFuentes / 3)

Un mismo Hecho puede tener múltiples consensos (Set<Consenso> lo permite sin duplicados).
*/
