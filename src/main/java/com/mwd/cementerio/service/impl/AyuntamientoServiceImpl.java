package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.entity.Localidad;
import com.mwd.cementerio.mapper.AyuntamientoMapper;
import com.mwd.cementerio.repository.AyuntamientoRepository;
import com.mwd.cementerio.repository.LocalidadRepository;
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
    private final LocalidadRepository localidadRepository;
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
        return ayuntamientoRepository.findByLocalidad_NombreContainingIgnoreCase(nombreLoc)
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
        return ayuntamientoRepository.findByCementerios_NombreContainingIgnoreCase(nombreCementerio)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado por cementerio: " + nombreCementerio));
    }

    @Override
    public AyuntamientoResponseDTO findByCementerioId(Long id) {
        return ayuntamientoRepository.findByCementerios_Id(id)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado por cementerioId: " + id));
    }

    @Override
    public AyuntamientoResponseDTO registerAyuntamiento(AyuntamientoRequestDTO aytoRequest) {
        if (userService.existsByEmail(aytoRequest.getEmail())) {
            throw new IllegalArgumentException("Este email ya está en uso");
        }

        Localidad localidad = localidadRepository.findById(aytoRequest.getLocalidadId())
                .orElseThrow(() -> new EntityNotFoundException("La localidad con ID " + aytoRequest.getLocalidadId() + " no existe"));

        Ayuntamiento ayuntamientoEnt = ayuntamientoMapper.toEntity(aytoRequest);
        ayuntamientoEnt.setLocalidad(localidad);

        ayuntamientoEnt.setPassword(passwordEncoder.encode(ayuntamientoEnt.getPassword()));
        ayuntamientoEnt.setRole(roleService.findByName("AYUNTAMIENTO"));

        return ayuntamientoMapper.toResponseDTO(ayuntamientoRepository.save(ayuntamientoEnt));
    }


    @Override
    @Transactional
    public AyuntamientoResponseDTO update(Long id, AyuntamientoRequestDTO dto) {
        Ayuntamiento ayto = ayuntamientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado: " + id));

        ayuntamientoMapper.updateAyuntamientoFromDTO(dto, ayto);

        if (dto.getLocalidadId() != null) {
            Localidad localidad = localidadRepository.findById(dto.getLocalidadId())
                    .orElseThrow(() -> new EntityNotFoundException("Localidad no encontrada: " + dto.getLocalidadId()));
            ayto.setLocalidad(localidad);
        }

        return ayuntamientoMapper.toResponseDTO(ayuntamientoRepository.save(ayto));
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
