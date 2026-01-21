package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;
import com.mwd.cementerio.entity.Cliente;

public interface ClienteService {
    ClienteResponseDTO registerCliente(ClienteRequestDTO clienteRequest);
    //ClienteResponseDTO FindByNombre(String nombre);
}
