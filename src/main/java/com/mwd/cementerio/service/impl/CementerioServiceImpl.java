package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import com.mwd.cementerio.mapper.CementerioMapper;
import com.mwd.cementerio.repository.CementerioRepository;
import com.mwd.cementerio.service.CementerioService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CementerioServiceImpl implements CementerioService {

    private final CementerioRepository cementerioRepository;
    private final CementerioMapper cementerioMapper;

    @Override
    public List<CementerioResponseDTO> getCementeriosByAyuntamientoId(Long id) {
        return cementerioRepository.findByAyuntamiento_Id(id).stream()
                .map(cementerioMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
