package org.Agregador.models.entities.CriteriosPertenencia;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.Agregador.models.entities.Coleccion.Hecho;

import java.util.List;

@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table(name = "criterio_de_pertenencia")
@DiscriminatorColumn(name = "tipo")
public abstract class CriterioPertenencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    protected String descripcion;


    abstract public List<Hecho> cumpleCriterio(List<Hecho> hechos);

    abstract public Boolean cumpleCriterio(Hecho hecho);

    abstract public void aniadirDescripcion();
}
