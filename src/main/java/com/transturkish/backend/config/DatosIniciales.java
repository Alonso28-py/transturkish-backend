package com.transturkish.backend.config;

import com.transturkish.backend.model.Palabra;
import com.transturkish.backend.repository.PalabraRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;

@Configuration
@Profile("railway")
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarVocabulario(PalabraRepository repo) {

        return args -> {

            if (repo.count() == 0) {

                repo.saveAll(List.of(
                        new Palabra("Merhaba", "Hola"),
                        new Palabra("Su", "Agua"),
                        new Palabra("Kedi", "Gato"),
                        new Palabra("Köpek", "Perro"),
                        new Palabra("Ev", "Casa"),
                        new Palabra("Elma", "Manzana"),
                        new Palabra("Kitap", "Libro"),
                        new Palabra("Ekmek", "Pan"),
                        new Palabra("Süt", "Leche"),
                        new Palabra("Okul", "Escuela")
                ));
            }
        };
    }
}