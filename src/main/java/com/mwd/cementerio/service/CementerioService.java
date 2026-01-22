package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.cementerio.CementerioRequestDTO;
import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.entity.Cementerio;
import jakarta.transaction.Transactional;

import java.util.List;

public interface CementerioService {

    boolean existsById(Long id);

    boolean existsByNombreAndAytoId(String nombre, Long id);

    List<CementerioResponseDTO> getByAyuntamientoId(Long id);

    CementerioResponseDTO getById(Long id);

    List<CementerioResponseDTO> findByNombre(String nombre);

    List<CementerioResponseDTO> findByAyuntamientoId(Long id);

    List<CementerioResponseDTO> findByAyuntamientoNombre(String nombre);

    List<CementerioResponseDTO> findByLocalidadNombre(String nombre);

    CementerioResponseDTO save(CementerioRequestDTO cementerioRequestDTO);

    CementerioResponseDTO update(Long id, CementerioRequestDTO cementerioRequestDTO);

    void delete(Long id);
}
