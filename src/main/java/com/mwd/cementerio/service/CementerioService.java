package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.cementerio.CementerioRequestDTO;
import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CementerioService {

    boolean existsById(Long id);

    boolean existsInAyuntamiento(String nombre, Long id);

    Page<CementerioResponseDTO> findAllPaginated(String search, Pageable pageable);

    List<CementerioResponseDTO> getAll();

    List<CementerioResponseDTO> getByAyuntamientoId(Long id);

    CementerioResponseDTO getById(Long id);

    List<CementerioResponseDTO> findByNombre(String nombre);

    List<CementerioResponseDTO> findByAyuntamientoId(Long id);

    List<CementerioResponseDTO> findByAyuntamientoNombre(String nombre);

    List<CementerioResponseDTO> findByLocalidadNombre(String nombre);

    CementerioResponseDTO create(CementerioRequestDTO cementerioRequestDTO, MultipartFile mapaUrl);

    CementerioResponseDTO update(Long id, CementerioRequestDTO cementerioRequestDTO, MultipartFile mapaUrl);

    void delete(Long id);
}
