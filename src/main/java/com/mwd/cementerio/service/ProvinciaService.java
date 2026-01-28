package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.provincia.ProvinciaResponse;
import com.mwd.cementerio.entity.Provincia;

import java.util.List;

public interface ProvinciaService {
    public List<ProvinciaResponse> findAllProvincias();

    public ProvinciaResponse findByLocalidadId(Long id);
}
