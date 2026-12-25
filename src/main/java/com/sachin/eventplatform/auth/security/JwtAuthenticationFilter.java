package com.sachin.eventplatform.auth.security;


import com.sachin.eventplatform.common.LoggerFactoryUtil;
import com.sachin.eventplatform.user.entity.RoleName;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private static final Logger logger = LoggerFactoryUtil.getLogger(JwtAuthenticationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        logger.info("Jwt authentication filter AuthHeader : " + authHeader);
        String token = authHeader.substring(7);

        try {
            if (jwtService.isTokenValid(token) && SecurityContextHolder.getContext().getAuthentication() == null) {

                logger.info("token = " + token);
                Claims claims = jwtService.extractAllClaims(token);
                UUID userId = UUID.fromString(claims.getSubject());
//                logger.info("user Id : " + userId);
                List<String> roles = claims.get("roles",List.class);
                logger.info("roles = " + roles);
                List<SimpleGrantedAuthority> authorities = roles.stream().map(role->new SimpleGrantedAuthority("ROLE_"+role)).toList();
                var authentication = new UsernamePasswordAuthenticationToken(userId, null,authorities);

                logger.info("user Id : " + userId);
                logger.info("Authorities : " + authorities);
                logger.info("Authentication : " + authentication);

                SecurityContext context =SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);

                SecurityContextHolder.setContext(context);
//                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("JWT authentication failed", e);
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);

    }
}
