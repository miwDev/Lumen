package com.mwd.cementerio.service;

import com.mwd.cementerio.entity.Parcela;

import java.util.List;
import java.util.Optional;

public interface ParcelaService {

    Optional<Parcela> findByDifuntoId(Long id);

    List<Parcela> findByDifuntoNombre(String nombre); // Contains nombre

    List<Parcela> findByDifuntoApellidos(String apellidos); // Contains Apellido
}
