package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Parcela;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParcelaRepository extends JpaRepository<Parcela, Long> {

    // Métodos existentes que ya tenías...
    boolean existsByIdAndConcesion_Id(Long id1, Long id2);

    List<Parcela> findByCoordenadaXAndCoordenadaY(Double x, Double y);

    Optional<Parcela> findByDifuntos_Id(Long id);

    List<Parcela> findByDifuntos_NombreIgnoreCaseAndDifuntos_ApellidosIgnoreCase(String nombre, String apellidos);

    List<Parcela> findByZona_Id(Long id);

    List<Parcela> findByZona_Cementerio_Id(Long id);

    List<Parcela> findByConcesion_Id(Long id);

    List<Parcela> findByConcesion_Cliente_Id(Long id);

    @Query("SELECT p FROM Parcela p " +
            "JOIN p.difuntos d " +
            "JOIN p.zona z " +
            "WHERE LOWER(d.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) " +
            "AND LOWER(d.apellidos) LIKE LOWER(CONCAT('%', :apellidos, '%')) " +
            "AND z.cementerio.id = :cementerioId")
    List<Parcela> findByDifuntoInCementerio(@Param("nombre") String nombre, @Param("apellidos") String apellidos, @Param("cementerioId") Long cementerioId);


    long countByConcesionIsNotNull();
}