package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.concesion.ContratacionRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.ExhumacionRequestDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface ContratacionService {
    /**
     * Orquesta todo el proceso de contratación:
     * 1. Busca/Crea Cliente
     * 2. Crea Concesión (Estado Pendiente)
     * 3. Vincula Parcelas
     * 4. Crea Pago (Estado Pendiente)
     *
     * @return Mapa con la URL de redirección al Mock de Redsys
     */
    Map<String, String> procesarContratacion(ContratacionRequestDTO request);

    public Map<String, String> procesarInhumacion(DifuntoRequestDTO request, MultipartFile foto, Long tarifaId, Long userId);

    public Map<String, String> procesarExhumacion(ExhumacionRequestDTO request, Long tarifaId, Long userId);
}