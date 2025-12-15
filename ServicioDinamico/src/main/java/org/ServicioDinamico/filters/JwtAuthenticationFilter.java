package org.ServicioDinamico.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.ServicioDinamico.clients.AuthServiceClient;
import org.ServicioDinamico.models.dtos.auth.TokenValidationResponseDTO;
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

    private final AuthServiceClient authServiceClient;

    public JwtAuthenticationFilter(AuthServiceClient authServiceClient) {
        this.authServiceClient = authServiceClient;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authHeader.substring(7);

            TokenValidationResponseDTO validationResponse = authServiceClient.validateToken(token);

            if (validationResponse != null && validationResponse.isValid()) {
                // Store user info in request attributes for controllers to access
                request.setAttribute("userId", validationResponse.getUserId());
                request.setAttribute("username", validationResponse.getUsername());
                request.setAttribute("role", validationResponse.getRole());
                request.setAttribute("permissions", validationResponse.getPermissions());

                // Create Spring Security authorities from permissions
                List<SimpleGrantedAuthority> authorities = validationResponse.getPermissions().stream()
                        .map(permission -> new SimpleGrantedAuthority("PERMISSION_" + permission))
                        .collect(Collectors.toList());

                // Add role as authority
                if (validationResponse.getRole() != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + validationResponse.getRole()));
                }

                // Create authentication token
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        validationResponse.getUsername(),
                        null,
                        authorities
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Token inválido o expirado\"}");
                return;
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Error de autenticación\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}