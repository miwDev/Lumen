package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Cementerio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CementerioRepository extends JpaRepository<Cementerio, Long> {
    List<Cementerio> findByAyuntamiento_Id(Long id);
}
