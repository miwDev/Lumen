package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;

import java.util.Optional;

public interface AyuntamientoService {
    AyuntamientoResponseDTO registerAyuntamiento(AyuntamientoRequestDTO aytoRequest);

    AyuntamientoResponseDTO FindByNombre(String nombre);
}
