package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.servicio.ServicioRequestDTO;
import com.mwd.cementerio.dto.servicio.ServicioResponseDTO;
import com.mwd.cementerio.entity.Servicio;
import com.mwd.cementerio.mapper.ServicioMapper;
import com.mwd.cementerio.repository.ServicioRepository;
import com.mwd.cementerio.service.ServicioService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ServicioServiceImpl implements ServicioService {

    private final ServicioRepository servicioRepository;
    private final ServicioMapper servicioMapper;

    @Override
    public List<ServicioResponseDTO> findAll() {
        return servicioRepository.findAll().stream()
                .map(servicioMapper::toDTO)
                .toList();
    }

    public List<String> getTiposDeServicioDisponibles() {
        return java.util.Arrays.stream(com.mwd.cementerio.entity.TipoServicio.values())
                .map(Enum::name)
                .toList();
    }

    @Override
    public ServicioResponseDTO create(ServicioRequestDTO dto) {
        if (servicioRepository.existsByTipo(dto.getTipo())) {
            throw new IllegalArgumentException("Ya existe un servicio registrado del tipo: " + dto.getTipo());
        }

        Servicio servicioEntity = servicioMapper.toEntity(dto);
        return servicioMapper.toDTO(servicioRepository.save(servicioEntity));
    }

    @Override
    public ServicioResponseDTO update(Long id, ServicioRequestDTO dto) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Servicio no encontrado con id: " + id));

        if (!servicio.getTipo().equals(dto.getTipo()) && servicioRepository.existsByTipo(dto.getTipo())) {
            throw new IllegalArgumentException("Ya existe otro servicio con el tipo: " + dto.getTipo());
        }

        servicioMapper.updateEntity(dto, servicio);
        return servicioMapper.toDTO(servicioRepository.save(servicio));
    }

    @Override
    public void delete(Long id) {
        if (!servicioRepository.existsById(id)) {
            throw new EntityNotFoundException("Servicio no encontrado con id: " + id);
        }
        try {
            servicioRepository.deleteById(id);
        } catch (Exception e) {
            throw new IllegalStateException("No se puede eliminar el servicio porque tiene tarifas o historicos asociados.");
        }
    }
}