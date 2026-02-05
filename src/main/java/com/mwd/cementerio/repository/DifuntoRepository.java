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

    boolean existsByNombreAndApellidosAndParcela_Id(String nombre, String apellidos, Long pId);

    Optional<Difunto> findByNombre(String nombre);

    Optional<Difunto> findByNombreContainingIgnoreCaseOrApellidosContainingIgnoreCase(String nombre, String apellidos);

    // Usamos @Query para extraer el año del LocalDate fechaNacimiento
    @Query("SELECT d FROM Difunto d WHERE YEAR(d.fechaNacimiento) = :year")
    List<Difunto> findByNacimientoYear(@Param("year") int year);

    // Usamos @Query para extraer el año del LocalDate fechaDefuncion
    @Query("SELECT d FROM Difunto d WHERE YEAR(d.fechaDefuncion) = :year")
    List<Difunto> findByDefuncionYear(@Param("year") int year);

    List<Difunto> findByFechaEntierro(LocalDate fecha);

    List<Difunto> findByParcelaIdAndFechaEntierroNotNull(Long id);

    List<Difunto> findByParcelaIdAndFechaEntierroIsNull(Long id);

    List<Difunto> findByParcela_Concesion_Id(Long id);

    @Query("SELECT MONTH(d.fechaEntierro), COUNT(d) " +
            "FROM Difunto d " +
            "WHERE d.fechaEntierro >= :fechaInicio " +
            "GROUP BY MONTH(d.fechaEntierro) " +
            "ORDER BY MONTH(d.fechaEntierro)")
    List<Object[]> countEntierrosPorMesDesde(@Param("fechaInicio") LocalDate fechaInicio);

    // Corregido para usar YEAR() sobre el campo fechaDefuncion
    @Query("SELECT YEAR(d.fechaDefuncion), COUNT(d) " +
            "FROM Difunto d " +
            "GROUP BY YEAR(d.fechaDefuncion) " +
            "ORDER BY YEAR(d.fechaDefuncion) ASC")
    List<Object[]> countDifuntosPorAnio();
}