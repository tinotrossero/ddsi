package __tpa_mi_no_grupo_07.models.entities.Fuentes;

import java.util.List;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import __tpa_mi_no_grupo_07.models.dtos.Coleccion.HechoDTO;
import __tpa_mi_no_grupo_07.models.dtos.external.proxy.ProxyCatedraResponse;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

//@Component
public class ImportadorProxyCatedra {
    @Getter
    @Setter
    private String base_url;
    // Poner esto en un config
    private String email = "ddsi@gmail.com";
    private String password = "ddsi2025*";
    private String token;
    // private WebClient webClient;

    public ImportadorProxyCatedra(String base_url) {
        this.base_url = base_url;
        this.token = null;
        // this.webClient = WebClient.builder()
        //     .baseUrl(base_url)
        //     .build();
    }

    private void login(WebClient webClient) {
        Map<String, String> loginBody = Map.of(
            "email", this.email,
            "password", this.password
        );
        
        Map<String, Object> response = webClient.post()
            .uri("/api/login")
            .bodyValue(loginBody)
            .retrieve()
            .bodyToMono(Map.class)
            .block();
            
        Map<String, Object> data = (Map<String, Object>) response.get("data");


        this.token = data.get("access_token").toString();
    }

 
    public ProxyCatedraResponse obtenerHechos(WebClient webClient) {
        if (this.token == null) {
            login(webClient);
        }
        return webClient.get()
            .uri("/api/desastres")
            .header("Authorization", "Bearer " + this.token)
            .retrieve()
            .bodyToMono(ProxyCatedraResponse.class)
            .block();
    }
    
    public ProxyCatedraResponse obtenerHechoPorId(String id, WebClient webClient) {
        if (this.token == null) {
            login(webClient);
        }
        
        return webClient.get()
            .uri("/api/desastres/{id}", id)
            .header("Authorization", "Bearer " + this.token)
            .retrieve()
            .bodyToMono(ProxyCatedraResponse.class)
            .block();
    }
}
