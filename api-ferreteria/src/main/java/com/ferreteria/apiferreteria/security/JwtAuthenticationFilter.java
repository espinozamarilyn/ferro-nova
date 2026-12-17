
package com.ferreteria.apiferreteria.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ferreteria.apiferreteria.entity.EntityUser;
import com.ferreteria.apiferreteria.repository.RepositoryUser;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final RepositoryUser repositoryUser;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            RepositoryUser repositoryUser) {

        this.jwtService = jwtService;
        this.repositoryUser = repositoryUser;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization == null ||
                !authorization.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7);

        try {

            String idUser = jwtService.extractUserId(token);

            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                EntityUser user = repositoryUser.findById(idUser)
                    .orElse(null);

                if (user != null
                        && Boolean.TRUE.equals(user.getStatus())
                        && jwtService.isTokenValid(token, idUser)) {

                    SecurityUserDetails userDetails =
                        new SecurityUserDetails(user);

                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                        );

                    authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                            .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
                }
            }

        } catch (JwtException | IllegalArgumentException exception) {

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
