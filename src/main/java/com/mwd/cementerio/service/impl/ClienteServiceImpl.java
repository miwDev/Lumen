package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;
import com.mwd.cementerio.dto.user.UserResponseDTO;
import com.mwd.cementerio.entity.Cliente;
import com.mwd.cementerio.entity.Role;
import com.mwd.cementerio.mapper.ClienteMapper;
import com.mwd.cementerio.repository.ClienteRepository;
import com.mwd.cementerio.repository.RoleRepository;
import com.mwd.cementerio.service.ClienteService;
import com.mwd.cementerio.service.RoleService;
import com.mwd.cementerio.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public ClienteResponseDTO registerCliente(ClienteRequestDTO clienteRequest) {
        if (userService.existsByEmail(clienteRequest.getEmail())) {
            throw new IllegalArgumentException("Este email ya esta en uso");
        } else {
            Cliente clienteEnt = clienteMapper.toEntity(clienteRequest);

            clienteEnt.setPassword(passwordEncoder.encode(clienteEnt.getPassword()));
            Role role = roleService.findByName("CLIENTE");
            clienteEnt.setRole(role);

            return clienteMapper.toResponseDTO(clienteRepository.save(clienteEnt));
        }
    }
}
