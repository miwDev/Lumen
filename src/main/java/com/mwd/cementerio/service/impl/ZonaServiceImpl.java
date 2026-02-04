package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.zona.ZonaRequestDTO;
import com.mwd.cementerio.dto.zona.ZonaResponseDTO;
import com.mwd.cementerio.entity.Cementerio;
import com.mwd.cementerio.entity.Zona;
import com.mwd.cementerio.mapper.ZonaMapper;
import com.mwd.cementerio.repository.CementerioRepository;
import com.mwd.cementerio.repository.ZonaRepository;
import com.mwd.cementerio.service.ZonaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ZonaServiceImpl implements ZonaService {

    private final ZonaRepository zonaRepository;
    private final CementerioRepository cementerioRepository;
    private final ZonaMapper zonaMapper;


    @Override
    public boolean existsById(Long id) {
        return zonaRepository.existsById(id);
    }

    @Override
    public boolean existsInCementerio(String nombre, Long id) {
        return zonaRepository.existsByNombreAndCementerioId(nombre, id);
    }

    @Override
    public ZonaResponseDTO getById(Long id) {
        return zonaRepository.findById(id)
                .map(zonaMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada por Id: " + id));
    }

    @Override
    public ZonaResponseDTO findZonaByParcelaId(Long id) {
        return zonaRepository.findByParcelas_Id(id)
                .map(zonaMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada"));
    }

    @Override
    public List<ZonaResponseDTO> getZonasByCementerioId(Long id) {
        return zonaRepository.findByCementerio_Id(id).stream()
                .map(zonaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<ZonaResponseDTO> getZonaByNombreDifunto(String nombre, String apellidos) {
        return zonaRepository.findDistinctByParcelas_Difuntos_NombreContainingIgnoreCaseAndParcelas_Difuntos_ApellidosContainingIgnoreCase(nombre, apellidos)
                .stream()
                .map(zonaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public ZonaResponseDTO getZonaByConcesionId(Long id) {
        return zonaRepository.findZonaByConcesionId(id)
                .map(zonaMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada"));
    }

    @Transactional
    @Override
    public ZonaResponseDTO create(ZonaRequestDTO zonaRequestDTO) {
        if (this.existsInCementerio(zonaRequestDTO.getNombre(), zonaRequestDTO.getCementerioId())) {
            throw new IllegalArgumentException("Zona ya existente para este Cementerio");
        } else {
            Zona zonaEnt = zonaMapper.toEntity(zonaRequestDTO);

            Cementerio cemEnt = cementerioRepository.findById(zonaRequestDTO.getCementerioId())
                    .orElseThrow(() -> new EntityNotFoundException("Cementerio no encontrado con ID: " + zonaRequestDTO.getCementerioId()));

            zonaEnt.setCementerio(cemEnt);

            return zonaMapper.toResponseDTO(zonaRepository.save(zonaEnt));
        }
    }

    @Override
    @Transactional
    public ZonaResponseDTO update(Long id, ZonaRequestDTO dto) {
        Zona zona = zonaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada: " + id));

        zonaMapper.updateZonaFromDTO(dto, zona);

        if (dto.getCementerioId() != null) {
            Cementerio cementerio = cementerioRepository.findById(dto.getCementerioId())
                    .orElseThrow(() -> new EntityNotFoundException("Cementerio no encontrado"));
            zona.setCementerio(cementerio);
        }

        return zonaMapper.toResponseDTO(zonaRepository.save(zona));
    }

    @Override
    public void delete(Long id) {
        if (!this.existsById(id)) {
            throw new IllegalArgumentException("Zona no existente para la id: " + id);
        } else {
            zonaRepository.deleteById(id);
        }
    }
}
