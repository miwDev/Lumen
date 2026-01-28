package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.localidad.LocalidadResponse;
import com.mwd.cementerio.entity.Localidad;

import java.util.List;

public interface LocalidadService {
    public List<LocalidadResponse> findAllByProvinciaId(Long id);
}
