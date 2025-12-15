package __tpa_mi_no_grupo_07.test.Ubicacion;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class TestGeoref {

    public static void main(String[] args) throws Exception {
        double lat = -34.6037;
        double lon = -58.3816;

        String urlString = String.format(java.util.Locale.US,
                "https://apis.datos.gob.ar/georef/api/ubicacion?lat=%f&lon=%f",
                lat, lon
        );

        URL url = new URL(urlString);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);

        int status = con.getResponseCode();
        System.out.println("HTTP Status: " + status);

        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line);
        }
        in.close();

        System.out.println("Respuesta API Georef: " + response.toString());
    }
}
