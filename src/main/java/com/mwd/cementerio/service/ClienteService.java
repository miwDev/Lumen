package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ClienteService {

    boolean existsByEmail(String email);

    Page<ClienteResponseDTO> findPaginated(String search, Pageable pageable);

    List<ClienteResponseDTO> findAll();

    ClienteResponseDTO getById(Long id);

    ClienteResponseDTO getByDni(String dni);

    ClienteResponseDTO getByConcesionId(Long id);

    ClienteResponseDTO registerCliente(ClienteRequestDTO dto);

    ClienteResponseDTO update(Long id, ClienteRequestDTO dto);

    void delete(Long id);
}