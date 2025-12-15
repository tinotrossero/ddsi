package org.Agregador.helpers;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.regex.Pattern;

@Component
public class NormalizadorStrings {
    //Normaliza una cadena convirtiéndola a mayúsculas, sin tildes, y con espacios únicos.
    public String normalizar(String input) {
        if (input == null) return null;
        String sinAcentos = Normalizer.normalize(input, Normalizer.Form.NFD);
        sinAcentos = sinAcentos.replaceAll("\\p{M}", "");
        String conUnSoloEspacio = sinAcentos.replaceAll("\\s+", " ");
        return conUnSoloEspacio.trim().toUpperCase();
    }
    public String normalizarONull(String input) {
        if (input == null) return null;

        // Normalizar como siempre
        String n = normalizar(input);

        // Si queda en vacío, devolvemos NULL para que no filtre
        return n.isBlank() ? null : n;
    }
}


/*
EJEMPLO DE INYECCION
@Autowired
private NormalizadorStrings normalizador;

public void ejemplo() {
    String original = "HolA  tíno jijOOo";
    String resultado = normalizador.normalizar(original);  // "HOLA TINO JIJOOO"
}

*/