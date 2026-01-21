package com.mwd.cementerio.security;

import com.mwd.cementerio.entity.Ayuntamiento;
import com.mwd.cementerio.entity.Cliente;
import com.mwd.cementerio.entity.User;
import com.mwd.cementerio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticationFacade {

    private final UserRepository userRepository;

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("No hay usuario autenticado");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + email));
    }


    public Cliente getAuthenticatedCliente() {
        User user = getAuthenticatedUser();

        if (user instanceof Cliente) {
            return (Cliente) user;
        }

        throw new AccessDeniedException("El usuario autenticado no tiene perfil de Cliente");
    }


    public Ayuntamiento getAuthenticatedAyuntamiento() {
        User user = getAuthenticatedUser();

        if (user instanceof Ayuntamiento) {
            return (Ayuntamiento) user;
        }

        throw new AccessDeniedException("El usuario autenticado no tiene perfil de Ayuntamiento");
    }
}