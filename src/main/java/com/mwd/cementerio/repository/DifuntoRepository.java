package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Difunto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DifuntoRepository extends JpaRepository<Difunto, Long> {

    boolean existsByNombreAndApellidosAndParcela_Id(String nombre, String apellidos, Long pId);

    Optional<Difunto> findByNombre(String nombre);

    Optional<Difunto> findByNombreContainingIgnoreCaseOrApellidosContainingIgnoreCase(String nombre, String apellidos);

    List<Difunto> findByNacimientoYear(int year);

    List<Difunto> findByDefuncionYear(int year);

    List<Difunto> findByFechaEntierro(LocalDate fecha);

    List<Difunto> findByParcela_Id(Long id);

}
