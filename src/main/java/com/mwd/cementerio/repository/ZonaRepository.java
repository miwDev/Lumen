package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Zona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ZonaRepository extends JpaRepository<Zona, Long> {
    Optional<Zona> findByParcelas_Id(Long parcelaId);
}
