package org.ServicioFrontEnd.providers;

import jakarta.servlet.http.HttpServletRequest;
import org.ServicioFrontEnd.dto.AuthResponseDTO;
import org.ServicioFrontEnd.services.GestionUsuariosApiService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;

@Component
public class CustomAuthProvider implements AuthenticationProvider {
    private final GestionUsuariosApiService externalAuthService;
    private static final Logger log = LoggerFactory.getLogger(CustomAuthProvider.class);
    public CustomAuthProvider(GestionUsuariosApiService externalAuthService) {
        this.externalAuthService = externalAuthService;
    }
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        try {
            // Llamada a servicio externo para obtener tokens
            AuthResponseDTO authResponse = externalAuthService.login(username, password);

            if (authResponse == null) {
                throw new BadCredentialsException("Usuario o contraseña inválidos");
            }

            log.info("Usuario logeado! Configurando variables de sesión");

            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();

            request.getSession().setAttribute("accessToken", authResponse.getAccessToken());
            request.getSession().setAttribute("refreshToken", authResponse.getRefreshToken());
            request.getSession().setAttribute("userId", authResponse.getUserId());
            request.getSession().setAttribute("username", username);
            request.getSession().setAttribute("rol", authResponse.getRole());
            request.getSession().setAttribute("permisos", authResponse.getPermissions());

            log.info("Cargando roles y permisos del usuario en sesión");

            List<GrantedAuthority> authorities = new ArrayList<>();
            authResponse.getPermissions().forEach(permiso -> {
                authorities.add(new SimpleGrantedAuthority(permiso));
            });
            authorities.add(new SimpleGrantedAuthority("ROLE_" + authResponse.getRole()));

            return new UsernamePasswordAuthenticationToken(username, password, authorities);

        } catch (RuntimeException e) {
            throw new BadCredentialsException("Error en el sistema de autenticación: " + e.getMessage());
        }


    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
