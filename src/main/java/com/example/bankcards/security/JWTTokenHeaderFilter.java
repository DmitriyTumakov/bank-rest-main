package com.example.bankcards.security;

import com.example.bankcards.entity.UserEntity;
import com.example.bankcards.exception.AuthenticationException;
import com.example.bankcards.repository.UserRepository;
import com.zaxxer.hikari.util.Credentials;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JWTTokenHeaderFilter extends OncePerRequestFilter {
    private final String AUTH_TOKEN_HEADER = "Auth-Token";
    private final String BEARER_PREFIX = "Bearer ";
    private final UserRepository userRepository;
    private final JWTTokenService jwtTokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String rawAuthToken = request.getHeader(AUTH_TOKEN_HEADER);

        if (StringUtils.isEmpty(rawAuthToken) || !rawAuthToken.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = rawAuthToken.substring(BEARER_PREFIX.length());
        String username;
        try {
            username = jwtTokenService.extractUsername(token);
        } catch (Exception e) {
            setStatusInvalidToken(response);
            return;
        }

        if (StringUtils.isNotEmpty(username)) {
            Optional<UserEntity> userOpt = userRepository.findByUsername(username);
            if (userOpt.isPresent()) {
                UserEntity user = userOpt.get();
                if (jwtTokenService.validateToken(token, user)) {
                    SecurityContext context = SecurityContextHolder.createEmptyContext();

                    Credentials credentials = new Credentials(username, user.getPassword());

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            user,
                            credentials,
                            user.getAuthorities()
                    );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    context.setAuthentication(authToken);
                    SecurityContextHolder.setContext(context);
                } else {
                    setStatusInvalidToken(response);
                    return;
                }
            } else {
                setStatusInvalidToken(response);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setStatusInvalidToken(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("Invalid token");
    }
}
