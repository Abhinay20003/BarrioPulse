
package org.chieac.barriopulse.config;

import java.io.IOException;
import java.util.UUID;

import org.chieac.barriopulse.service.JwtService;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    


@Override
protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain)
        throws ServletException, IOException {

    String authorizationHeader =
            request.getHeader(HttpHeaders.AUTHORIZATION);

    if (authorizationHeader == null ||
            !authorizationHeader.startsWith("Bearer ")) {

        filterChain.doFilter(request, response);
        return;
    }

    String token = authorizationHeader.substring(7);

    try {
        if (jwtService.isTokenValid(token)) {

            UUID instructorId =
                    jwtService.extractInstructorId(token);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            instructorId.toString(),
                            null,
                            java.util.Collections.emptyList()
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);
        } else {
            SecurityContextHolder.clearContext();
        }

    } catch (IllegalArgumentException exception) {
        SecurityContextHolder.clearContext();
    }

    filterChain.doFilter(request, response);
}

}
