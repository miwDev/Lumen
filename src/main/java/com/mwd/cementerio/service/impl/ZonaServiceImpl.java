package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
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
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
        return zonaRepository.findDistinctByParcelas_Difuntos_NombreIgnoreCaseAndParcelas_Difuntos_ApellidosIgnoreCase(nombre, apellidos)
                .stream()
                .map(zonaMapper::toResponseDTO)
                .toList();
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

    @Transactional
    @Override
    public ZonaResponseDTO update(Long id, ZonaRequestDTO zonaRequestDTO) {
        Zona zonaEnt = zonaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada con ID: " + id));
        zonaMapper.updateZonaFromDTO(zonaRequestDTO, zonaEnt);
        return zonaMapper.toResponseDTO(zonaRepository.save(zonaEnt));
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
