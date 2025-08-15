package org.ServicioDinamico.DetectorSpam;


import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class DetectorSpam implements IDetectorDeSpam {

    private final Map<String, Integer> frecuencia = new HashMap<>();
    private final int UMBRAL = 2;

    @Override
    public boolean esSpam(String texto) {
        String normalizado = normalizar(texto);
        int ocurrencias = frecuencia.getOrDefault(normalizado, 0) + 1;
        frecuencia.put(normalizado, ocurrencias);
        return ocurrencias >= UMBRAL;
    }

    private String normalizar(String texto) {
        return texto
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }
}