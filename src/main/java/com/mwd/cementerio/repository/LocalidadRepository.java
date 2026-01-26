package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Localidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocalidadRepository extends JpaRepository<Localidad, Long> {

    // Para buscar una localidad concreta
    List<Localidad> findByNombreContainingIgnoreCase(String nombre);

    // Para obtener todas las localidades de una provincia concreta
    List<Localidad> findByProvincia_Id(Long provinciaId);

    List<Localidad> findByProvincia_IdOrderByNombreAsc(Long provinciaId);
}