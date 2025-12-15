package org.GestoDeUsuarios.controllers;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.GestoDeUsuarios.dto.AuthResponseDTO;
import org.GestoDeUsuarios.dto.RefreshRequest;
import org.GestoDeUsuarios.dto.RegistroUsuarioDTO;
import org.GestoDeUsuarios.dto.TokenResponse;
import org.GestoDeUsuarios.dto.TokenValidationResponseDTO;
import org.GestoDeUsuarios.models.entities.Usuario;
import org.GestoDeUsuarios.services.AdminService;
import org.GestoDeUsuarios.services.LoginService;
import org.GestoDeUsuarios.services.SingUpService;
import org.GestoDeUsuarios.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final LoginService loginService;
    private final SingUpService singUpService;
    private final AdminService adminService;

    @PostMapping("/registro")
    public ResponseEntity<AuthResponseDTO> registroApi(
            @RequestBody RegistroUsuarioDTO registroDTO,
            Authentication authentication) {
        try {
            // Intentando registrar un ADMIN
            boolean isAdminRegistration = "ADMIN".equalsIgnoreCase(registroDTO.getRole());

            if (isAdminRegistration) {
                // Autenticar un admin requiere permiso CREAR_ADMIN
                if (authentication == null) {
                    log.warn("Intento de crear admin sin autenticación");
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                }

                boolean hasPermission = authentication.getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("PERMISSION_CREAR_ADMIN"));

                if (!hasPermission) {
                    log.warn("Usuario {} intentó crear admin sin permiso CREAR_ADMIN", authentication.getName());
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }

                log.info("Nuevo admin registrado por {}: {}", authentication.getName(), registroDTO.getUsername());
            }

            AuthResponseDTO response = singUpService.registrarUsuario(registroDTO);
            log.info("Nuevo usuario registrado: {} con rol {}", registroDTO.getUsername(),
                    registroDTO.getRole() != null ? registroDTO.getRole() : "CONTRIBUYENTE");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            log.warn("Error de validación en registro: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Error al registrar usuario", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> loginApi(@RequestBody Map<String, String> credentials) {
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");

            // Validación básica de credenciales
            if (username == null || username.trim().isEmpty() ||
                    password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Autenticar usuario usando el LoginService
            Usuario usuario = loginService.autenticarUsuario(username, password);

            // Generar tokens
            String accessToken = loginService.generarAccessToken(username);
            String refreshToken = loginService.generarRefreshToken(username);

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .username(usuario.getNombreDeUsuario())
                    .userId(usuario.getId())
                    .role(usuario.getRol().getNombre())
                    .permissions(usuario.getPermisos().stream().map(permiso -> permiso.toString()).toList())
                    .build();

            log.info("El usuario {} está logueado. El token generado es {}", username, accessToken);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            String username = JwtUtil.validarToken(request.getRefreshToken());

            // Validar que el token sea de tipo refresh
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(JwtUtil.getKey())
                    .build()
                    .parseClaimsJws(request.getRefreshToken())
                    .getBody();

            if (!"refresh".equals(claims.get("type"))) {
                return ResponseEntity.badRequest().build();
            }

            String newAccessToken = loginService.generarAccessToken(username);
            TokenResponse response = new TokenResponse(newAccessToken, request.getRefreshToken());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/validar")
    public ResponseEntity<TokenValidationResponseDTO> validarToken(@RequestHeader("Authorization") String authHeader) {
        TokenValidationResponseDTO validacion_token_dto = loginService.validarToken(authHeader);

        if (!validacion_token_dto.getValid()) {
            log.warn("Token inválido recibido");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(validacion_token_dto);
        }

        log.info("Token validado exitosamente para usuario: {}", validacion_token_dto.getUsername());
        return ResponseEntity.ok(validacion_token_dto);
    }

    @GetMapping("/admins/ids")
    public ResponseEntity<List<Long>> obtenerIdsDeAdmins() {
        List<Long> adminIds = adminService.obtenerIdsDeAdmins();
        log.info("Se encontraron {} administradores", adminIds.size());
        return ResponseEntity.ok(adminIds);
    }
}