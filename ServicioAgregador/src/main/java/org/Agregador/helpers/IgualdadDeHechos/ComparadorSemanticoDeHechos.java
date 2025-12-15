package org.Agregador.helpers.IgualdadDeHechos;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ComparadorSemanticoDeHechos {
    @Getter
    private final double umbralCoincidencia;
    private final int longitudMinimaToken;
    private final double pesoOrdenPalabras;
    private final Map<String, Set<String>> cacheSinonimos;

    public ComparadorSemanticoDeHechos() {
        this(0.7, 3, 0.3);
    }

    public ComparadorSemanticoDeHechos(double umbralCoincidencia,
                                       int longitudMinimaToken,
                                       double pesoOrdenPalabras) {
        this.umbralCoincidencia = umbralCoincidencia;
        this.longitudMinimaToken = longitudMinimaToken;
        this.pesoOrdenPalabras = pesoOrdenPalabras;
        this.cacheSinonimos = new ConcurrentHashMap<>();
    }

    public boolean sonHechosRelacionados(String titulo1, String titulo2) {
        return calcularSimilitud(titulo1, titulo2) >= umbralCoincidencia;
    }

    public double calcularSimilitud(String titulo1, String titulo2) {
        // Preprocesamiento avanzado
        List<String> tokens1 = normalizarYFiltrar(titulo1);
        List<String> tokens2 = normalizarYFiltrar(titulo2);

        // Similitud por palabras compartidas
        double similitudTokens = calcularSimilitudTokens(tokens1, tokens2);

        // Similitud por secuencias comunes
        double similitudSecuencias = calcularSimilitudSecuencia(tokens1, tokens2);

        // Combinación ponderada
        return (similitudTokens * (1 - pesoOrdenPalabras)) +
                (similitudSecuencias * pesoOrdenPalabras);
    }

    private List<String> normalizarYFiltrar(String texto) {
        if (texto == null) return new ArrayList<>();

        // Normalización más agresiva
        String normalizado = texto.toLowerCase()
                .replaceAll("[^a-záéíóúüñ\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        return Arrays.stream(normalizado.split("\\s+"))
                .filter(token -> token.length() >= longitudMinimaToken)
                .filter(token -> !token.matches("^(el|la|los|las|un|una|de|en|a|por|con)$"))
                .toList();
    }

    private double calcularSimilitudTokens(List<String> tokens1, List<String> tokens2) {
        if (tokens1.isEmpty() || tokens2.isEmpty()) return 0.0;

        Set<String> set1 = new HashSet<>(tokens1);
        Set<String> set2 = new HashSet<>(tokens2);

        int coincidencias = 0;

        // Para cada palabra en set1, buscar equivalente en set2
        for (String t1 : set1) {
            boolean encontrado = false;
            for (String t2 : set2) {
                if (sonPalabrasEquivalentes(t1, t2)) {
                    coincidencias++;
                    encontrado = true;
                    break;
                }
            }
        }

        // También contar coincidencias desde set2 hacia set1 para ser más justos
        int coincidenciasInversa = 0;
        for (String t2 : set2) {
            for (String t1 : set1) {
                if (sonPalabrasEquivalentes(t2, t1)) {
                    coincidenciasInversa++;
                    break;
                }
            }
        }

        // Usar el promedio de ambas direcciones para ser más preciso
        double coincidenciasPromedio = (coincidencias + coincidenciasInversa) / 2.0;
        int maxTokens = Math.max(set1.size(), set2.size());
        return coincidenciasPromedio / maxTokens;
    }

    private boolean sonPalabrasEquivalentes(String palabra1, String palabra2) {
        // 1. Coincidencia exacta
        if (palabra1.equals(palabra2)) {
            return true;
        }

        // 2. Coincidencia de substrings (para palabras compuestas)
        if (palabra1.contains(palabra2) || palabra2.contains(palabra1)) {
            return true;
        }

        // 3. Verificar sinónimos
        return sonSinonimos(palabra1, palabra2);
    }

    private double calcularSimilitudSecuencia(List<String> tokens1, List<String> tokens2) {
        if (tokens1.isEmpty() || tokens2.isEmpty()) return 0.0;

        int maxCoincidencias = 0;

        // Probar desde diferentes puntos de inicio
        for (int i = 0; i < tokens1.size(); i++) {
            int coincidencias = 0;
            int k = i;

            for (int j = 0; j < tokens2.size() && k < tokens1.size(); j++, k++) {
                if (sonPalabrasEquivalentes(tokens1.get(k), tokens2.get(j))) {
                    coincidencias++;
                }
            }

            if (coincidencias > maxCoincidencias) {
                maxCoincidencias = coincidencias;
            }
        }

        return (double) maxCoincidencias / Math.max(tokens1.size(), tokens2.size());
    }

    private boolean sonSinonimos(String palabra1, String palabra2) {
        if (palabra1.equals(palabra2)) return false;

        Set<String> sinonimos1 = obtenerSinonimos(palabra1);
        Set<String> sinonimos2 = obtenerSinonimos(palabra2);

        // Verificar si son sinónimos directos
        boolean resultado = sinonimos1.contains(palabra2) || sinonimos2.contains(palabra1);

        // Verificar si hay raíces comunes (para casos como "colapsado" vs "colapso")
        if (!resultado) {
            resultado = tienenRaizComun(palabra1, palabra2) ||
                    compartenSinonimos(sinonimos1, sinonimos2);
        }

        return resultado;
    }

    // Verificar si comparten raíz común
    private boolean tienenRaizComun(String palabra1, String palabra2) {
        String raiz1 = extraerRaiz(palabra1);
        String raiz2 = extraerRaiz(palabra2);

        return raiz1.equals(raiz2) && raiz1.length() >= 4;
    }

    // Extraer raíz de una palabra (simplificado)
    private String extraerRaiz(String palabra) {
        // Remover sufijos comunes en español
        if (palabra.length() <= 4) return palabra;

        if (palabra.endsWith("ado") || palabra.endsWith("ido")) {
            return palabra.substring(0, palabra.length() - 3);
        }
        if (palabra.endsWith("ar") || palabra.endsWith("er") || palabra.endsWith("ir")) {
            return palabra.substring(0, palabra.length() - 2);
        }
        if (palabra.endsWith("o") || palabra.endsWith("a")) {
            return palabra.substring(0, palabra.length() - 1);
        }

        return palabra;
    }

    // Verificar si los conjuntos de sinónimos se intersectan
    private boolean compartenSinonimos(Set<String> sinonimos1, Set<String> sinonimos2) {
        Set<String> interseccion = new HashSet<>(sinonimos1);
        interseccion.retainAll(sinonimos2);
        interseccion.removeAll(Set.of(""));

        // Si hay al menos 1 sinónimo en común, considerarlos relacionados
        return interseccion.size() >= 1;
    }

    private Set<String> obtenerSinonimos(String palabra) {
        if (cacheSinonimos.containsKey(palabra)) {
            return cacheSinonimos.get(palabra);
        }

        Set<String> sinonimos = new HashSet<>();
        sinonimos.add(palabra);

        try {
            // Intentar con múltiples APIs
            obtenerSinonimosDeDatamuse(palabra, sinonimos);

            // Si no encontramos suficientes sinónimos, intentar con otra API
            if (sinonimos.size() <= 2) {
                Thread.sleep(200);
                obtenerSinonimosDeSinonimosOnline(palabra, sinonimos);
            }

        } catch (Exception e) {
            System.err.println("Error obteniendo sinónimos para '" + palabra + "': " + e.getMessage());
        }

        cacheSinonimos.put(palabra, sinonimos);
        return sinonimos;
    }

    private void obtenerSinonimosDeDatamuse(String palabra, Set<String> sinonimos) {
        try {
            String encodedPalabra = URLEncoder.encode(palabra, StandardCharsets.UTF_8);
            String urlStr = "https://api.datamuse.com/words?rel_syn=" + encodedPalabra + "&max=15";

            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("Accept", "application/json");

            if (connection.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String json = response.toString();
                Pattern pattern = Pattern.compile("\"word\"\\s*:\\s*\"([^\"]+)\"");
                Matcher matcher = pattern.matcher(json);

                while (matcher.find()) {
                    String termino = limpiarTermino(matcher.group(1));
                    if (esTerminoValido(termino, palabra)) {
                        sinonimos.add(termino);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error con Datamuse para '" + palabra + "': " + e.getMessage());
        }
    }

    private void obtenerSinonimosDeSinonimosOnline(String palabra, Set<String> sinonimos) {
        try {
            String encodedPalabra = URLEncoder.encode(palabra, StandardCharsets.UTF_8);
            String urlStr = "https://www.sinonimosonline.com/" + encodedPalabra + "/";

            URL url = new URL(urlStr);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            if (connection.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String html = response.toString();

                Pattern pattern = Pattern.compile(
                        "<a[^>]*href=[\"']/[^/]+/[\"'][^>]*>([a-záéíóúüñ]{4,})</a>",
                        Pattern.CASE_INSENSITIVE
                );
                Matcher matcher = pattern.matcher(html);

                int count = 0;
                while (matcher.find() && count < 10) {
                    String termino = limpiarTermino(matcher.group(1));
                    if (esTerminoValido(termino, palabra)) {
                        sinonimos.add(termino);
                        count++;
                    }
                }
            }
        } catch (Exception e) {
            // Silenciar errores de la API alternativa
        }
    }

    private String limpiarTermino(String termino) {
        return termino.toLowerCase()
                .replaceAll("[^a-záéíóúüñ]", "")
                .trim();
    }

    private boolean esTerminoValido(String termino, String palabraOriginal) {
        return termino.length() >= longitudMinimaToken &&
                !termino.equals(palabraOriginal) &&
                !termino.isEmpty() &&
                !termino.matches("^(el|la|los|las|un|una|de|en|a|por|con)$");
    }

    public void limpiarCache() {
        cacheSinonimos.clear();
    }
}