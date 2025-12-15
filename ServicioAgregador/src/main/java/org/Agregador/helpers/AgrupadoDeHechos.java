package org.Agregador.helpers;
//import ai.djl.translate.TranslateException;
import org.Agregador.helpers.IgualdadDeHechos.ComparadorSemanticoDeHechos;

import org.Agregador.models.entities.Coleccion.Fuente;
import org.Agregador.models.entities.Coleccion.GrupoHechos;
import org.Agregador.models.entities.Coleccion.Hecho;
import org.Agregador.models.entities.Coleccion.Ubicacion;

import java.time.LocalDate;
import java.util.*;

public class AgrupadoDeHechos {

    private final HaversineUtil haversineUtil = new HaversineUtil();
    private static final double RADIO_KM = 20.0;
    private ComparadorSemanticoDeHechos comparador = new ComparadorSemanticoDeHechos();

    public List<GrupoHechos> agrupar(List<Hecho> hechos) {
        List<GrupoHechos> grupos = new ArrayList<>();

        for (Hecho hecho : hechos) {
            boolean agregado = false;

            for (GrupoHechos grupo : grupos) {
                if (esMismoDia(grupo.getFechaDia(), hecho.getFechaDelHecho().toLocalDate()) &&
                        grupo.getCategoria().equals(hecho.getCategoria()) &&
                        estaCerca(hecho.getUbicacion(), grupo.getUbicacionMedia()) &&
                        hayCoincidenciaSemantica(grupo.getHechos(), hecho))
                {
                    grupo.getHechos().add(hecho);
                    grupo.setUbicacionMedia(recalcularUbicacionMedia(grupo.getHechos()));
                    grupo.setCantFuentesDistintas(contarFuentesUnicas(grupo.getHechos()));
                    agregado = true;
                    break;
                }
            }

            if (!agregado) {
                GrupoHechos nuevoGrupo = new GrupoHechos();
                nuevoGrupo.getHechos().add(hecho);
                nuevoGrupo.setFechaDia(hecho.getFechaDelHecho().toLocalDate()); // <--- aquí el cambio
                nuevoGrupo.setCategoria(hecho.getCategoria());
                nuevoGrupo.setUbicacionMedia(hecho.getUbicacion());
                nuevoGrupo.setCantFuentesDistintas(contarFuentesUnicas(nuevoGrupo.getHechos())); // <--- más robusto
                grupos.add(nuevoGrupo);
            }
        }

        return grupos;
    }

    private boolean esMismoDia(LocalDate d1, LocalDate d2) {
        return d1.equals(d2);
    }

    private boolean estaCerca(Ubicacion u1, Ubicacion u2) {
        return haversineUtil.estaDentroDelRadio(
                u1.getLatitud(), u1.getLongitud(),
                u2.getLatitud(), u2.getLongitud(),
                RADIO_KM
        );
    }

    private boolean hayCoincidenciaSemantica(List<Hecho> hechos, Hecho nuevo) {
        for (Hecho h : hechos) {
            if (comparador.sonHechosRelacionados(h.getTitulo(), nuevo.getTitulo())) {
                return true;
            }
        }
        return false;
    }

    private Ubicacion recalcularUbicacionMedia(List<Hecho> hechos) {
        // Distancias relativamente cercanas (ver RADIO_KM)
        double sumaLat = 0;
        double sumaLon = 0;
        for (Hecho h : hechos) {
            sumaLat += h.getUbicacion().getLatitud();
            sumaLon += h.getUbicacion().getLongitud();
        }
        int n = hechos.size();
        return new Ubicacion(sumaLat / n, sumaLon / n);
    }

    private int contarFuentesUnicas(List<Hecho> hechos) {
        Set<Fuente> fuentes = new HashSet<>();
        for (Hecho hecho: hechos) {
            fuentes.add(hecho.getFuente());
        }
        return fuentes.size();
    }
}
