package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Servicio;
import com.mwd.cementerio.entity.TipoServicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    boolean existsByTipo(TipoServicio tipo);
}
