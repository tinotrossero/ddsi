package org.Agregador.models.entities.Usuario;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombreUsuario;

    @Column(nullable = false, unique = true)
    private String rutaProfilePic;


//    @Column(nullable = false)  ESTO YA ES RESPONSABILIDAD DE OTRO MODULO
//    private String contrasenia;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false)
    private Date fechaDeIngreso;
}
