package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import com.mwd.cementerio.dto.cliente.ClienteRequestDTO;
import com.mwd.cementerio.dto.cliente.ClienteResponseDTO;
import com.mwd.cementerio.entity.Cementerio;
import com.mwd.cementerio.entity.Cliente;
import com.mwd.cementerio.entity.Role;
import com.mwd.cementerio.mapper.ClienteMapper;
import com.mwd.cementerio.repository.ClienteRepository;
import com.mwd.cementerio.service.ClienteService;
import com.mwd.cementerio.service.RoleService;
import com.mwd.cementerio.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public boolean existsByEmail(String email) {
        return clienteRepository.existsByEmail(email);
    }

    @Override
    public Page<ClienteResponseDTO> findPaginated(String search, Pageable pageable) {
        Page<Cliente> clientesPaged;

        if (search != null && !search.isBlank()) {
            clientesPaged = clienteRepository.searchByFullName(search, pageable);
        } else {
            clientesPaged = clienteRepository.findAll(pageable);
        }

        return clientesPaged.map(clienteMapper::toResponseDTO);
    }

    @Override
    public List<ClienteResponseDTO> findAll() {
        return clienteRepository.findAll().stream()
                .map(clienteMapper::toResponseDTO)
                .toList();
    }

    @Override
    public ClienteResponseDTO getById(Long id) {
        return clienteRepository.findById(id)
                .map(clienteMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado: " + id));
    }

    @Override
    public ClienteResponseDTO getByDni(String dni) {
        return clienteRepository.findByDni(dni)
                .map(clienteMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con DNI: " + dni));
    }

    @Override
    public ClienteResponseDTO getByConcesionId(Long id) {
        return clienteRepository.findByConcesiones_Id(id)
                .map(clienteMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con concesion: " + id));
    }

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

    @Override
    @Transactional
    public ClienteResponseDTO update(Long id, ClienteRequestDTO dto) {
        Cliente entity = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado: " + id));

        clienteMapper.updateClienteFromDTO(dto, entity);

        // No actualizamos Password ni Role en este endpoint genérico

        return clienteMapper.toResponseDTO(clienteRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new EntityNotFoundException("Cliente no encontrado con id: " + id);
        }
        clienteRepository.deleteById(id);
    }
}