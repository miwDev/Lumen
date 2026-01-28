package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;

public interface ClienteService {
    ClienteResponseDTO getById(Long id);

    ClienteResponseDTO getByDni(String dni);

    ClienteResponseDTO registerCliente(ClienteRequestDTO dto);

    ClienteResponseDTO update(Long id, ClienteRequestDTO dto);

    void delete(Long id);
}