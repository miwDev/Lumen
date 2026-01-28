package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.provincia.ProvinciaResponse;
import com.mwd.cementerio.entity.Provincia;
import com.mwd.cementerio.mapper.geoMapper;
import com.mwd.cementerio.repository.ProvinciaRepository;
import com.mwd.cementerio.service.ProvinciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProvinciaServiceImpl implements ProvinciaService {

    private final ProvinciaRepository provinciaRepository;
    private final geoMapper geoMapper;

    @Override
    public List<ProvinciaResponse> findAllProvincias() {
        return provinciaRepository.findAll().stream()
                .map(geoMapper::toProvinciaResponse)
                .toList();
    }
}
