package com.mwd.cementerio.service;

import com.mwd.cementerio.entity.Role;

public interface RoleService {
    Role findByName(String name);
}
