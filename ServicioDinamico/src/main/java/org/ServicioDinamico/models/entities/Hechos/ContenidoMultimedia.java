package org.ServicioDinamico.models.entities.Hechos;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="contenidoMultimedia")
public class ContenidoMultimedia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    String ruta;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    TipoMultimedia tipo;



}
