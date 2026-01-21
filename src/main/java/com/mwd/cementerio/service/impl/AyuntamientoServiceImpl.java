package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.entity.Role;
import com.mwd.cementerio.mapper.AyuntamientoMapper;
import com.mwd.cementerio.repository.AyuntamientoRepository;
import com.mwd.cementerio.repository.RoleRepository;
import com.mwd.cementerio.service.AyuntamientoService;
import com.mwd.cementerio.service.RoleService;
import com.mwd.cementerio.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AyuntamientoServiceImpl implements AyuntamientoService {

    private final AyuntamientoRepository ayuntamientoRepository;
    private final AyuntamientoMapper ayuntamientoMapper;

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public AyuntamientoResponseDTO registerAyuntamiento(AyuntamientoRequestDTO aytoRequest) {
        if (userService.existsByEmail(aytoRequest.getEmail())) {
            throw new IllegalArgumentException("Este email ya esta en uso");
        } else {
            Ayuntamiento ayuntamientoEnt = ayuntamientoMapper.toEntity(aytoRequest);

            ayuntamientoEnt.setPassword(passwordEncoder.encode(ayuntamientoEnt.getPassword()));
            Role role = roleService.findByName("AYUNTAMIENTO");

            ayuntamientoEnt.setRole(role);

            return ayuntamientoMapper.toResponseDTO(ayuntamientoRepository.save(ayuntamientoEnt));
        }
    }

    /**
     * Metodo para recibir un objeto Ayuntamiento por su nombre
     *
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
