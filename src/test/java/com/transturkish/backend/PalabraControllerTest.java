package com.transturkish.backend;

import com.transturkish.backend.controller.PalabraController;
import com.transturkish.backend.model.Palabra;
import com.transturkish.backend.repository.PalabraRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PalabraControllerTest {

    private PalabraRepository repository;
    private PalabraController controller;

    @BeforeEach
    void preparar() {
        repository = mock(PalabraRepository.class);
        controller = new PalabraController(repository);
    }

    @Test
    void obtenerPalabras() {

        Palabra palabra = new Palabra("Su", "Agua");

        when(repository.findAll())
                .thenReturn(List.of(palabra));

        assertEquals(
                1,
                controller.obtenerPalabras().size()
        );
    }

    @Test
    void crearPalabraValida() {

        when(repository.save(any(Palabra.class)))
                .thenAnswer(invocacion ->
                        invocacion.getArgument(0));

        var respuesta = controller.crearPalabra(
                new Palabra("Merhaba", "Hola")
        );

        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("Hola", respuesta.getBody().getEspanol());
    }

    @Test
    void rechazarPalabraVacia() {

        var respuesta = controller.crearPalabra(
                new Palabra("", "Hola")
        );

        assertEquals(400, respuesta.getStatusCode().value());

        verify(repository, never())
                .save(any(Palabra.class));
    }

    @Test
    void rechazarEspaciosVacios() {

        var respuesta = controller.crearPalabra(
                new Palabra("   ", "Hola")
        );

        assertEquals(400, respuesta.getStatusCode().value());
    }

    @Test
    void rechazarTraduccionNula() {

        var respuesta = controller.crearPalabra(
                new Palabra("Su", null)
        );

        assertEquals(400, respuesta.getStatusCode().value());
    }

    @Test
    void rechazarPalabraDemasiadoLarga() {

        var respuesta = controller.crearPalabra(
                new Palabra("a".repeat(256), "Hola")
        );

        assertEquals(400, respuesta.getStatusCode().value());
    }

    @Test
    void rechazarDuplicado() {

        when(repository
                .existsByTurcoIgnoreCaseAndEspanolIgnoreCase(
                        "Su", "Agua"))
                .thenReturn(true);

        var respuesta = controller.crearPalabra(
                new Palabra("Su", "Agua")
        );

        assertEquals(409, respuesta.getStatusCode().value());

        verify(repository, never())
                .save(any(Palabra.class));
    }

    @Test
    void eliminarEspaciosExteriores() {

        when(repository.save(any(Palabra.class)))
                .thenAnswer(invocacion ->
                        invocacion.getArgument(0));

        var respuesta = controller.crearPalabra(
                new Palabra(" Su ", " Agua ")
        );

        assertEquals("Su", respuesta.getBody().getTurco());
        assertEquals("Agua", respuesta.getBody().getEspanol());
    }

    @Test
    void actualizarPalabraExistente() {

        Palabra original = new Palabra("Su", "Agu");

        when(repository.findById(1L))
                .thenReturn(Optional.of(original));

        when(repository.save(any(Palabra.class)))
                .thenAnswer(invocacion ->
                        invocacion.getArgument(0));

        var respuesta = controller.actualizarPalabra(
                1L,
                new Palabra("Su", "Agua")
        );

        assertEquals(200, respuesta.getStatusCode().value());
        assertEquals("Agua", respuesta.getBody().getEspanol());
    }

    @Test
    void actualizarPalabraInexistente() {

        when(repository.findById(1L))
                .thenReturn(Optional.empty());

        var respuesta = controller.actualizarPalabra(
                1L,
                new Palabra("Su", "Agua")
        );

        assertEquals(404, respuesta.getStatusCode().value());
    }

    @Test
    void actualizarConDatosInvalidos() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(
                        new Palabra("Su", "Agua")));

        var respuesta = controller.actualizarPalabra(
                1L,
                new Palabra("", "")
        );

        assertEquals(400, respuesta.getStatusCode().value());

        verify(repository, never())
                .save(any(Palabra.class));
    }

    @Test
    void actualizarGenerandoDuplicado() {

        when(repository.findById(1L))
                .thenReturn(Optional.of(
                        new Palabra("Su", "Agua")));

        when(repository
                .existsByTurcoIgnoreCaseAndEspanolIgnoreCaseAndIdNot(
                        "Ev", "Casa", 1L))
                .thenReturn(true);

        var respuesta = controller.actualizarPalabra(
                1L,
                new Palabra("Ev", "Casa")
        );

        assertEquals(409, respuesta.getStatusCode().value());
    }

    @Test
    void eliminarPalabraExistente() {

        when(repository.existsById(1L))
                .thenReturn(true);

        var respuesta = controller.eliminarPalabra(1L);

        assertEquals(204, respuesta.getStatusCode().value());

        verify(repository).deleteById(1L);
    }

    @Test
    void eliminarPalabraInexistente() {

        when(repository.existsById(1L))
                .thenReturn(false);

        var respuesta = controller.eliminarPalabra(1L);

        assertEquals(404, respuesta.getStatusCode().value());

        verify(repository, never()).deleteById(anyLong());
    }
}