package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Facturacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacturacionRepository extends JpaRepository<Facturacion, Long> {

    @Query("SELECT DISTINCT f FROM Facturacion f " +
            "JOIN f.pago p " +
            "JOIN p.concesion c " +
            "JOIN c.parcelas pa " +
            "JOIN pa.zona z " +
            "JOIN z.cementerio ce " +
            "JOIN ce.ayuntamiento a " +
            "WHERE a.id = :aytoId " +
            "AND (:search IS NULL OR :search = '' OR " +
            "LOWER(f.nombre) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(f.apellido) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(f.dni) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(f.numeroFactura) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Facturacion> findByAyuntamientoId(
            @Param("aytoId") Long aytoId,
            @Param("search") String search,
            Pageable pageable
    );

    List<Facturacion> findByCliente_Id(Long id);

    Optional<Facturacion> findByNumeroFactura(String numeroFactura);

    List<Facturacion> findByDniContaining(String dni);

    List<Facturacion> findByPagadaFalse();

    List<Facturacion> findByFechaEmisionBetween(LocalDateTime start, LocalDateTime end);
}