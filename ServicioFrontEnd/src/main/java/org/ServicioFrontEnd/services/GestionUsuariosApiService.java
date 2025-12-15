package org.ServicioFrontEnd.services;


import org.ServicioFrontEnd.dto.AuthResponseDTO;
import org.ServicioFrontEnd.dto.RegistroInputDTO;
import org.ServicioFrontEnd.services.internal.WebApiCallerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

/**
 * Servicio para gestión de alumnos y autenticación delegada
 */
@Service
public class GestionUsuariosApiService {

    private static final Logger log = LoggerFactory.getLogger(GestionUsuariosApiService.class);
    private final WebClient webClient;
    private final WebApiCallerService webApiCallerService;
    private final String authServiceUrl;
    private final String hechosServiceUrl;

    @Autowired
    public GestionUsuariosApiService(
            WebApiCallerService webApiCallerService,
            @Value("${auth.service.url}") String authServiceUrl,
            @Value("${hechos.service.url}") String hechosServiceUrl) {//AGREGADOR o DINAMICO, capaz necesitamos dos url
        this.webClient = WebClient.builder().build();
        this.webApiCallerService = webApiCallerService;
        this.authServiceUrl = authServiceUrl;
        this.hechosServiceUrl = hechosServiceUrl;
    }

    public AuthResponseDTO login(String username, String password) {
        try {
            AuthResponseDTO response = webClient
                    .post()
                    .uri(authServiceUrl + "/auth/login")
                    .bodyValue(Map.of(
                            "username", username,
                            "password", password
                    ))
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();
            return response;
        } catch (WebClientResponseException e) {
            log.error(e.getMessage());
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                // Login fallido - credenciales incorrectas
                return null;
            }
            // Otros errores HTTP
            throw new RuntimeException("Error en el servicio de autenticación: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio de autenticación: " + e.getMessage(), e);
        }
    }

    public AuthResponseDTO registro(RegistroInputDTO registroDTO) {
        try {
            AuthResponseDTO response = webClient
                    .post()
                    .uri(authServiceUrl + "/auth/registro")
                    .bodyValue(registroDTO)
                    .retrieve()
                    .bodyToMono(AuthResponseDTO.class)
                    .block();
            return response;
        } catch (WebClientResponseException e) {
            log.error("Error en el registro: {}", e.getMessage());
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                throw new RuntimeException("El usuario ya existe");
            }
            throw new RuntimeException("Error en el servicio de registro: " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión con el servicio de registro: " + e.getMessage(), e);
        }
    }

}
