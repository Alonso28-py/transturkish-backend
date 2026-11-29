package com.transturkish.backend.controller;

import com.transturkish.backend.model.Usuario;
import com.transturkish.backend.repository.UsuarioRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final UsuarioRepository repository;

    @Value("${tt.demo.restringir:false}")
    private boolean registroRestringido;

    @Value("${tt.demo.correos:}")
    private String correosDemo;

    private boolean correoPermitido(String correo) {

        if (!registroRestringido) {
            return true;
        }

        return Arrays.stream(correosDemo.split(","))
                .map(String::trim)
                .anyMatch(c -> c.equalsIgnoreCase(correo));
    }

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public AuthController(UsuarioRepository repository) {
        this.repository = repository;
    }

    // Datos recibidos desde el formulario de registro
    public record Registro(
            String nombre,
            String correo,
            String clave,
            String direccion,
            Boolean aceptaTerminos) {
    }

    // Datos recibidos al iniciar sesion
    public record Login(
            String correo,
            String clave) {
    }

    // Informacion publica del usuario
    public record Perfil(
            Long id,
            String nombre,
            String correo,
            String direccion) {
    }

    // Respuesta del inicio de sesion
    public record Sesion(
            String token,
            Perfil usuario) {
    }

    @PostMapping("/usuarios/registro")
    public ResponseEntity<Perfil> registrar(
            @RequestBody Registro datos) {

        if (datos == null
                || !textoValido(datos.nombre())
                || !correoValido(datos.correo())
                || !claveValida(datos.clave())
                || !textoValido(datos.direccion())
                || !Boolean.TRUE.equals(
                        datos.aceptaTerminos())) {

            return ResponseEntity.badRequest().build();
        }

        String correo = normalizarCorreo(datos.correo());

        if (!correoPermitido(correo)) {
            return ResponseEntity.status(403).build();
        }

        if (repository.existsByCorreo(correo)) {
            return ResponseEntity.status(
                    HttpStatus.CONFLICT
            ).build();
        }

        Usuario usuario = new Usuario(
                datos.nombre().trim(),
                correo,
                encoder.encode(datos.clave()),
                datos.direccion().trim()
        );

        try {
            Usuario guardado =
                    repository.saveAndFlush(usuario);

            return ResponseEntity.status(
                    HttpStatus.CREATED
            ).body(crearPerfil(guardado));

        } catch (DataIntegrityViolationException e) {

            return ResponseEntity.status(
                    HttpStatus.CONFLICT
            ).build();
        }
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Sesion> iniciarSesion(
            @RequestBody Login datos) {

        if (datos == null
                || !correoValido(datos.correo())
                || !claveValida(datos.clave())) {

            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED
            ).build();
        }

        if (!correoPermitido(normalizarCorreo(datos.correo()))) {
            return ResponseEntity.status(401).build();
        }

        Usuario usuario = repository
                .findByCorreo(
                        normalizarCorreo(datos.correo()))
                .orElse(null);

        if (usuario == null
                || !encoder.matches(
                        datos.clave(),
                        usuario.getClaveHash())) {

            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED
            ).build();
        }

        String token = UUID.randomUUID().toString();

        usuario.guardarSesion(
                protegerToken(token),
                Instant.now().plus(7, ChronoUnit.DAYS)
        );

        repository.save(usuario);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new Sesion(
                        token,
                        crearPerfil(usuario)
                ));
    }

    @GetMapping("/usuarios/me")
    public ResponseEntity<Perfil> obtenerPerfil(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String autorizacion) {

        Usuario usuario =
                buscarUsuarioAutenticado(autorizacion);

        if (usuario == null) {
            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED
            ).build();
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(crearPerfil(usuario));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> cerrarSesion(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String autorizacion) {

        Usuario usuario =
                buscarUsuarioAutenticado(autorizacion);

        if (usuario == null) {
            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED
            ).build();
        }

        usuario.cerrarSesion();
        repository.save(usuario);

        return ResponseEntity.noContent().build();
    }

    private Usuario buscarUsuarioAutenticado(
            String autorizacion) {

        if (autorizacion == null
                || !autorizacion.startsWith("Bearer ")) {
            return null;
        }

        String token = autorizacion.substring(7);

        if (token.length() != 36) {
            return null;
        }

        Usuario usuario = repository
                .findByTokenHash(protegerToken(token))
                .orElse(null);

        if (usuario == null
                || usuario.getSesionExpira() == null
                || !usuario.getSesionExpira()
                        .isAfter(Instant.now())) {

            return null;
        }

        return usuario;
    }

    private Perfil crearPerfil(Usuario usuario) {

        return new Perfil(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getDireccion()
        );
    }

    private String normalizarCorreo(String correo) {

        return correo.trim()
                .toLowerCase(Locale.ROOT);
    }

    private boolean textoValido(String texto) {

        return texto != null
                && !texto.isBlank()
                && texto.trim().length() <= 255;
    }

    private boolean correoValido(String correo) {

        return textoValido(correo)
                && correo.trim().length() <= 254
                && correo.trim().matches(
                        "[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    }

    private boolean claveValida(String clave) {

        return clave != null
                && !clave.isBlank()
                && clave.length() >= 6
                && clave.getBytes(
                        StandardCharsets.UTF_8).length <= 72;
    }

    private String protegerToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}