package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.parcela.ParcelaRequestDTO;
import com.mwd.cementerio.dto.parcela.ParcelaResponseDTO;
import com.mwd.cementerio.dto.servicio.ServicioRequestDTO;
import com.mwd.cementerio.dto.servicio.ServicioResponseDTO;

import java.util.List;

public interface ServicioService {

    List<ServicioResponseDTO> findAll();

    ServicioResponseDTO create(ServicioRequestDTO servicioRequestDTO);

    ServicioResponseDTO update(Long id, ServicioRequestDTO servicioRequestDTO);

    void delete(Long id);
}
