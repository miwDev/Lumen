package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.cementerio.CementerioRequestDTO;
import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.entity.Cementerio;
import com.mwd.cementerio.mapper.CementerioMapper;
import com.mwd.cementerio.repository.AyuntamientoRepository;
import com.mwd.cementerio.repository.CementerioRepository;
import com.mwd.cementerio.service.AyuntamientoService;
import com.mwd.cementerio.service.CementerioService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CementerioServiceImpl implements CementerioService {

    private final AyuntamientoService ayuntamientoService;
    private final AyuntamientoRepository ayuntamientoRepository;
    private final CementerioRepository cementerioRepository;
    private final CementerioMapper cementerioMapper;

    // @GET

    @Override
    public boolean existsById(Long id) {
        return cementerioRepository.existsById(id);
    }

    @Override
    public boolean existsByNombreAndAytoId(String nombre, Long id) {
        return cementerioRepository.existsByNombreAndAyuntamiento_Id(nombre, id);
    }

    @Override
    public List<CementerioResponseDTO> getByAyuntamientoId(Long id) {
        return cementerioRepository.findByAyuntamiento_Id(id).stream()
                .map(cementerioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CementerioResponseDTO getById(Long id) {
        return cementerioRepository.findById(id)
                .map(cementerioMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Cementerio no encontrado por Id: " + id));
    }

    @Override
    public List<CementerioResponseDTO> findByNombre(String nombre) {
        return cementerioRepository.findByNombre(nombre).stream()
                .map(cementerioMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<CementerioResponseDTO> findByAyuntamientoId(Long id) {
        return cementerioRepository.findByAyuntamiento_Id(id).stream()
                .map(cementerioMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<CementerioResponseDTO> findByAyuntamientoNombre(String nombre) {
        return cementerioRepository.findByAyuntamiento_Nombre(nombre).stream()
                .map(cementerioMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<CementerioResponseDTO> findByLocalidadNombre(String nombre) {
        return cementerioRepository.findByAyuntamiento_Localidad_Nombre(nombre).stream()
                .map(cementerioMapper::toResponseDTO)
                .toList();
    }

    // @POST
    @Transactional
    @Override
    public CementerioResponseDTO save(CementerioRequestDTO cementerioRequestDTO) {
        if (this.existsByNombreAndAytoId(cementerioRequestDTO.getNombre(), cementerioRequestDTO.getAyuntamientoId())) {
            throw new IllegalArgumentException("Cementerio ya existente para este Ayuntamiento");
        } else {
            Cementerio cementerioEnt = cementerioMapper.toEntity(cementerioRequestDTO);

            Ayuntamiento ayto = ayuntamientoRepository.findById(cementerioRequestDTO.getAyuntamientoId())
                    .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con ID: " + cementerioRequestDTO.getAyuntamientoId()));

            cementerioEnt.setAyuntamiento(ayto);

            return cementerioMapper.toResponseDTO(cementerioRepository.save(cementerioEnt));
        }
    }

    // @PUT
    @Transactional
    @Override
    public CementerioResponseDTO update(Long id, CementerioRequestDTO cementerioRequestDTO) {
        Cementerio cementerioEnt = cementerioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cementerio no encontrado con ID: " + id));
        cementerioMapper.updateCementerioFromDTO(cementerioRequestDTO, cementerioEnt);
        return cementerioMapper.toResponseDTO(cementerioRepository.save(cementerioEnt));
    }

    @Override
    public void delete(Long id) {
        if (!this.existsById(id)) {
            throw new IllegalArgumentException("Cementerio inexistente para la id: " + id);
        } else {
            cementerioRepository.deleteById(id);
        }
    }


}
