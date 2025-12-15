package org.Agregador.models.entities.Coleccion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(force = true)
@Entity
public class Fuente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TipoFuente tipoFuente;

    @Column(name="nombre")
    private String nombre;
//
//    @Column(name="ruta")
//    private String ruta;

    @Column(name="id_externo")
    private Long idExterno;

    
    public Fuente(TipoFuente tipoFuente, String nombre){
        this.tipoFuente = tipoFuente;
        this.nombre = nombre;
    }

    public Fuente(TipoFuente tipoFuente, Long idExterno){
        this.tipoFuente = tipoFuente;
        this.idExterno = idExterno;
    }
    public Fuente(TipoFuente tipoFuente){
        this.tipoFuente = tipoFuente;
    }
}
