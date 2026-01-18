package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); // en la app el username es el email
}
