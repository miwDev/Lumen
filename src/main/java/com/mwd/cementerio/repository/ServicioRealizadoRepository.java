package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.EstadoServicio;
import com.mwd.cementerio.entity.Facturacion;
import com.mwd.cementerio.entity.ServicioRealizado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServicioRealizadoRepository extends JpaRepository<ServicioRealizado, Long> {

    List<ServicioRealizado> findByParcela_IdOrderByFechaRealizacionDesc(Long parcelaId);

    List<ServicioRealizado> findByFacturaIsNullAndParcela_Zona_Cementerio_Id(Long cementerioId);

    @Query("SELECT s FROM ServicioRealizado s " +
            "WHERE s.parcela.zona.cementerio.ayuntamiento.id = :aytoId " +
            "AND s.estado = :estado")
    List<ServicioRealizado> findSolicitudesPorAyuntamiento(
            @Param("aytoId") Long aytoId,
            @Param("estado") EstadoServicio estado
    );

    List<ServicioRealizado> findByFacturaIsNull();

    List<ServicioRealizado> findByFactura(Facturacion factura);
}