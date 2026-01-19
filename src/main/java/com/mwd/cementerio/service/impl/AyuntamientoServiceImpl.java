package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.mapper.AyuntamientoMapper;
import com.mwd.cementerio.repository.AyuntamientoRepository;
import com.mwd.cementerio.service.AyuntamientoService;
import com.mwd.cementerio.service.RoleService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AyuntamientoServiceImpl implements AyuntamientoService {

    private final AyuntamientoRepository ayuntamientoRepository;
    private final AyuntamientoMapper ayuntamientoMapper;

    private final RoleService roleService;

    /**
     * Metodo para recibir un objeto Ayuntamiento por su nombre
     * @param nombre String nombre del ayto
     * @return Optional del ayto (puede no haber aytos con ese nombre)
     */
    @Override
    public AyuntamientoResponseDTO FindByNombre(String nombre) {
        return ayuntamientoRepository.findByNombre(nombre)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con nombre: " + nombre));
    }
}
