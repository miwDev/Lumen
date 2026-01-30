package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Cementerio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CementerioRepository extends JpaRepository<Cementerio, Long> {

    boolean existsById(Long id);

    boolean existsByNombreAndAyuntamiento_Id(String nombre, Long ayuntamientoId);

    Page<Cementerio> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    List<Cementerio> findByNombreContainingIgnoreCase(String nombre);

    List<Cementerio> findByAyuntamiento_Id(Long id);

    List<Cementerio> findByAyuntamiento_NombreContainingIgnoreCase(String nombre);

    List<Cementerio> findByAyuntamiento_Localidad_NombreContainingIgnoreCase(String nombre);


}
