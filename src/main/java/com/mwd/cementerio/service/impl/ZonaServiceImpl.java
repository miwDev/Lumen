package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.dto.zona.ZonaResponseDTO;
import com.mwd.cementerio.entity.Zona;
import com.mwd.cementerio.mapper.ZonaMapper;
import com.mwd.cementerio.repository.ZonaRepository;
import com.mwd.cementerio.service.ZonaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class ZonaServiceImpl implements ZonaService {

    private final ZonaRepository zonaRepository;
    private final ZonaMapper zonaMapper;


    @Override
    public ZonaResponseDTO findZonaByParcelaId(Long id) {
        return zonaRepository.findByParcelas_Id(id)
                .map(zonaMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Id no encontrado"));
    }
}
