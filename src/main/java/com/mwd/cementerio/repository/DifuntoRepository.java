package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Difunto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DifuntoRepository extends JpaRepository<Difunto, Long> {

    // Métodos existentes que ya tenías...
    boolean existsByNombreAndApellidosAndParcela_Id(String nombre, String apellidos, Long pId);

    Optional<Difunto> findByNombre(String nombre);

    Optional<Difunto> findByNombreContainingIgnoreCaseOrApellidosContainingIgnoreCase(String nombre, String apellidos);

    List<Difunto> findByNacimientoYear(int year);

    List<Difunto> findByDefuncionYear(int year);

    List<Difunto> findByFechaEntierro(LocalDate fecha);

    List<Difunto> findByParcela_Id(Long id);

    List<Difunto> findByParcela_Concesion_Id(Long id);


    @Query("SELECT MONTH(d.fechaEntierro), COUNT(d) " +
            "FROM Difunto d " +
            "WHERE d.fechaEntierro >= :fechaInicio " +
            "GROUP BY MONTH(d.fechaEntierro) " +
            "ORDER BY MONTH(d.fechaEntierro)")
    List<Object[]> countEntierrosPorMesDesde(@Param("fechaInicio") LocalDate fechaInicio);

    @Query("SELECT d.defuncionYear, COUNT(d) " +
            "FROM Difunto d " +
            "GROUP BY d.defuncionYear " +
            "ORDER BY d.defuncionYear ASC")
    List<Object[]> countDifuntosPorAnio();
}