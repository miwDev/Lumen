package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.parcela.ParcelaRequestDTO;
import com.mwd.cementerio.dto.parcela.ParcelaResponseDTO;
import com.mwd.cementerio.entity.Concesion;
import com.mwd.cementerio.entity.Parcela;
import com.mwd.cementerio.entity.Zona;
import com.mwd.cementerio.mapper.ParcelaMapper;
import com.mwd.cementerio.repository.ConcesionRepository;
import com.mwd.cementerio.repository.ParcelaRepository;
import com.mwd.cementerio.repository.ZonaRepository;
import com.mwd.cementerio.service.ParcelaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParcelaServiceImpl implements ParcelaService {

    private final ParcelaRepository parcelaRepository;
    private final ZonaRepository zonaRepository;
    private final ParcelaMapper parcelaMapper;
    private final ConcesionRepository concesionRepository;


    @Override
    public boolean existsInConcesion(Long parcelaId, Long concesionId) {
        return parcelaRepository.existsByIdAndConcesion_Id(parcelaId, concesionId);
    }

    @Override
    public List<ParcelaResponseDTO> getAll() {
        return parcelaRepository.findAll().stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public ParcelaResponseDTO getById(Long id) {
        return parcelaRepository.findById(id)
                .map(parcelaMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Parcela no encontrada por Id: " + id));
    }

    @Override
    public List<ParcelaResponseDTO> findByCoordenadas(Double x, Double y) {
        return parcelaRepository.findByCoordenadaXAndCoordenadaY(x, y).stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public ParcelaResponseDTO getByDifuntoId(Long id) {
        return parcelaRepository.findByDifuntos_Id(id)
                .map(parcelaMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Parcela no encontrada por difunto id: " + id));
    }

    @Override
    public List<ParcelaResponseDTO> getByDifuntoNombre(String nombre, String apellidos) {
        return parcelaRepository.findByDifuntos_NombreIgnoreCaseAndDifuntos_ApellidosIgnoreCase(nombre, apellidos).stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<ParcelaResponseDTO> getByDifuntoInCementerio(String nombre, String apellidos, Long cementerioId) {
        return parcelaRepository.findByDifuntoInCementerio(nombre, apellidos, cementerioId).stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<ParcelaResponseDTO> getByZonaId(Long id) {
        return parcelaRepository.findByZona_Id(id).stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<ParcelaResponseDTO> getByCementerioId(Long id) {
        return parcelaRepository.findByZona_Cementerio_Id(id).stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<ParcelaResponseDTO> getByConcesionId(Long id) {
        return parcelaRepository.findByConcesion_Id(id).stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<ParcelaResponseDTO> getByClienteId(Long id) {
        return parcelaRepository.findByConcesion_Cliente_Id(id).stream()
                .map(parcelaMapper::toResponseDTO)
                .toList();
    }

    @Transactional
    @Override
    public ParcelaResponseDTO create(ParcelaRequestDTO parcelaRequestDTO) {

        Parcela parcelaEnt = parcelaMapper.toEntity(parcelaRequestDTO);

        Zona zonaEnt = zonaRepository.findById(parcelaRequestDTO.getZonaId())
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada por Id: " + parcelaRequestDTO.getZonaId()));

        parcelaEnt.setZona(zonaEnt);

        if (parcelaRequestDTO.getConcesionId() != null) {
            Concesion concesionEnt = concesionRepository.findById(parcelaRequestDTO.getConcesionId())
                    .orElseThrow(() -> new EntityNotFoundException("Concesion no encontrada por Id: " + parcelaRequestDTO.getConcesionId()));
            parcelaEnt.setConcesion(concesionEnt);
        } else {
            parcelaEnt.setConcesion(null); // Parcela libre
        }


        return parcelaMapper.toResponseDTO(parcelaRepository.save(parcelaEnt));
    }

    @Transactional
    public ParcelaResponseDTO update(Long id, ParcelaRequestDTO parcelaRequestDTO) {
        Parcela parcela = parcelaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Parcela no encontrada"));

        parcelaMapper.updateParcelaFromDTO(parcelaRequestDTO, parcela);

        Zona nuevaZona = zonaRepository.findById(parcelaRequestDTO.getZonaId())
                .orElseThrow(() -> new EntityNotFoundException("Zona no encontrada"));
        parcela.setZona(nuevaZona);

        if (parcelaRequestDTO.getConcesionId() != null) {
            Concesion nuevaConcesion = concesionRepository.findById(parcelaRequestDTO.getConcesionId())
                    .orElseThrow(() -> new EntityNotFoundException("Concesión no encontrada"));
            parcela.setConcesion(nuevaConcesion);
        } else {
            parcela.setConcesion(null);
        }

        return parcelaMapper.toResponseDTO(parcelaRepository.save(parcela));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!parcelaRepository.existsById(id)) {
            throw new IllegalArgumentException("Parcela no existente para la id: " + id);
        } else {
            parcelaRepository.deleteById(id);
        }
    }
}
