package com.mwd.cementerio.repository;

import com.mwd.cementerio.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); // en la app el username es el email

    boolean existsByEmail(String email);
}
