package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.servicioRealizado.SRealizadoRequestDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoResponseDTO;
import com.mwd.cementerio.entity.EstadoServicio;

import java.time.LocalDate;
import java.util.List;

public interface ServicioRealizadoService {

    List<SRealizadoResponseDTO> findAll();

    List<SRealizadoResponseDTO> findByParcela(Long parcelaId);

    List<SRealizadoResponseDTO> findPendientesDeFacturar(Long cementerioId);

    List<SRealizadoResponseDTO> findSolicitadoByAytoId(Long id, EstadoServicio estado);

    SRealizadoResponseDTO create(SRealizadoRequestDTO dto);

    SRealizadoResponseDTO update(Long id, SRealizadoRequestDTO dto);

    void ejecutarTraslado(Long servicioId);

    void finalizarServicio(Long id, LocalDate fechaReal);

    void delete(Long id);
}