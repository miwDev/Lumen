package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Zona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ZonaRepository extends JpaRepository<Zona, Long> {

    boolean existsById(Long idd);

    boolean existsByNombreAndCementerioId(String nombre, Long idCementerio);

    Optional<Zona> findByParcelas_Id(Long parcelaId);

    List<Zona> findByCementerio_Id(Long id);

    @Query("SELECT z FROM Zona z JOIN z.parcelas p JOIN p.concesion c WHERE c.id = :concesionId")
    Optional<Zona> findZonaByConcesionId(@Param("concesionId") Long concesionId);

    List<Zona> findDistinctByParcelas_Difuntos_NombreContainingIgnoreCaseAndParcelas_Difuntos_ApellidosContainingIgnoreCase(String nombre, String apellidos);
}
