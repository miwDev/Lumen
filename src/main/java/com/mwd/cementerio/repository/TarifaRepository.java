package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TarifaRepository extends JpaRepository<Tarifa, Long> {

    boolean existsByServicio_IdAndCementerio_IdAndAnio(Long servicioId, Long cementerioId, Integer anio);

    Optional<Tarifa> findByServicio_IdAndCementerio_IdAndAnio(Long servicioId, Long cementerioId, Integer anio);

    List<Tarifa> findByCementerio_IdAndAnio(Long cementerioId, Integer anio);

    @Query("SELECT t FROM Tarifa t " +
            "JOIN t.cementerio c " +
            "JOIN c.zonas z " +
            "JOIN z.parcelas p " +
            "WHERE p.id = :id AND t.activo = true")
    List<Tarifa> findTarifasByParcelaId(@Param("id") Long id);

    List<Tarifa> findByCementerio_IdAndAnioAndActivoTrue(Long cementerioId, Integer anio);
}