package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.tarifa.EstadoServicioConfigDTO;
import com.mwd.cementerio.dto.tarifa.TarifaRequestDTO;
import com.mwd.cementerio.dto.tarifa.TarifaResponseDTO;
import com.mwd.cementerio.entity.Cementerio;
import com.mwd.cementerio.entity.Servicio;
import com.mwd.cementerio.entity.Tarifa;
import com.mwd.cementerio.mapper.TarifaMapper;
import com.mwd.cementerio.repository.CementerioRepository;
import com.mwd.cementerio.repository.ServicioRepository;
import com.mwd.cementerio.repository.TarifaRepository;
import com.mwd.cementerio.service.TarifaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class TarifaServiceImpl implements TarifaService {

    private final TarifaRepository tarifaRepository;
    private final TarifaMapper tarifaMapper;

    private final ServicioRepository servicioRepository;
    private final CementerioRepository cementerioRepository;

    @Override
    public List<TarifaResponseDTO> findAll() {
        return tarifaRepository.findAll().stream()
                .map(tarifaMapper::toDTO)
                .toList();
    }

    @Override
    public List<TarifaResponseDTO> findVigentes(Long cementerioId, Integer anio) {
        return tarifaRepository.findByCementerio_IdAndAnio(cementerioId, anio).stream()
                .map(tarifaMapper::toDTO)
                .toList();
    }

    @Override
    public List<TarifaResponseDTO> findVigentesByParcelaId(Long id) {
        return tarifaRepository.findTarifasByParcelaId(id).stream()
                .map(tarifaMapper::toDTO)
                .toList();
    }

    @Override
    public TarifaResponseDTO create(TarifaRequestDTO dto) {
        if (!servicioRepository.existsById(dto.getServicioId())) {
            throw new EntityNotFoundException("Servicio no encontrado con id: " + dto.getServicioId());
        }
        if (!cementerioRepository.existsById(dto.getCementerioId())) {
            throw new EntityNotFoundException("Cementerio no encontrado con id: " + dto.getCementerioId());
        }

        if (tarifaRepository.existsByServicio_IdAndCementerio_IdAndAnio(
                dto.getServicioId(), dto.getCementerioId(), dto.getAnio())) {
            throw new IllegalArgumentException(
                    "Ya existe una tarifa definida para este servicio en el cementerio y año indicados.");
        }

        Tarifa tarifa = tarifaMapper.toEntity(dto);
        tarifa.setActivo(true);

        return tarifaMapper.toDTO(tarifaRepository.save(tarifa));
    }

    @Override
    public TarifaResponseDTO update(Long id, TarifaRequestDTO dto) {
        Tarifa tarifa = tarifaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarifa no encontrada con id: " + id));

        boolean cambioClaves = !tarifa.getAnio().equals(dto.getAnio()) ||
                !tarifa.getServicio().getId().equals(dto.getServicioId());

        if (cambioClaves && tarifaRepository.existsByServicio_IdAndCementerio_IdAndAnio(
                dto.getServicioId(), dto.getCementerioId(), dto.getAnio())) {
            throw new IllegalArgumentException("Ya existe otra tarifa con esa combinación de servicio y año.");
        }

        tarifaMapper.updateEntity(dto, tarifa);
        return tarifaMapper.toDTO(tarifaRepository.save(tarifa));
    }

    @Override
    public List<EstadoServicioConfigDTO> obtenerMapaServicios(Long cementerioId, Integer anio) {
        List<Servicio> todosLosServicios = servicioRepository.findAll();

        List<Tarifa> tarifasExistentes = tarifaRepository.findByCementerio_IdAndAnio(cementerioId, anio);

        return todosLosServicios.stream().map(servicio -> {
            Optional<Tarifa> tarifaOpt = tarifasExistentes.stream()
                    .filter(t -> t.getServicio().getId().equals(servicio.getId()))
                    .findFirst();

            return EstadoServicioConfigDTO.builder()
                    .servicioId(servicio.getId())
                    .servicioNombre(servicio.getTipo().name())
                    .servicioTipo(servicio.getTipo())
                    .precio(tarifaOpt.map(Tarifa::getPrecio).orElse(BigDecimal.ZERO))
                    .habilitado(tarifaOpt.isPresent())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void actualizarMasivo(Long cementerioId, Integer anio, List<EstadoServicioConfigDTO> configs) {
        Cementerio cementerio = cementerioRepository.findById(cementerioId)
                .orElseThrow(() -> new EntityNotFoundException("Cementerio no encontrado"));

        for (EstadoServicioConfigDTO config : configs) {
            Optional<Tarifa> tarifaExistente = tarifaRepository
                    .findByServicio_IdAndCementerio_IdAndAnio(config.getServicioId(), cementerioId, anio);

            if (config.isHabilitado()) {
                Tarifa tarifa = tarifaExistente.orElseGet(() -> {
                    Servicio s = servicioRepository.findById(config.getServicioId()).orElseThrow();
                    return Tarifa.builder()
                            .servicio(s)
                            .cementerio(cementerio)
                            .anio(anio)
                            .build();
                });
                tarifa.setPrecio(config.getPrecio());
                tarifaRepository.save(tarifa);
            } else {
                tarifaExistente.ifPresent(tarifaRepository::delete);
            }
        }
    }

    @Override
    public void delete(Long id) {
        if (!tarifaRepository.existsById(id)) {
            throw new EntityNotFoundException("Tarifa no encontrada con id: " + id);
        }
        tarifaRepository.deleteById(id);
    }
}