package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.zona.ZonaRequestDTO;
import com.mwd.cementerio.dto.zona.ZonaResponseDTO;
import com.mwd.cementerio.entity.Zona;

import java.util.List;
import java.util.Optional;

public interface ZonaService {

    boolean existsById(Long id);

    boolean existsInCementerio(String nombre, Long id);

    ZonaResponseDTO getById(Long id);

    ZonaResponseDTO findZonaByParcelaId(Long id);

    List<ZonaResponseDTO> getZonasByCementerioId(Long id);

    List<ZonaResponseDTO> getZonaByNombreDifunto(String nombre, String Apellidos);

    ZonaResponseDTO getZonaByConcesionId(Long id);

    ZonaResponseDTO create(ZonaRequestDTO zonaRequestDTO);

    ZonaResponseDTO update(Long id, ZonaRequestDTO zonaRequestDTO);

    void delete(Long id);
}
