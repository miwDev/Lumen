package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.facturacion.FacturacionRequestDTO;
import com.mwd.cementerio.dto.facturacion.FacturacionResponseDTO;
import com.mwd.cementerio.entity.Cliente;
import com.mwd.cementerio.entity.Facturacion;
import com.mwd.cementerio.mapper.FacturacionMapper;
import com.mwd.cementerio.repository.ClienteRepository;
import com.mwd.cementerio.repository.FacturacionRepository;
import com.mwd.cementerio.service.FacturacionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FacturacionServiceImpl implements FacturacionService {

    private final FacturacionRepository facturacionRepository;
    private final ClienteRepository clienteRepository;
    private final FacturacionMapper facturacionMapper;

    @Override
    public Page<FacturacionResponseDTO> findByAyuntamiento(Long aytoId, String search, Pageable pageable) {
        return facturacionRepository.findByAyuntamientoId(aytoId, search, pageable)
                .map(facturacionMapper::toResponseDTO);
    }

    @Override
    public FacturacionResponseDTO getById(Long id) {
        return facturacionRepository.findById(id)
                .map(facturacionMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Factura no encontrada: " + id));
    }

    @Override
    @Transactional
    public FacturacionResponseDTO create(FacturacionRequestDTO dto) {
        Facturacion entity = facturacionMapper.toEntity(dto);

        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + dto.getClienteId()));
            entity.setCliente(cliente);
        }

        return facturacionMapper.toResponseDTO(facturacionRepository.save(entity));
    }

    @Override
    @Transactional
    public FacturacionResponseDTO update(Long id, FacturacionRequestDTO dto) {
        Facturacion entity = facturacionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Factura no encontrada: " + id));

        facturacionMapper.updateFacturacionFromDTO(dto, entity);

        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + dto.getClienteId()));
            entity.setCliente(cliente);
        }

        return facturacionMapper.toResponseDTO(facturacionRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!facturacionRepository.existsById(id)) {
            throw new EntityNotFoundException("Factura no encontrada con id: " + id);
        }
        facturacionRepository.deleteById(id);
    }


    @Override
    public List<FacturacionResponseDTO> getByClienteId(Long id) {
        return facturacionRepository.findByCliente_Id(id).stream()
                .map(facturacionMapper::toResponseDTO)
                .toList();
    }

    @Override
    public FacturacionResponseDTO getByNumeroFactura(String numeroFactura) {
        return facturacionRepository.findByNumeroFactura(numeroFactura)
                .map(facturacionMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Factura no encontrada con número: " + numeroFactura));
    }

    @Override
    public List<FacturacionResponseDTO> searchByDni(String dni) {
        return facturacionRepository.findByDniContaining(dni).stream()
                .map(facturacionMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<FacturacionResponseDTO> getImpagadas() {
        return facturacionRepository.findByPagadaFalse().stream()
                .map(facturacionMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<FacturacionResponseDTO> getByFechaEmision(LocalDate fecha) {
        LocalDateTime start = fecha.atStartOfDay();
        LocalDateTime end = fecha.atTime(LocalTime.MAX);
        return facturacionRepository.findByFechaEmisionBetween(start, end).stream()
                .map(facturacionMapper::toResponseDTO)
                .toList();
    }
}