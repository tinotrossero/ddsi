package org.ServicioEstatico.models.entities.Fuentes;


import java.util.List;

import org.ServicioEstatico.converters.ImportadorFuenteConverter;
import org.ServicioEstatico.models.entities.Coleccion.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "fuente")
public class Fuente {
    
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = true)
    private String nombre;
    
    @Enumerated(EnumType.STRING)
    private TipoFuente tipo;
    
    @Column(name = "ruta", nullable = false)
    private String ruta;
    
    @Convert(converter = ImportadorFuenteConverter.class)
    private ImportadorFuente importadorAdapter;



    public Fuente(String nombre, TipoFuente proxy, String ruta) {
        this.nombre = nombre;
        this.tipo = proxy;
        this.ruta = ruta;
   //     this.hechos = new ArrayList<>();
    }

    public Fuente(String nombre, String ruta) {
        this.nombre = nombre;
        this.tipo = TipoFuente.ESTATICA;
        this.ruta = ruta;
     //   this.hechos = new ArrayList<>();
    }

    public Fuente(String nombre, TipoFuente tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
     //   this.hechos = new ArrayList<>();
    }

    public List<Hecho> importarFuente(){
        return this.importadorAdapter.importarFuente(this);
    }

}

