package org.ServicioEstadisticas.models.dtos.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenValidationResponseDTO {
    private boolean valid;
    private Long userId;
    private String username;
    private boolean isAnonymous;
    private String role;
    private List<String> permissions;
}