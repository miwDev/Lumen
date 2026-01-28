package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProvinciaRepository extends JpaRepository<Provincia, Long> {

    // Para buscar provincias por nombre (ej: "Jaén", "Madrid")
    Optional<Provincia> findByNombreContainingIgnoreCase(String nombre);

    Optional<Provincia> findByLocalidades_Id(Long id);
}