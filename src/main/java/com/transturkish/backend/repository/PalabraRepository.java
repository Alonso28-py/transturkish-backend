package com.transturkish.backend.repository;

import com.transturkish.backend.model.Palabra;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PalabraRepository
        extends JpaRepository<Palabra, Long> {

    boolean existsByTurcoIgnoreCaseAndEspanolIgnoreCase(
            String turco,
            String espanol
    );

    boolean existsByTurcoIgnoreCaseAndEspanolIgnoreCaseAndIdNot(
            String turco,
            String espanol,
            Long id
    );
}