package com.transturkish.backend.config;

import com.transturkish.backend.repository.UsuarioRepository;
import com.transturkish.backend.model.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Set;

@Configuration
@Profile("railway")
public class SeguridadDemo implements WebMvcConfigurer, HandlerInterceptor {

    private final UsuarioRepository usuarios;

    public SeguridadDemo(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(this)
                .addPathPatterns("/api/palabras", "/api/palabras/**");
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        if (Set.of("GET", "HEAD", "OPTIONS")
                .contains(request.getMethod())) {

            return true;
        }

        String autorizacion =
                request.getHeader("Authorization");

        if (autorizacion != null
                && autorizacion.startsWith("Bearer ")
                && autorizacion.length() == 43) {

            String token = autorizacion.substring(7);

            String hash = HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(token.getBytes(StandardCharsets.UTF_8))
            );

            Usuario usuario = usuarios
                    .findByTokenHash(hash)
                    .orElse(null);

            if (usuario != null
                    && usuario.getSesionExpira() != null
                    && usuario.getSesionExpira().isAfter(Instant.now())) {

                return true;
            }
        }

        response.setStatus(401);

        return false;
    }
}