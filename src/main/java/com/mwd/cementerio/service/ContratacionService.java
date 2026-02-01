package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.concesion.ContratacionRequestDTO;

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
}