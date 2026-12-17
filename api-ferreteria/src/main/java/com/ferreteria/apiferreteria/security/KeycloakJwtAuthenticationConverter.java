
package com.ferreteria.apiferreteria.security;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

@Component
public class KeycloakJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtGrantedAuthoritiesConverter scopeConverter =
            new JwtGrantedAuthoritiesConverter();

    private final Set<String> resourceClients;

    public KeycloakJwtAuthenticationConverter(
            @Value("${app.security.keycloak.resource-clients:app-ferreteria}")
            List<String> resourceClients) {

        this.scopeConverter.setAuthoritiesClaimName("scope");
        this.scopeConverter.setAuthorityPrefix("SCOPE_");

        this.resourceClients = new LinkedHashSet<>();

        resourceClients.forEach(client ->
                this.resourceClients.add(client.trim()));
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        Set<GrantedAuthority> authorities = new LinkedHashSet<>();

        Collection<GrantedAuthority> scopes =
                scopeConverter.convert(jwt);

        if (scopes != null) {
            authorities.addAll(scopes);
        }

        extractRoles(jwt).forEach(role ->
                authorities.add(
                    new SimpleGrantedAuthority(
                        ROLE_PREFIX + role.toUpperCase(Locale.ROOT)
                    )
                )
        );

        return new JwtAuthenticationToken(
                jwt,
                authorities,
                resolvePrincipalName(jwt)
        );
    }

    private String resolvePrincipalName(Jwt jwt) {

        String username = jwt.getClaimAsString("preferred_username");

        if (username != null && !username.isBlank()) {
            return username;
        }

        return jwt.getSubject();
    }

    private Set<String> extractRoles(Jwt jwt) {

        Set<String> roles = new LinkedHashSet<>();

        // Roles asignados directamente al realm.
        addRoles(roles, jwt.getClaim("realm_access"));

        // Roles asignados a clientes.
        Object resourceAccess = jwt.getClaim("resource_access");

        if (resourceAccess instanceof Map<?, ?> resources) {

            resources.forEach((client, access) -> {

                if (resourceClients.isEmpty()
                        || resourceClients.contains(String.valueOf(client))) {

                    addRoles(roles, access);
                }
            });
        }

        return roles;
    }

    private void addRoles(Set<String> target, Object container) {

        if (!(container instanceof Map<?, ?> map)) {
            return;
        }

        Object roles = map.get("roles");

        if (roles instanceof Collection<?> collection) {

            collection.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .filter(role -> !role.isBlank())
                    .forEach(target::add);
        }
    }
}
