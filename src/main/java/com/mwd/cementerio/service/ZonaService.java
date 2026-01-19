package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.zona.ZonaResponseDTO;
import com.mwd.cementerio.entity.Zona;

import java.util.Optional;

public interface ZonaService {
    ZonaResponseDTO findZonaByParcelaId(Long id);
}
