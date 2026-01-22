package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Cementerio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CementerioRepository extends JpaRepository<Cementerio, Long> {

    boolean existsById(Long id);

    boolean existsByNombreAndAyuntamiento_Id(String nombre, Long ayuntamientoId);

    List<Cementerio> findByNombre(String nombre);

    List<Cementerio> findByAyuntamiento_Id(Long id);

    List<Cementerio> findByAyuntamiento_Nombre(String nombre);

    List<Cementerio> findByAyuntamiento_Localidad_Nombre(String nombre);
}
