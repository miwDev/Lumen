package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.concesion.ConcesionRequestDTO;
import com.mwd.cementerio.dto.concesion.ConcesionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ConcesionService {

    Page<ConcesionResponseDTO> findAllPaginated(Long aytoId, Pageable pageable);

    ConcesionResponseDTO getById(Long id);

    List<ConcesionResponseDTO> getByClienteId(Long id);

    ConcesionResponseDTO create(ConcesionRequestDTO dto);

    ConcesionResponseDTO update(Long id, ConcesionRequestDTO dto);

    void delete(Long id);
}