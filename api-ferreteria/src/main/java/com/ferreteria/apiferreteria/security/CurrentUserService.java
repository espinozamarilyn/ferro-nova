
package com.ferreteria.apiferreteria.security;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public Optional<Jwt> currentJwt() {

        Authentication authentication =
            SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return Optional.empty();
        }

        if (authentication.getPrincipal() instanceof Jwt jwt) {
            return Optional.of(jwt);
        }

        return Optional.empty();
    }

    public boolean isAuthenticated() {
        return currentJwt().isPresent();
    }

    public String username() {

        return currentJwt()
            .map(jwt -> {

                String preferredUsername =
                    jwt.getClaimAsString("preferred_username");

                return preferredUsername != null &&
                        !preferredUsername.isBlank()
                    ? preferredUsername
                    : jwt.getSubject();

            })
            .orElse("");
    }

    public Map<String, Object> claims() {

        return currentJwt()
            .map(Jwt::getClaims)
            .orElseGet(Map::of);
    }

    public List<String> roles() {

        Authentication authentication =
            SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null) {
            return List.of();
        }

        return authentication.getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority ->
                authority.startsWith("ROLE_")
            )
            .map(authority ->
                authority.substring("ROLE_".length())
            )
            .toList();
    }

    public boolean hasRole(String role) {

        if (role == null || role.isBlank()) {
            return false;
        }

        return roles()
            .stream()
            .anyMatch(current ->
                current.equalsIgnoreCase(role)
            );
    }

    // Método adicional para localizar al usuario
    // de la ferretería mediante su correo.

    public Optional<String> email() {

        return currentJwt()
            .map(jwt -> jwt.getClaimAsString("email"))
            .filter(email ->
                email != null && !email.isBlank()
            )
            .map(email ->
                email.trim().toLowerCase(Locale.ROOT)
            );
    }
}
