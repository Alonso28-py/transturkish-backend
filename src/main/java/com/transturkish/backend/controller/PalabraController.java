package com.transturkish.backend.controller;

import com.transturkish.backend.model.Palabra;
import com.transturkish.backend.repository.PalabraRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/palabras")
public class PalabraController {

    private final PalabraRepository repository;

    public PalabraController(PalabraRepository repository) {
        this.repository = repository;
    }

    // Consultar vocabulario
    @GetMapping
    public List<Palabra> obtenerPalabras() {
        return repository.findAll();
    }

    // Crear una palabra
    @PostMapping
    public ResponseEntity<Palabra> crearPalabra(
            @RequestBody Palabra datos) {

        if (!datosValidos(datos)) {
            return ResponseEntity.badRequest().build();
        }

        String turco = datos.getTurco().trim();
        String espanol = datos.getEspanol().trim();

        if (repository.existsByTurcoIgnoreCaseAndEspanolIgnoreCase(
                turco, espanol)) {

            return ResponseEntity.status(
                    HttpStatus.CONFLICT
            ).build();
        }

        Palabra nueva = new Palabra(turco, espanol);

        Palabra guardada = repository.save(nueva);

        return ResponseEntity.status(
                HttpStatus.CREATED
        ).body(guardada);
    }

    // Actualizar una palabra
    @PutMapping("/{id}")
    public ResponseEntity<Palabra> actualizarPalabra(
            @PathVariable Long id,
            @RequestBody Palabra datos) {

        Palabra palabra = repository.findById(id).orElse(null);

        if (palabra == null) {
            return ResponseEntity.notFound().build();
        }

        if (!datosValidos(datos)) {
            return ResponseEntity.badRequest().build();
        }

        String turco = datos.getTurco().trim();
        String espanol = datos.getEspanol().trim();

        if (repository
                .existsByTurcoIgnoreCaseAndEspanolIgnoreCaseAndIdNot(
                        turco, espanol, id)) {

            return ResponseEntity.status(
                    HttpStatus.CONFLICT
            ).build();
        }

        palabra.setTurco(turco);
        palabra.setEspanol(espanol);

        return ResponseEntity.ok(
                repository.save(palabra)
        );
    }

    // Eliminar una palabra
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarPalabra(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // Validar los datos recibidos desde Android
    private boolean datosValidos(Palabra palabra) {

        return palabra != null
                && palabra.getTurco() != null
                && palabra.getEspanol() != null
                && !palabra.getTurco().isBlank()
                && !palabra.getEspanol().isBlank()
                && palabra.getTurco().trim().length() <= 255
                && palabra.getEspanol().trim().length() <= 255;
    }
}