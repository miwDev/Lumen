package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.parcela.ParcelaRequestDTO;
import com.mwd.cementerio.dto.parcela.ParcelaResponseDTO;

public interface ServicioService {

    ParcelaResponseDTO create(ParcelaRequestDTO parcelaRequestDTO);

    ParcelaResponseDTO update(Long id, ParcelaRequestDTO parcelaRequestDTO);

    void delete(Long id);
}
