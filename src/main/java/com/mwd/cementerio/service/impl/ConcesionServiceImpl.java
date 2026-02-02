package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.concesion.ConcesionRequestDTO;
import com.mwd.cementerio.dto.concesion.ConcesionResponseDTO;
import com.mwd.cementerio.entity.Cliente;
import com.mwd.cementerio.entity.Concesion;
import com.mwd.cementerio.mapper.ConcesionMapper;
import com.mwd.cementerio.repository.ClienteRepository;
import com.mwd.cementerio.repository.ConcesionRepository;
import com.mwd.cementerio.service.ConcesionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConcesionServiceImpl implements ConcesionService {

    private final ConcesionRepository concesionRepository;
    private final ClienteRepository clienteRepository;
    private final ConcesionMapper concesionMapper;

    @Override
    public Page<ConcesionResponseDTO> findAllPaginated(Long aytoId, Pageable pageable) {
        Page<Concesion> concesionesPaged = concesionRepository.findAllByAyuntamientoId(aytoId, pageable);
        return concesionesPaged.map(concesionMapper::toResponseDTO);
    }

    @Override
    public ConcesionResponseDTO getById(Long id) {
        return concesionRepository.findById(id)
                .map(concesionMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Concesión no encontrada: " + id));
    }

    @Override
    public List<ConcesionResponseDTO> getByClienteId(Long id) {
        return concesionRepository.findByCliente_Id(id).stream()
                .map(concesionMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public ConcesionResponseDTO create(ConcesionRequestDTO dto) {
        Concesion entity = concesionMapper.toEntity(dto);

        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + dto.getClienteId()));
            entity.setCliente(cliente);
        }

        return concesionMapper.toResponseDTO(concesionRepository.save(entity));
    }

    @Override
    @Transactional
    public ConcesionResponseDTO update(Long id, ConcesionRequestDTO dto) {
        Concesion entity = concesionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Concesión no encontrada: " + id));

        concesionMapper.updateConcesionFromDTO(dto, entity);

        if (dto.getClienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + dto.getClienteId()));
            entity.setCliente(cliente);
        }

        return concesionMapper.toResponseDTO(concesionRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!concesionRepository.existsById(id)) {
            throw new EntityNotFoundException("Concesión no encontrada con id: " + id);
        }
        concesionRepository.deleteById(id);
    }
}