
package org.Agregador.models.entities.Coleccion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.Agregador.models.entities.CriteriosPertenencia.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static java.lang.Long.parseLong;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "coleccion")
public class Coleccion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String handle;
    //si se borra una colección también se va a borrar las tablas intermedias "coleccion_hecho"
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "coleccion_hecho", // Nombre de la tabla intermedia
            joinColumns = @JoinColumn(name = "coleccion_id"), // FK hacia Coleccion
            inverseJoinColumns = @JoinColumn(name = "hecho_id") // FK hacia Hecho
    )
    private List<Hecho> hechos;
    @Column(name = "titulo")
    private String titulo;
    @Column(name = "descripcion")
    private String descripcion;
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "coleccion_fuente",
            joinColumns = @JoinColumn(name = "coleccion_id"),
            inverseJoinColumns = @JoinColumn(name = "fuente_id")
    )
    private List<Fuente> fuentes;

    // Si te pido la colección traeme también su criterio de pertenencia, por eso el EAGER.
    @ManyToOne(fetch = FetchType.EAGER)
    private CriterioPertenencia criterioDePertenencia;

    @ManyToOne(fetch = FetchType.EAGER)
    private Consenso tipoConsenso;

    public Coleccion(String titulo, String descripcion, CriterioPertenencia criterio) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.criterioDePertenencia = criterio;
        this.hechos= new ArrayList<>();
        this.fuentes = new ArrayList<>();
        this.tipoConsenso = null;
    }
    public Coleccion(String titulo, String descripcion, CriterioPertenencia criterio, Consenso tipoConsenso) {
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
    public Long nroFuente(){
        if(this.fuentes.isEmpty())
            return Long.parseLong("11110000");
        else
            return fuentes.get(0).getId();
    }
    public void vaciarHechos() {
        this.hechos.clear();
    }


    public void agregarHecho(Hecho hecho){
//        System.out.println("ESTOY POR GUARDAR UN HECHO JUJU.");
//        System.out.println("el criterio es: " + criterioDePertenencia.getId());
//
//        System.out.println("La fuente de la colección es: " + this.nroFuente());
//        System.out.println("La fuente del hecho es: " + hecho.getFuente().getId());
        if(criterioDePertenencia.cumpleCriterio(hecho) && admiteFuente(hecho.getFuente())) {
//            System.out.println("VOY A GUARDAR UN HECHO JUJU.");
            this.hechos.add(hecho);
        }

    }
    public Boolean admiteFuente(Fuente fuente){
        return fuentes.stream().map(Fuente::getId).toList().contains(fuente.getId());
    }


    public void agregarHechoTesting(List<Hecho> hecho){
        this.hechos.addAll(hecho);
    }
    public List<Hecho> filtrado(CriterioPertenencia criterioDePertenencia){
        List<Hecho> hechosAFiltrar = hechos;
        return criterioDePertenencia.cumpleCriterio(hechosAFiltrar);
    }

    public void generarHandle(Long id) {
        this.setHandle(String.format("COL%05d", id));   // Ej: COL00001
    }

    public List<Hecho> getHechosActivos() {
        return hechos.stream().filter(hecho -> !hecho.getEliminado()).collect(Collectors.toList());
    }


    public void agregarFuente(Fuente fuente){
        fuentes.add(fuente);
    }
    public void eliminarFuente(Fuente fuente){
        fuentes.remove(fuente);
    }

    public List<Hecho> filtarPorConsenso() {
        // Si no hay consenso definido, se devuelven todos los hechos no eliminados
        if (this.tipoConsenso == null) {
            return hechos.stream()
                    .filter(hecho -> !hecho.getEliminado())
                    .toList();
        }
        // Si hay consenso, se filtran los que lo cumplan
        return hechos.stream()
                .filter(hecho -> hecho.consensuado(this.tipoConsenso))
                .filter(hecho -> !hecho.getEliminado())
                .toList();
    }

    public List<Hecho> filtarPorConsenso(List<Hecho> hechos) {
        if (this.tipoConsenso == null) {
            return hechos.stream()
                    .filter(hecho -> !hecho.getEliminado())
                    .toList();
        }
        return hechos.stream()
                .filter(hecho -> hecho.consensuado(this.tipoConsenso))
                .filter(hecho -> !hecho.getEliminado())
                .toList();
    }

    public void agregarFuentes(List<Fuente> fuentes){
        for(Fuente fuente : fuentes){this.agregarFuente(fuente);}
    }


}
