package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.servicioRealizado.SRealizadoRequestDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoResponseDTO;

import java.util.List;

public interface ServicioRealizadoService {

    List<SRealizadoResponseDTO> findAll();

    List<SRealizadoResponseDTO> findByParcela(Long parcelaId);

    List<SRealizadoResponseDTO> findPendientesDeFacturar(Long cementerioId);

    SRealizadoResponseDTO create(SRealizadoRequestDTO dto);

    SRealizadoResponseDTO update(Long id, SRealizadoRequestDTO dto);

    void ejecutarTraslado(Long servicioId);

    void delete(Long id);
}