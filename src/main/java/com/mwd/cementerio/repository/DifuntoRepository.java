package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Difunto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DifuntoRepository extends JpaRepository<Difunto, Long> {
}
