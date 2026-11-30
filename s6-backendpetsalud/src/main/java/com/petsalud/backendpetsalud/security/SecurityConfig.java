package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.security.UsuarioDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UsuarioDetailsService usuarioDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/usuarios/registro").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/citas/veterinario/**", "/api/citas/entre-fechas")
                                .hasAnyAuthority("VETERINARIO", "ADMIN")
                        .requestMatchers("/api/expedientes/**")
                                .hasAnyAuthority("VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/citas/*/estado")
                                .hasAnyAuthority("VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/citas/**")
                                .hasAnyAuthority("VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/citas")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/citas/**")
                                .hasAnyAuthority("CLIENTE", "VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/mascotas/propietario/**")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/mascotas/**")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/mascotas/**")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/mascotas/**")
                                .hasAnyAuthority("CLIENTE", "VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/productos/**")
                                .hasAnyAuthority("CLIENTE", "VETERINARIO", "ADMIN")
                        .requestMatchers("/api/productos/**")
                                .hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/ventas")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/ventas/usuario/**")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers("/api/ventas/**")
                                .hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/notificaciones/**", "/api/recompensas/**")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/notificaciones/**")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/notificaciones/**")
                                .hasAnyAuthority("CLIENTE", "ADMIN")
                        .requestMatchers("/api/notificaciones/**")
                                .hasAnyAuthority("VETERINARIO", "ADMIN")
                        .requestMatchers("/api/recompensas/**")
                                .hasAuthority("ADMIN")
                        .requestMatchers("/api/usuarios/**")
                                .hasAuthority("ADMIN")
                        .anyRequest().authenticated()
                )
                .userDetailsService(usuarioDetailsService)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .httpBasic(withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Necesario para la autenticación en AuthController
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
