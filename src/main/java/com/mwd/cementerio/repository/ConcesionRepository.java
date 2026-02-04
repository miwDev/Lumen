package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Concesion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConcesionRepository extends JpaRepository<Concesion, Long> {
    List<Concesion> findByCliente_Id(Long id);


    @Query(value = "SELECT DISTINCT c FROM Concesion c " +
            "JOIN c.parcelas p " +
            "JOIN p.zona z " +
            "JOIN z.cementerio cem " +
            "JOIN cem.ayuntamiento a " +
            "WHERE a.id = :ayuntamientoId",
            countQuery = "SELECT COUNT(DISTINCT c) FROM Concesion c " +
                    "JOIN c.parcelas p " +
                    "JOIN p.zona z " +
                    "JOIN z.cementerio cem " +
                    "JOIN cem.ayuntamiento a " +
                    "WHERE a.id = :ayuntamientoId")
    Page<Concesion> findAllByAyuntamientoId(@Param("ayuntamientoId") Long ayuntamientoId, Pageable pageable);

}