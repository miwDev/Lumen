package com.mwd.cementerio.service;

import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.entity.Cementerio;

import java.util.List;

public interface CementerioService {
    List<Cementerio> getCementeriosByAyuntamientoId(Long id);
}
