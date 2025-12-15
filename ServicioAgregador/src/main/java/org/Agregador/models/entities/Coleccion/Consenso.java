package org.Agregador.models.entities.Coleccion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="consenso")
public class Consenso {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column
    private String tipoConsenso;

    @Column
    private String descripcion;

    public Consenso(String tipoConsenso, String descripcion) {
        this.tipoConsenso = tipoConsenso;
        this.descripcion = descripcion;
    }


}