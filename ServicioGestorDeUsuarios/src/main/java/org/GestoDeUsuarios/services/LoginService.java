package org.GestoDeUsuarios.services;


import org.GestoDeUsuarios.dto.TokenValidationResponseDTO;
import org.GestoDeUsuarios.exceptions.NotFoundException;
import org.GestoDeUsuarios.models.entities.Usuario;
import org.GestoDeUsuarios.models.repository.IUsuarioRepository;
import org.GestoDeUsuarios.utils.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginService {

    private final IUsuarioRepository usuariosRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public LoginService(IUsuarioRepository usuariosRepository) {
        this.usuariosRepository = usuariosRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Usuario autenticarUsuario(String username, String password) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByNombreDeUsuario(username);

        if (usuarioOpt.isEmpty()) {
            throw new NotFoundException("Usuario", username);
        }

        Usuario usuario = usuarioOpt.get();

        // Verificar la contraseña usando BCrypt
        if (!passwordEncoder.matches(password, usuario.getContrasenia())) {
            throw new NotFoundException("Usuario", username);
        }

        return usuario;
    }

    public String generarAccessToken(String username) {

        Usuario usuario = obtenerUsuarioPorUsername(username);

        return JwtUtil.generarAccessToken(
            usuario.getNombreDeUsuario(),
            usuario.getRol().getNombre(),
            usuario.getPermisos().stream().map(p -> p.toString()).toList()
        );
    }

    public String generarRefreshToken(String username) {
        return JwtUtil.generarRefreshToken(username);
    }

    public Usuario obtenerUsuarioPorUsername(String username) {
        Optional<Usuario> usuario = usuariosRepository.findByNombreDeUsuario(username);

        if (usuario.isEmpty()) {
            throw new NotFoundException("Usuario", username);
        }

        return usuario.get();
    }

    public TokenValidationResponseDTO validarToken(String authHeader) {
        // Validar formato del header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return TokenValidationResponseDTO.builder()
                    .valid(false)
                    .build();
        }

        String token = authHeader.substring(7);

        try {
            // Validar JWT token
            String username = JwtUtil.validarToken(token);
            Usuario usuario = obtenerUsuarioPorUsername(username);

            return TokenValidationResponseDTO.builder()
                    .valid(true)
                    .userId(usuario.getId())
                    .username(usuario.getNombreDeUsuario())
                    .isAnonymous(false)
                    .role(usuario.getRol().getNombre())
                    .permissions(usuario.getPermisos().stream()
                            .map(permiso -> permiso.toString())
                            .toList())
                    .build();

        } catch (Exception e) {
            return TokenValidationResponseDTO.builder()
                    .valid(false)
                    .build();
        }
    }
}
