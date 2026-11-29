package com.transturkish.backend;

import com.transturkish.backend.config.SeguridadDemo;
import com.transturkish.backend.controller.AuthController;
import com.transturkish.backend.repository.UsuarioRepository;
import com.transturkish.backend.model.Usuario;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SeguridadDemoTest {

    private final UsuarioRepository repo =
            mock(UsuarioRepository.class);

    private final SeguridadDemo seguridad =
            new SeguridadDemo(repo);

    private final String token =
            "12345678-1234-1234-1234-123456789012";

    private String hashToken() throws Exception {

        return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                        .digest(token.getBytes(StandardCharsets.UTF_8))
        );
    }

    @Test
    void permiteConsultarSinSesion() throws Exception {

        var request = new MockHttpServletRequest(
                "GET", "/api/palabras");

        assertTrue(seguridad.preHandle(
                request,
                new MockHttpServletResponse(),
                new Object()));
    }

    @Test
    void impideModificarSinSesion() throws Exception {

        var request = new MockHttpServletRequest(
                "POST", "/api/palabras");

        var response = new MockHttpServletResponse();

        assertFalse(seguridad.preHandle(
                request, response, new Object()));

        assertEquals(401, response.getStatus());
    }

    @Test
    void permiteModificarConSesionValida() throws Exception {

        Usuario usuario = mock(Usuario.class);

        when(usuario.getSesionExpira())
                .thenReturn(Instant.now().plusSeconds(600));

        when(repo.findByTokenHash(hashToken()))
                .thenReturn(Optional.of(usuario));

        var request = new MockHttpServletRequest(
                "PUT", "/api/palabras/1");

        request.addHeader("Authorization", "Bearer " + token);

        assertTrue(seguridad.preHandle(
                request,
                new MockHttpServletResponse(),
                new Object()));
    }

    @Test
    void rechazaSesionExpirada() throws Exception {

        Usuario usuario = mock(Usuario.class);

        when(usuario.getSesionExpira())
                .thenReturn(Instant.now().minusSeconds(600));

        when(repo.findByTokenHash(hashToken()))
                .thenReturn(Optional.of(usuario));

        var request = new MockHttpServletRequest(
                "DELETE", "/api/palabras/1");

        request.addHeader("Authorization", "Bearer " + token);

        var response = new MockHttpServletResponse();

        assertFalse(seguridad.preHandle(
                request, response, new Object()));

        assertEquals(401, response.getStatus());
    }

    @Test
    void rechazaRegistroDeCorreoNoAutorizado() {

        AuthController auth = new AuthController(repo);

        ReflectionTestUtils.setField(
                auth, "registroRestringido", true);

        ReflectionTestUtils.setField(
                auth, "correosDemo", "demo@example.com");

        var respuesta = auth.registrar(
                new AuthController.Registro(
                        "Estudiante",
                        "otro@example.com",
                        "Clave123",
                        "Santiago",
                        true
                )
        );

        assertEquals(403, respuesta.getStatusCode().value());

        verifyNoInteractions(repo);
    }

    @Test
    void rechazaLoginDeCorreoNoAutorizado() {

        AuthController auth = new AuthController(repo);

        ReflectionTestUtils.setField(
                auth, "registroRestringido", true);

        ReflectionTestUtils.setField(
                auth, "correosDemo", "demo@example.com");

        var respuesta = auth.iniciarSesion(
                new AuthController.Login(
                        "otro@example.com",
                        "Clave123"
                )
        );

        assertEquals(401, respuesta.getStatusCode().value());

        verifyNoInteractions(repo);
    }
}