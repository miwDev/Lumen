package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.tarifa.TarifaRequestDTO;
import com.mwd.cementerio.dto.tarifa.TarifaResponseDTO;

import java.util.List;

public interface TarifaService {

    List<TarifaResponseDTO> findAll();

    List<TarifaResponseDTO> findVigentes(Long cementerioId, Integer anio);

    List<TarifaResponseDTO> findVigentesByParcelaId(Long id);

    TarifaResponseDTO create(TarifaRequestDTO dto);

    TarifaResponseDTO update(Long id, TarifaRequestDTO dto);

    void delete(Long id);
}