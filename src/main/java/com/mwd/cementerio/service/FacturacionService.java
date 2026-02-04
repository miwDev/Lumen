package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.facturacion.FacturacionRequestDTO;
import com.mwd.cementerio.dto.facturacion.FacturacionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface FacturacionService {

    Page<FacturacionResponseDTO> findByAyuntamiento(Long aytoId, String search, Pageable pageable);

    FacturacionResponseDTO getById(Long id);

    List<FacturacionResponseDTO> getByClienteId(Long id);

    FacturacionResponseDTO getByNumeroFactura(String numeroFactura);

    List<FacturacionResponseDTO> searchByDni(String dni); // Búsqueda rápida solo por DNI (sin ayto)

    List<FacturacionResponseDTO> getImpagadas();

    List<FacturacionResponseDTO> getByFechaEmision(LocalDate fecha);

    FacturacionResponseDTO create(FacturacionRequestDTO dto);

    FacturacionResponseDTO update(Long id, FacturacionRequestDTO dto);

    void delete(Long id);
}