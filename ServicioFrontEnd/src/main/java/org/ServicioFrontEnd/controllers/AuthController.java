package org.ServicioFrontEnd.controllers;

import org.ServicioFrontEnd.dto.AuthResponseDTO;
import org.ServicioFrontEnd.dto.LoginInputDTO;
import org.ServicioFrontEnd.dto.RegistroInputDTO;
import org.ServicioFrontEnd.services.GestionUsuariosApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;


@Controller
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    GestionUsuariosApiService gestionUsuariosApiService;

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("loginRequest", new LoginInputDTO());
        return "compartidas/InicioSesion";
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "compartidas/Registrarse"; // Return the register template (templates/compartidas/Registrarse.html)
    }



    @PostMapping("/register")
    public String handleRegistro(
            @ModelAttribute("registroRequest") RegistroInputDTO registroRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request,
            HttpServletResponse httpResponse) {
        log.info("Iniciando proceso de registro para usuario: {}", registroRequest.getUsername());

        try {
            // Validar que las contraseñas coincidan
            if (!registroRequest.getPassword().equals(registroRequest.getConfirmPassword())) {
                log.warn("Las contraseñas no coinciden para usuario: {}", registroRequest.getUsername());
                model.addAttribute("error", "Las contraseñas no coinciden");
                return "compartidas/Registrarse";
            }

            log.info("Llamando al servicio de registro para usuario: {}", registroRequest.getUsername());
            // Llamar al servicio de registro
            AuthResponseDTO response = gestionUsuariosApiService.registro(registroRequest);

            log.info("Registro exitoso para usuario: {}. AccessToken: {}", registroRequest.getUsername(),
                    response.getAccessToken().substring(0, Math.min(20, response.getAccessToken().length())) + "...");

            // Guardar tokens en cookies HttpOnly y en sesión
            if (response.getAccessToken() != null && !response.getAccessToken().isEmpty()) {
                Cookie accessCookie = new Cookie("accessToken", response.getAccessToken());
                accessCookie.setHttpOnly(true);
                accessCookie.setSecure(request.isSecure());
                accessCookie.setPath("/");
                accessCookie.setMaxAge(-1); // cookie de sesión
                httpResponse.addCookie(accessCookie);

                request.getSession(true).setAttribute("ACCESS_TOKEN", response.getAccessToken());
                request.getSession(true).setAttribute("accessToken", response.getAccessToken());
            }
            if (response.getRefreshToken() != null && !response.getRefreshToken().isEmpty()) {
                Cookie refreshCookie = new Cookie("refreshToken", response.getRefreshToken());
                refreshCookie.setHttpOnly(true);
                refreshCookie.setSecure(request.isSecure());
                refreshCookie.setPath("/");
                refreshCookie.setMaxAge(7 * 24 * 60 * 60);
                httpResponse.addCookie(refreshCookie);
                request.getSession(true).setAttribute("refreshToken", response.getRefreshToken());
            }

            // Autenticar al usuario en el contexto de Spring después del registro (auto-login)
            try {
                List<GrantedAuthority> authorities = new ArrayList<>();
                response.getPermissions().forEach(permiso -> {
                    authorities.add(new SimpleGrantedAuthority(permiso));
                });
                authorities.add(new SimpleGrantedAuthority("ROLE_" + response.getRole()));

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(registroRequest.getUsername(), null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.info("Usuario {} autenticado en SecurityContext tras registro", registroRequest.getUsername());
            } catch (Exception e) {
                log.warn("No se pudo auto-autenticar al usuario tras registro: {}", e.getMessage());
            }

            log.info("Redirigiendo a PaginaPrincipal");
            // Redirigir a la página principal
            return "compartidas/PaginaPrincipal";
        } catch (RuntimeException e) {
            log.error("Error en el registro para usuario: {}. Error: {}", registroRequest.getUsername(), e.getMessage(), e);
            model.addAttribute("error", e.getMessage());
            return "compartidas/Registrarse";
        }
    }
}
