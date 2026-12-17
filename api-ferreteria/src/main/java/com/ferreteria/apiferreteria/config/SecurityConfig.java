
package com.ferreteria.apiferreteria.config;

import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.ferreteria.apiferreteria.security.JwtAuthenticationFilter;
import com.ferreteria.apiferreteria.security.KeycloakJwtAuthenticationConverter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final KeycloakJwtAuthenticationConverter
            keycloakJwtAuthenticationConverter;

    public SecurityConfig(
            KeycloakJwtAuthenticationConverter
                    keycloakJwtAuthenticationConverter) {

        this.keycloakJwtAuthenticationConverter =
                keycloakJwtAuthenticationConverter;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .cors(Customizer.withDefaults())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()

                // Documentación OpenAPI y Swagger.
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs",
                    "/v3/api-docs/**"
                ).permitAll()

                // Los antiguos endpoints de autenticación propia
                // ya no se utilizarán.
                .requestMatchers(
                    "/api/auth/setup",
                    "/api/auth/login"
                ).denyAll()

                // Endpoints administrativos.
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // El resto requiere un usuario de Keycloak
                // con rol ADMIN o VENDEDOR.
                .anyRequest()
                    .hasAnyRole("ADMIN", "VENDEDOR")
            )

            // Validación de tokens de Keycloak.
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        keycloakJwtAuthenticationConverter
                    )
                )
            );

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
            java.util.Arrays.stream(System.getenv().getOrDefault("APP_CORS_ALLOWED_ORIGINS", "http://localhost:4200").split(",")).map(String::trim).filter(origin -> !origin.isBlank()).toList()
        );

        config.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
            )
        );

        config.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        config.setExposedHeaders(
            List.of("Authorization")
        );

        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // Deshabilita el filtro JWT antiguo para que Spring Boot
    // no lo registre como filtro servlet independiente.
    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter>
            jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}
