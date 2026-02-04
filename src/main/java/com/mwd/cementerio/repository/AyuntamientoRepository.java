package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Ayuntamiento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The interface Ayuntamiento repository.
 */
@Repository
public interface AyuntamientoRepository extends JpaRepository<Ayuntamiento, Long> {


    boolean existsByEmail(String email);

    /**
     * Find by nombre optional.
     *
     * @param nombre the nombre
     * @return the optional
     */
    Page<Ayuntamiento> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    /**
     * Find by nombre optional.
     *
     * @param nombre the nombre
     * @return the optional
     */
    List<Ayuntamiento> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Find by localidad nombre list.
     *
     * @param nombreLoc the nombre loc
     * @return the list
     */
    List<Ayuntamiento> findByLocalidad_NombreContainingIgnoreCase(String nombreLoc);

    /**
     * Find by provincia nombre list.
     *
     * @param nombreProv the nombre prov
     * @return the list
     */
    List<Ayuntamiento> findByLocalidad_Provincia_NombreContainingIgnoreCase(String nombreProv);

    /**
     * Find by cementerios id optional.
     *
     * @param id the id
     * @return the optional
     */
    Optional<Ayuntamiento> findByCementerios_Id(Long id);

    /**
     * Find by cementerios nombre optional.
     *
     * @param nombreCementerio the nombre cementerio
     * @return the optional
     */
    Optional<Ayuntamiento> findByCementerios_NombreContainingIgnoreCase(String nombreCementerio);
}
