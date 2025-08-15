
package org.Agregador.models.entities.Coleccion;

import org.Agregador.models.entities.CriteriosPertenencia.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Setter
@Getter
public class Coleccion {
    private Long id;
    private String handle;
    private List<Hecho> hechos;
    private String titulo;
    private String descripcion;
    private List<Fuente> fuentes;
    private CriterioDePertenencia criterioDePertenencia;
    private TipoConsenso tipoConsenso;

    public Coleccion(String titulo, String descripcion, CriterioDePertenencia criterio) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criterioDePertenencia = criterio;
        this.hechos= new ArrayList<>();
        this.fuentes = new ArrayList<>();
        this.tipoConsenso = null;
    }
    public Coleccion(String titulo, String descripcion, CriterioDePertenencia criterio, TipoConsenso tipoConsenso) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criterioDePertenencia = criterio;
        this.hechos= new ArrayList<>();
        this.fuentes = new ArrayList<>();
        this.tipoConsenso = tipoConsenso;
    }

    public void agregarHechos(List<Hecho> hechos){
        List<Hecho> cumplenCriterio = criterioDePertenencia.cumpleCriterio(hechos)
                .stream().filter(hecho -> !hecho.getEliminado() && admiteFuente(hecho.getFuente())).toList();
        this.hechos.addAll(cumplenCriterio.stream().toList());
    }
    public Boolean admiteFuente(Fuente fuente){
        return fuentes.contains(fuente);
    }


    public void agregarHechoTesting(List<Hecho> hecho){
        this.hechos.addAll(hecho);
    }
    public List<Hecho> filtrado(CriterioDePertenencia criterioDePertenencia){
        List<Hecho> hechosAFiltrar = hechos;
        return criterioDePertenencia.cumpleCriterio(hechosAFiltrar);
    }

    public void generarHandle(Long id) {
        this.setHandle(String.format("COL%05d", id));   // Ej: COL00001
    }
    public List<Hecho> getHechos() {
        return hechos.stream().filter(hecho -> !hecho.getEliminado()).collect(Collectors.toList());
    }

    public void agregarFuente(Fuente fuente){
        fuentes.add(fuente);
    }
    public void eliminarFuente(Fuente fuente){
        fuentes.remove(fuente);
    }

    public List<Hecho> filtarPorConsenso(){
        return hechos.stream().filter(hecho -> hecho.consensuado(this.tipoConsenso)).toList();
    }

    public List<Hecho> filtarPorConsenso(List<Hecho> hechos){
        return hechos.stream().filter(hecho -> hecho.consensuado(this.tipoConsenso)).toList();
    }

    public void agregarFuentes(List<Fuente> fuentes){
        for(Fuente fuente : fuentes){this.agregarFuente(fuente);}
    }


}
