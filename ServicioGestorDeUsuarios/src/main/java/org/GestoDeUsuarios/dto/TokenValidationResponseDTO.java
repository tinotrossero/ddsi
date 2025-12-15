package org.GestoDeUsuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenValidationResponseDTO {
    private Boolean valid;
    private Long userId;
    private String username;
    private Boolean isAnonymous;
    private String role;
    private List<String> permissions;
}