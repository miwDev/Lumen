package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.entity.Role;
import com.mwd.cementerio.repository.RoleRepository;
import com.mwd.cementerio.service.RoleService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Role findByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("Error interno: El rol " + name + " no está configurado en la BBDD"));
    }
}
