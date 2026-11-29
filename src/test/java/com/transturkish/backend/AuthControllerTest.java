package com.transturkish.backend;

import com.transturkish.backend.controller.AuthController;
import com.transturkish.backend.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:auth_test",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class AuthControllerTest {

    @Autowired
    private AuthController controller;

    @Autowired
    private UsuarioRepository repository;

    private String nuevoCorreo() {
        return UUID.randomUUID() + "@example.com";
    }

    private AuthController.Registro registro(String correo) {

        return new AuthController.Registro(
                "Usuario de prueba",
                correo,
                "Clave123",
                "Direccion de prueba",
                true
        );
    }

    @Test
    void registrarUsuario() {

        String correo = nuevoCorreo();

        var respuesta = controller.registrar(
                registro(correo));

        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertNotNull(respuesta.getBody().id());

        var usuario = repository.findByCorreo(correo)
                .orElseThrow();

        assertNotEquals("Clave123", usuario.getClaveHash());
    }

    @Test
    void rechazarCorreoDuplicado() {

        String correo = nuevoCorreo();

        controller.registrar(registro(correo));

        var respuesta = controller.registrar(
                registro(correo));

        assertEquals(409, respuesta.getStatusCode().value());
    }

    @Test
    void rechazarRegistroInvalido() {

        var respuesta = controller.registrar(
                new AuthController.Registro(
                        "",
                        "correo-invalido",
                        "123",
                        "",
                        false
                )
        );

        assertEquals(400, respuesta.getStatusCode().value());
    }

    @Test
    void iniciarSesionCorrectamente() {

        String correo = nuevoCorreo();

        controller.registrar(registro(correo));

        var respuesta = controller.iniciarSesion(
                new AuthController.Login(
                        correo,
                        "Clave123"
                )
        );

        assertEquals(200, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertFalse(respuesta.getBody().token().isBlank());

        var usuario = repository.findByCorreo(correo)
                .orElseThrow();

        assertNotEquals(
                respuesta.getBody().token(),
                usuario.getTokenHash());
    }

    @Test
    void rechazarClaveIncorrecta() {

        String correo = nuevoCorreo();

        controller.registrar(registro(correo));

        var respuesta = controller.iniciarSesion(
                new AuthController.Login(
                        correo,
                        "Incorrecta123"
                )
        );

        assertEquals(401, respuesta.getStatusCode().value());
    }

    @Test
    void recuperarPerfilAutenticado() {

        String correo = nuevoCorreo();

        controller.registrar(registro(correo));

        var sesion = controller.iniciarSesion(
                new AuthController.Login(
                        correo,
                        "Clave123"
                )
        ).getBody();

        assertNotNull(sesion);

        var perfil = controller.obtenerPerfil(
                "Bearer " + sesion.token());

        assertEquals(200, perfil.getStatusCode().value());
        assertEquals(correo, perfil.getBody().correo());
    }

    @Test
    void rechazarPerfilSinSesion() {

        var respuesta = controller.obtenerPerfil(null);

        assertEquals(401, respuesta.getStatusCode().value());
    }

    @Test
    void cerrarSesionInvalidaToken() {

        String correo = nuevoCorreo();

        controller.registrar(registro(correo));

        var sesion = controller.iniciarSesion(
                new AuthController.Login(
                        correo,
                        "Clave123"
                )
        ).getBody();

        assertNotNull(sesion);

        String autorizacion = "Bearer " + sesion.token();

        var cierre = controller.cerrarSesion(autorizacion);

        assertEquals(204, cierre.getStatusCode().value());

        var perfil = controller.obtenerPerfil(autorizacion);

        assertEquals(401, perfil.getStatusCode().value());
    }

    @Test
    void rechazarSesionExpirada() {

        String correo = nuevoCorreo();

        controller.registrar(registro(correo));

        var sesion = controller.iniciarSesion(
                new AuthController.Login(
                        correo,
                        "Clave123"
                )
        ).getBody();

        assertNotNull(sesion);

        var usuario = repository.findByCorreo(correo)
                .orElseThrow();

        usuario.guardarSesion(
                usuario.getTokenHash(),
                Instant.now().minusSeconds(60)
        );

        repository.save(usuario);

        var respuesta = controller.obtenerPerfil(
                "Bearer " + sesion.token());

        assertEquals(401, respuesta.getStatusCode().value());
    }

    @Test
    void nuevoLoginInvalidaSesionAnterior() {

        String correo = nuevoCorreo();

        controller.registrar(registro(correo));

        var datos = new AuthController.Login(
                correo, "Clave123");

        var primera = controller.iniciarSesion(datos)
                .getBody();

        var segunda = controller.iniciarSesion(datos)
                .getBody();

        assertNotNull(primera);
        assertNotNull(segunda);

        assertNotEquals(primera.token(), segunda.token());

        assertEquals(
                401,
                controller.obtenerPerfil(
                        "Bearer " + primera.token()
                ).getStatusCode().value()
        );

        assertEquals(
                200,
                controller.obtenerPerfil(
                        "Bearer " + segunda.token()
                ).getStatusCode().value()
        );
    }
}