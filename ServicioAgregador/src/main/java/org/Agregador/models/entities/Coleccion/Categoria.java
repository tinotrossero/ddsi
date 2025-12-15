package org.Agregador.models.entities.Coleccion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="categoria")
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="tipo", unique = true)
    private String tipo;

    public Categoria(String tipo){this.tipo = tipo;}


    //public Categoria(Long id,String tipo){
    //    this.tipo = tipo;
    //    this.id = id;
    //}
}
