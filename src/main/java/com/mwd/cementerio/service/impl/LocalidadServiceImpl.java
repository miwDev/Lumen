package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.localidad.LocalidadResponse;
import com.mwd.cementerio.entity.Localidad;
import com.mwd.cementerio.mapper.geoMapper;
import com.mwd.cementerio.repository.LocalidadRepository;
import com.mwd.cementerio.service.LocalidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocalidadServiceImpl implements LocalidadService {

    private final LocalidadRepository localidadRepository;
    private final geoMapper geoMapper;

    @Override
    public List<LocalidadResponse> findAllByProvinciaId(Long id) {
        return localidadRepository.findByProvincia_IdOrderByNombreAsc(id).stream()
                .map(geoMapper::toLocalidadResponse)
                .toList();
    }
}
