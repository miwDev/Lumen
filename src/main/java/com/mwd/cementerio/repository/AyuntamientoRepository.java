package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Ayuntamiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AyuntamientoRepository extends JpaRepository<Ayuntamiento, Long> {
    Optional<Ayuntamiento> findByNombre(String nombre);
    //List<Ayuntamiento> findByLocalidad(String localidad);
    //List<Ayuntamiento> findByProvincia(String provincia);
}
