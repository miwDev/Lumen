package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long>{
}
