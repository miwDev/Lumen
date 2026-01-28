package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Concesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConcesionRepository extends JpaRepository<Concesion, Long> {
    List<Concesion> findByCliente_Id(Long id);
}