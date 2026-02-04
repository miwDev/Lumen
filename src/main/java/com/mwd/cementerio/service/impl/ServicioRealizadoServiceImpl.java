package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.servicioRealizado.SRealizadoRequestDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoResponseDTO;
import com.mwd.cementerio.entity.Parcela;
import com.mwd.cementerio.entity.ServicioRealizado;
import com.mwd.cementerio.entity.Tarifa;
import com.mwd.cementerio.mapper.ServicioRMapper;
import com.mwd.cementerio.repository.ParcelaRepository;
import com.mwd.cementerio.repository.ServicioRealizadoRepository;
import com.mwd.cementerio.repository.TarifaRepository;
import com.mwd.cementerio.service.ServicioRealizadoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ServicioRealizadoServiceImpl implements ServicioRealizadoService {

    private final ServicioRealizadoRepository servicioRealizadoRepository;
    private final ParcelaRepository parcelaRepository;
    private final TarifaRepository tarifaRepository;
    private final ServicioRMapper servicioRMapper;

    @Override
    public List<SRealizadoResponseDTO> findAll() {
        return servicioRealizadoRepository.findAll().stream()
                .map(servicioRMapper::toDTO)
                .toList();
    }

    @Override
    public List<SRealizadoResponseDTO> findByParcela(Long parcelaId) {
        if (!parcelaRepository.existsById(parcelaId)) {
            throw new EntityNotFoundException("Parcela no encontrada con id: " + parcelaId);
        }
        return servicioRealizadoRepository.findByParcela_IdOrderByFechaRealizacionDesc(parcelaId)
                .stream()
                .map(servicioRMapper::toDTO)
                .toList();
    }

    @Override
    public List<SRealizadoResponseDTO> findPendientesDeFacturar(Long cementerioId) {
        return servicioRealizadoRepository.findByFacturaIsNullAndParcela_Zona_Cementerio_Id(cementerioId)
                .stream()
                .map(servicioRMapper::toDTO)
                .toList();
    }

    @Override
    public SRealizadoResponseDTO create(SRealizadoRequestDTO dto) {
        ServicioRealizado entidad = servicioRMapper.toEntity(dto);

        if (dto.getPrecio() == null) {
            Parcela parcela = parcelaRepository.findById(dto.getParcelaId())
                    .orElseThrow(() -> new EntityNotFoundException("Parcela no encontrada"));

            Long cementerioId = parcela.getZona().getCementerio().getId();
            Integer anio = dto.getFechaRealizacion().getYear();

            Tarifa tarifa = tarifaRepository.findByServicio_IdAndCementerio_IdAndAnio(
                    dto.getServicioId(),
                    cementerioId,
                    anio
            ).orElseThrow(() -> new IllegalArgumentException(
                    "No existe una tarifa definida para este servicio en el cementerio y año (" + anio + ") indicados."
            ));

            entidad.setPrecio(tarifa.getPrecio());
        } else {
            entidad.setPrecio(dto.getPrecio());
        }

        return servicioRMapper.toDTO(servicioRealizadoRepository.save(entidad));
    }

    @Override
    public SRealizadoResponseDTO update(Long id, SRealizadoRequestDTO dto) {
        ServicioRealizado existente = servicioRealizadoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Servicio Realizado no encontrado: " + id));

        if (existente.getFactura() != null) {
            throw new IllegalStateException("No se puede modificar un servicio que ya ha sido facturado.");
        }

        servicioRMapper.updateEntity(dto, existente);

        return servicioRMapper.toDTO(servicioRealizadoRepository.save(existente));
    }

    @Override
    public void delete(Long id) {
        ServicioRealizado existente = servicioRealizadoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Servicio Realizado no encontrado: " + id));

        if (existente.getFactura() != null) {
            throw new IllegalStateException("No se puede eliminar un servicio que ya ha sido facturado.");
        }

        servicioRealizadoRepository.delete(existente);
    }
}