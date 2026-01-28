package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.concesion.ConcesionRequestDTO;
import com.mwd.cementerio.dto.concesion.ConcesionResponseDTO;

import java.util.List;

public interface ConcesionService {
    ConcesionResponseDTO getById(Long id);

    List<ConcesionResponseDTO> getByClienteId(Long id);

    ConcesionResponseDTO create(ConcesionRequestDTO dto);

    ConcesionResponseDTO update(Long id, ConcesionRequestDTO dto);

    void delete(Long id);
}