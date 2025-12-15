package org.ServicioFrontEnd.config;



import org.ServicioFrontEnd.providers.CustomAuthProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/*@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity
@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(provider)
                .build();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Allow all requests without authentication and disable CSRF to enable simple navigation
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                .anyRequest().permitAll()
            );

        return http.build();
    }

}*/
@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, CustomAuthProvider customAuthProvider) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable) // desactivamos CSRF por ahora (luego se puede mejorar)
            .authorizeHttpRequests(auth -> auth
            .requestMatchers(
                "/auth/login",   // tu formulario de login
                "/auth/register",      // página de registro
                "/css/**",        // recursos estáticos
                "/js/**",
                "/img/**",
                "/uploads/**",    // archivos subidos
                "/PaginaPrincipal",
                "/",
                "/Index",
                "/navegar-hechos",
                "/obtener-colecciones",
                //este es el path de SubirHecho
                "/nuevo",
                    "/**",
                "/coleccion/**",
                "/obtener-coleccion/**",
                "/hechos-en-mapa",
                "/solicitudes/**"
            ).permitAll()
            .anyRequest().authenticated() // el resto requiere estar logueado
            //.formLogin(AbstractHttpConfigurer::disable) // 🚫 desactiva el formLogin automático
            )
            .formLogin(form -> form
            .loginPage("/auth/login")         // 👈 Página de login (GET)
            .loginProcessingUrl("/auth/login") // 👈 Endpoint que procesa el POST
            .defaultSuccessUrl("/PaginaPrincipal", true)
            .failureUrl("/auth/login?error=true")
            .permitAll()
            )
            .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/PaginaPrincipal")
            .invalidateHttpSession(true)
            .deleteCookies("JSESSIONID", "accessToken", "refreshToken")
            );

        http.authenticationProvider(customAuthProvider);

        return http.build();
    }
}
