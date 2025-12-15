package org.ServicioEstadisticas.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.ServicioEstadisticas.clients.AuthServiceClient;
import org.ServicioEstadisticas.models.dtos.auth.TokenValidationResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final AuthServiceClient authServiceClient;

    public JwtAuthenticationFilter(AuthServiceClient authServiceClient) {
        this.authServiceClient = authServiceClient;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        logger.info("JwtAuthenticationFilter - Procesando request a: {}", request.getRequestURI());

        // Obtenemos el header de autorización
        String authHeader = request.getHeader("Authorization");

        // Si no hay token, continuamos sin autenticar (Spring Security bloqueará si se requiere auth)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("No se encontró header Authorization o no empieza con 'Bearer '");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Extraemos el token
            String token = authHeader.substring(7);
            logger.info("Validando token: {}...", token.substring(0, Math.min(20, token.length())));

            // Validamos el token contra el servicio de autenticación
            TokenValidationResponseDTO validationResponse = authServiceClient.validateToken(token);
            logger.info("Respuesta de validación: valid={}, username={}, role={}, permissions={}",
                    validationResponse != null && validationResponse.isValid(),
                    validationResponse != null ? validationResponse.getUsername() : "null",
                    validationResponse != null ? validationResponse.getRole() : "null",
                    validationResponse != null ? validationResponse.getPermissions() : "null");

            if (validationResponse != null && validationResponse.isValid()) {

                // Guardamos los datos del usuario en los atributos del request
                request.setAttribute("userId", validationResponse.getUserId());
                request.setAttribute("username", validationResponse.getUsername());
                request.setAttribute("role", validationResponse.getRole());
                request.setAttribute("permissions", validationResponse.getPermissions());

                // Creamos las authorities de Spring Security a partir de los permisos
                List<SimpleGrantedAuthority> authorities = validationResponse.getPermissions().stream()
                        .map(permission -> new SimpleGrantedAuthority("PERMISSION_" + permission))
                        .collect(Collectors.toList());

                // Agregamos el rol como authority (importante: Spring Security espera el prefijo "ROLE_")
                if (validationResponse.getRole() != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + validationResponse.getRole()));
                }

                logger.info("Authorities creadas: {}", authorities);

                // Creamos el token de autenticación de Spring Security
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        validationResponse.getUsername(),
                        null,
                        authorities
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                // Configuramos la autenticación en el contexto de seguridad
                SecurityContextHolder.getContext().setAuthentication(authToken);
                logger.info("Autenticación configurada en SecurityContext para usuario: {}", validationResponse.getUsername());
            } else {
                logger.error("Validación de token falló - token inválido o expirado");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Invalid or expired token\"}");
                return;
            }
        } catch (Exception e) {
            logger.error("Autenticación falló con excepción: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Authentication failed: " + e.getMessage() + "\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}