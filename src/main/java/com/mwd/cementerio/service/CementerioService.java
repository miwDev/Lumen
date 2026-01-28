package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.cementerio.CementerioRequestDTO;
import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;

import java.util.List;

public interface CementerioService {

    boolean existsById(Long id);

    boolean existsInAyuntamiento(String nombre, Long id);

    List<CementerioResponseDTO> getByAyuntamientoId(Long id);

    CementerioResponseDTO getById(Long id);

    List<CementerioResponseDTO> findByNombre(String nombre);

    List<CementerioResponseDTO> findByAyuntamientoId(Long id);

    List<CementerioResponseDTO> findByAyuntamientoNombre(String nombre);

    List<CementerioResponseDTO> findByLocalidadNombre(String nombre);

    CementerioResponseDTO create(CementerioRequestDTO cementerioRequestDTO);

    CementerioResponseDTO update(Long id, CementerioRequestDTO cementerioRequestDTO);

    void delete(Long id);
}
