package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.tarifa.TarifaRequestDTO;
import com.mwd.cementerio.dto.tarifa.TarifaResponseDTO;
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

import java.util.List;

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
    public void delete(Long id) {
        if (!tarifaRepository.existsById(id)) {
            throw new EntityNotFoundException("Tarifa no encontrada con id: " + id);
        }
        tarifaRepository.deleteById(id);
    }
}