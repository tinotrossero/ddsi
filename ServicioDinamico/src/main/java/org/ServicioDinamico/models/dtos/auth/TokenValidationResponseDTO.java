package org.ServicioDinamico.models.dtos.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenValidationResponseDTO {
    private boolean valid;
    private Long userId;
    private String username;
    private String role;
    private List<String> permissions;
}