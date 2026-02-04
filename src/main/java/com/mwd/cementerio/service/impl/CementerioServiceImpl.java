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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    private final StorageService storageService;

    // @GET

    @Override
    public boolean existsById(Long id) {
        return cementerioRepository.existsById(id);
    }

    @Override
    public boolean existsInAyuntamiento(String nombre, Long id) {
        return cementerioRepository.existsByNombreAndAyuntamiento_Id(nombre, id);
    }

    @Override
    public Page<CementerioResponseDTO> findAllPaginated(String search, Pageable pageable) {
        Page<Cementerio> cementeriosPaged = (search != null && !search.isBlank())
                ? cementerioRepository.findByNombreContainingIgnoreCase(search, pageable)
                : cementerioRepository.findAll(pageable);

        return cementeriosPaged.map(cementerioMapper::toResponseDTO);
    }

    @Override
    public List<CementerioResponseDTO> getAll() {
        return cementerioRepository.findAll().stream()
                .map(cementerioMapper::toResponseDTO)
                .toList();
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
        return cementerioRepository.findByNombreContainingIgnoreCase(nombre).stream()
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
        return cementerioRepository.findByAyuntamiento_NombreContainingIgnoreCase(nombre).stream()
                .map(cementerioMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<CementerioResponseDTO> findByLocalidadNombre(String nombre) {
        return cementerioRepository.findByAyuntamiento_Localidad_NombreContainingIgnoreCase(nombre).stream()
                .map(cementerioMapper::toResponseDTO)
                .toList();
    }

    // @POST
    @Transactional
    public CementerioResponseDTO create(CementerioRequestDTO cementerioRequestDTO, MultipartFile mapaUrl) {
        if (this.existsInAyuntamiento(cementerioRequestDTO.getNombre(), cementerioRequestDTO.getAyuntamientoId())) {
            throw new IllegalArgumentException("Cementerio ya existente para este Ayuntamiento");
        } else {
            Cementerio cementerioEnt = cementerioMapper.toEntity(cementerioRequestDTO);

            Ayuntamiento ayto = ayuntamientoRepository.findById(cementerioRequestDTO.getAyuntamientoId())
                    .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con ID: " + cementerioRequestDTO.getAyuntamientoId()));

            cementerioEnt.setAyuntamiento(ayto);

            if (mapaUrl != null && !mapaUrl.isEmpty()) {
                String rutaMapa = storageService.store(mapaUrl, "cemeteries");
                cementerioEnt.setMapaUrl(rutaMapa);
            }


            return cementerioMapper.toResponseDTO(cementerioRepository.save(cementerioEnt));
        }
    }

    // @PUT
    @Override
    @Transactional
    public CementerioResponseDTO update(Long id, CementerioRequestDTO dto, MultipartFile mapaUrl) {
        Cementerio cementerio = cementerioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cementerio no encontrado: " + id));

        cementerioMapper.updateCementerioFromDTO(dto, cementerio);

        if (dto.getAyuntamientoId() != null) {
            Ayuntamiento ayto = ayuntamientoRepository.findById(dto.getAyuntamientoId())
                    .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado"));
            cementerio.setAyuntamiento(ayto);
        }

        if (mapaUrl != null && !mapaUrl.isEmpty()) {

            if (cementerio.getMapaUrl() != null) {
                storageService.deleteFile(cementerio.getMapaUrl());
            }

            String rutaMapa = storageService.store(mapaUrl, "cemeteries");
            cementerio.setMapaUrl(rutaMapa);
        }

        return cementerioMapper.toResponseDTO(cementerioRepository.save(cementerio));
    }

    @Override
    public void delete(Long id) {
        if (!this.existsById(id)) {
            throw new IllegalArgumentException("Cementerio inexistente para la id: " + id);
        } else {
            Cementerio cementerioEnt = cementerioRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Cementerio no encontrado por Id: " + id));
            storageService.deleteFile(cementerioEnt.getMapaUrl());
            cementerioRepository.delete(cementerioEnt);
        }
    }


}
