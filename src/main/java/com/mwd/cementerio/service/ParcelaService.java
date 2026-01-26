package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.parcela.ParcelaRequestDTO;
import com.mwd.cementerio.dto.parcela.ParcelaResponseDTO;
import com.mwd.cementerio.entity.Parcela;

import java.util.List;
import java.util.Optional;

public interface ParcelaService {

    boolean existsInConcesion(Long parcelaId, Long concesionId);

    List<ParcelaResponseDTO> getAll();

    ParcelaResponseDTO getById(Long id);

    List<ParcelaResponseDTO> findByCoordenadas(Double x, Double y);

    ParcelaResponseDTO getByDifuntoId(Long id);

    List<ParcelaResponseDTO> getByDifuntoNombre(String nombre, String apellidos);

    List<ParcelaResponseDTO> getByDifuntoInCementerio(String nombre, String apellidos, Long cementerioId);

    List<ParcelaResponseDTO> getByZonaId(Long id);

    List<ParcelaResponseDTO> getByCementerioId(Long id);

    List<ParcelaResponseDTO> getByConcesionId(Long id);

    List<ParcelaResponseDTO> getByClienteId(Long id);

    ParcelaResponseDTO create(ParcelaRequestDTO parcelaRequestDTO);

    ParcelaResponseDTO update(Long id, ParcelaRequestDTO parcelaRequestDTO);

    void delete(Long id);
}
