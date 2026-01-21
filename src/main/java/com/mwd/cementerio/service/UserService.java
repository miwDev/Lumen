package com.mwd.cementerio.service;

import com.mwd.cementerio.entity.User;

public interface UserService {
    public User findByEmail(String email);

    boolean existsByEmail(String email);
}
