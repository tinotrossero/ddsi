package org.GestoDeUsuarios.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;

import java.security.Key;
import java.util.Date;
import java.util.List;

public class JwtUtil {
    @Getter
    //todo: Con el comando de abajo se esta creando una nueva llave, por lo que ante reinicio se rompen todos los tokens creados anteriormente (se puede tomar la llave desde un .config)
    private static final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000; // 15 min
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 días

    /*public static String generarAccessToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuer("gestion-hechos-server")
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
                .signWith(key)
                .compact();
    }*/
    // Genera access token incluyendo roles y permisos
    public static String generarAccessToken(String username, String role, List<String> permisos) {
        JwtBuilder builder = Jwts.builder()
            .setSubject(username)
            .setIssuer("gestion-hechos-server")
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
            .claim("type", "access")
            .claim("role", role);

        if (permisos != null && !permisos.isEmpty()) {
            builder.claim("permisos", permisos);
        }

        return builder.signWith(key).compact();
    }


    public static String generarRefreshToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuer("gestion-hechos-server")
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
                .claim("type", "refresh") // diferenciamos refresh del access
                .signWith(key)
                .compact();
    }

    public static String validarToken(String token) {
        /*return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();*/
        return getClaims(token).getSubject();
    }

    // Helper para obtener Claims (ya valida firma)
    public static Claims getClaims(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
}