package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.entity.Role;
import com.mwd.cementerio.mapper.AyuntamientoMapper;
import com.mwd.cementerio.repository.AyuntamientoRepository;
import com.mwd.cementerio.service.AyuntamientoService;
import com.mwd.cementerio.service.RoleService;
import com.mwd.cementerio.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * The type Ayuntamiento service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AyuntamientoServiceImpl implements AyuntamientoService {

    private final AyuntamientoRepository ayuntamientoRepository;
    private final AyuntamientoMapper ayuntamientoMapper;

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;


    @Override
    public AyuntamientoResponseDTO findById(Long id) {
        return ayuntamientoRepository.findById(id)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con id: " + id));
    }

    /**
     * Metodo para recibir un objeto Ayuntamiento por su nombre
     *
     * @param nombre String nombre del ayto
     * @return Optional del ayto (puede no haber aytos con ese nombre)
     */
    @Override
    public AyuntamientoResponseDTO findByNombre(String nombre) {
        return ayuntamientoRepository.findByNombre(nombre)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con nombre: " + nombre));
    }

    @Override
    public List<AyuntamientoResponseDTO> findByNombreLocalidad(String nombreLoc) {
        return ayuntamientoRepository.findByLocalidad_Nombre(nombreLoc)
                .stream()
                .map(ayuntamientoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<AyuntamientoResponseDTO> findByNombreProvincia(String nombreProv) {
        return ayuntamientoRepository.findByLocalidad_Provincia_NombreContainingIgnoreCase(nombreProv).stream()
                .map(ayuntamientoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public AyuntamientoResponseDTO findByCementerioNombre(String nombreCementerio) {
        return ayuntamientoRepository.findByCementerios_Nombre(nombreCementerio)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado por cementerio: " + nombreCementerio));
    }

    @Override
    public AyuntamientoResponseDTO findByCementerioId(Long id) {
        return ayuntamientoRepository.findByCementerios_Id(id)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado por cementerioId: " + id));
    }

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


    @Transactional
    @Override
    public AyuntamientoResponseDTO update(Long id, AyuntamientoRequestDTO aytoDTO) {

        Ayuntamiento ayuntamientoEnt = ayuntamientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con id: " + id));
        ayuntamientoMapper.updateAyuntamientoFromDTO(aytoDTO, ayuntamientoEnt);


        return ayuntamientoMapper.toResponseDTO(ayuntamientoRepository.save(ayuntamientoEnt));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!ayuntamientoRepository.existsById(id)) {
            throw new EntityNotFoundException("Ayuntamiento no encontrado con id: " + id);
        }
        ayuntamientoRepository.deleteById(id);
    }
}
