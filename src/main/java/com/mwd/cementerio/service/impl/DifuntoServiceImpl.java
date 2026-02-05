package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoResponseDTO;
import com.mwd.cementerio.entity.Difunto;
import com.mwd.cementerio.entity.Parcela;
import com.mwd.cementerio.mapper.DifuntoMapper;
import com.mwd.cementerio.repository.DifuntoRepository;
import com.mwd.cementerio.repository.ParcelaRepository;
import com.mwd.cementerio.service.DifuntoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DifuntoServiceImpl implements DifuntoService {
    private final ParcelaRepository parcelaRepository;
    private final DifuntoRepository difuntoRepository;
    private final DifuntoMapper difuntoMapper;
    private final StorageService storageService;

    private static final String FOLDER = "deceased";

    @Override
    public boolean existsInParcela(String nombre, String apellidos, Long parcelaId) {
        return difuntoRepository.existsByNombreAndApellidosAndParcela_Id(nombre, apellidos, parcelaId);
    }

    @Override
    public DifuntoResponseDTO getById(Long id) {
        return difuntoRepository.findById(id)
                .map(difuntoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Difunto no encontrado por Id: " + id));
    }

    @Override
    public List<DifuntoResponseDTO> getByNombre(String nombre) {
        return difuntoRepository.findByNombre(nombre).stream()
                .map(difuntoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public DifuntoResponseDTO getByNombreCompleto(String nombre, String apellidos) {
        return difuntoRepository.findByNombreContainingIgnoreCaseOrApellidosContainingIgnoreCase(nombre, apellidos)
                .map(difuntoMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Difunto no encontrado"));
    }

    @Override
    public List<DifuntoResponseDTO> findByNacimientoY(int year) {
        return difuntoRepository.findByNacimientoYear(year).stream()
                .map(difuntoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<DifuntoResponseDTO> findByDefuncionY(int year) {
        return difuntoRepository.findByDefuncionYear(year).stream()
                .map(difuntoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<DifuntoResponseDTO> findByFechaEntierro(LocalDate fecha) {
        return difuntoRepository.findByFechaEntierro(fecha).stream()
                .map(difuntoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<DifuntoResponseDTO> findByParcelaId(Long id) {
        return difuntoRepository.findByParcelaIdAndFechaEntierroNotNull(id).stream()
                .map(difuntoMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<DifuntoResponseDTO> findByConcesionId(Long id) {
        return difuntoRepository.findByParcela_Concesion_Id(id).stream()
                .map(difuntoMapper::toResponseDTO)
                .toList();
    }

    @Transactional
    @Override
    public DifuntoResponseDTO create(DifuntoRequestDTO difuntoRequestDTO, MultipartFile foto) {
        if (this.existsInParcela(difuntoRequestDTO.getNombre(), difuntoRequestDTO.getApellidos(), difuntoRequestDTO.getParcelaId())) {
            throw new IllegalArgumentException("El difunto ya se encuentra en esta parcela");
        }

        Difunto difuntoEnt = difuntoMapper.toEntity(difuntoRequestDTO);
        Parcela parcelaEnt = parcelaRepository.findById(difuntoRequestDTO.getParcelaId())
                .orElseThrow(() -> new EntityNotFoundException("Parcela no encontrada"));
        difuntoEnt.setParcela(parcelaEnt);

        if (foto != null && !foto.isEmpty()) {
            String rutaFoto = storageService.store(foto, FOLDER);
            difuntoEnt.setFoto(rutaFoto);
        }

        return difuntoMapper.toResponseDTO(difuntoRepository.save(difuntoEnt));
    }

    @Transactional
    @Override
    public DifuntoResponseDTO update(Long id, DifuntoRequestDTO difuntoRequestDTO, MultipartFile foto) {
        Difunto difuntoEnt = difuntoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Difunto no encontrado"));

        difuntoMapper.updateDifuntoFromDTO(difuntoRequestDTO, difuntoEnt);

        if (!difuntoEnt.getParcela().getId().equals(difuntoRequestDTO.getParcelaId())) {
            Parcela parcelaNueva = parcelaRepository.findById(difuntoRequestDTO.getParcelaId())
                    .orElseThrow(() -> new EntityNotFoundException("Parcela no encontrada"));
            difuntoEnt.setParcela(parcelaNueva);
        }

        if (foto != null && !foto.isEmpty()) {

            if (difuntoEnt.getFoto() != null) {
                storageService.deleteFile(difuntoEnt.getFoto());
            }

            String rutaFoto = storageService.store(foto, FOLDER);
            difuntoEnt.setFoto(rutaFoto);
        }

        return difuntoMapper.toResponseDTO(difuntoRepository.save(difuntoEnt));
    }

    @Override
    public void delete(Long id) {
        Difunto difunto = difuntoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Difunto no existente"));

        if (difunto.getFoto() != null && !difunto.getFoto().isEmpty()) {
            storageService.deleteFile(difunto.getFoto());
        }

        difuntoRepository.deleteById(id);
    }
}