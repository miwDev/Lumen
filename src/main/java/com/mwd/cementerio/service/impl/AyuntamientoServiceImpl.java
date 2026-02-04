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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AyuntamientoServiceImpl implements AyuntamientoService {

    private final AyuntamientoRepository ayuntamientoRepository;
    private final LocalidadRepository localidadRepository;
    private final AyuntamientoMapper ayuntamientoMapper;

    private final UserService userService;
    private final RoleService roleService;
    private final StorageService storageService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public boolean existsByEmail(String email) {
        return ayuntamientoRepository.existsByEmail(email);
    }

    @Override
    public Page<AyuntamientoResponseDTO> findPaginated(String search, Pageable pageable) {
        Page<Ayuntamiento> ayuntamientosPage = (search != null && !search.isBlank())
                ? ayuntamientoRepository.findByNombreContainingIgnoreCase(search, pageable)
                : ayuntamientoRepository.findAll(pageable);

        return ayuntamientosPage.map(ayuntamientoMapper::toResponseDTO);
    }

    @Override
    public List<AyuntamientoResponseDTO> findAll() {
        return ayuntamientoRepository.findAll()
                .stream()
                .map(ayuntamientoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public AyuntamientoResponseDTO findById(Long id) {
        return ayuntamientoRepository.findById(id)
                .map(ayuntamientoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con id: " + id));
    }

    @Override
    public List<AyuntamientoResponseDTO> findByNombre(String nombre) {
        return ayuntamientoRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(ayuntamientoMapper::toResponseDTO)
                .toList();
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
    public AyuntamientoResponseDTO registerAyuntamiento(AyuntamientoRequestDTO aytoRequest, MultipartFile foto) {
        if (aytoRequest.getPassword() == null || aytoRequest.getPassword().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria para el registro");
        }

        if (userService.existsByEmail(aytoRequest.getEmail())) {
            throw new IllegalArgumentException("Este email ya está en uso");
        }

        Localidad localidad = localidadRepository.findById(aytoRequest.getLocalidadId())
                .orElseThrow(() -> new EntityNotFoundException("La localidad con ID " + aytoRequest.getLocalidadId() + " no existe"));

        Ayuntamiento ayuntamientoEnt = ayuntamientoMapper.toEntity(aytoRequest);
        ayuntamientoEnt.setLocalidad(localidad);
        ayuntamientoEnt.setPassword(passwordEncoder.encode(ayuntamientoEnt.getPassword()));
        ayuntamientoEnt.setRole(roleService.findByName("AYUNTAMIENTO"));

        if (foto != null && !foto.isEmpty()) {
            String rutaFoto = storageService.store(foto, "aytoProfiles");
            ayuntamientoEnt.setFoto(rutaFoto);
        }

        return ayuntamientoMapper.toResponseDTO(ayuntamientoRepository.save(ayuntamientoEnt));
    }

    @Override
    @Transactional
    public AyuntamientoResponseDTO update(Long id, AyuntamientoRequestDTO dto, MultipartFile foto) {
        Ayuntamiento ayto = ayuntamientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado: " + id));

        String oldPassword = ayto.getPassword();

        ayuntamientoMapper.updateAyuntamientoFromDTO(dto, ayto);

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            ayto.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            ayto.setPassword(oldPassword);
        }

        if (dto.getLocalidadId() != null) {
            Localidad localidad = localidadRepository.findById(dto.getLocalidadId())
                    .orElseThrow(() -> new EntityNotFoundException("Localidad no encontrada: " + dto.getLocalidadId()));
            ayto.setLocalidad(localidad);
        }

        if (foto != null && !foto.isEmpty()) {
            if (ayto.getFoto() != null) {
                storageService.deleteFile(ayto.getFoto());
            }

            String rutaFoto = storageService.store(foto, "aytoProfiles");
            ayto.setFoto(rutaFoto);
        }

        return ayuntamientoMapper.toResponseDTO(ayuntamientoRepository.save(ayto));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!ayuntamientoRepository.existsById(id)) {
            throw new EntityNotFoundException("Ayuntamiento no encontrado con id: " + id);
        }
        Ayuntamiento ayuntamientoDelete = ayuntamientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ayuntamiento no encontrado con id: " + id));
        storageService.deleteFile(ayuntamientoDelete.getFoto());
        ayuntamientoRepository.delete(ayuntamientoDelete);
    }
}