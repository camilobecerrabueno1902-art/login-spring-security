package com.proyecto.login.service;

import com.proyecto.login.model.User;
import com.proyecto.login.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security llama a este servicio cuando alguien intenta iniciar sesión.
 * Busca el usuario en la BD y lo convierte a un UserDetails.
 * La comparación de la contraseña la hace Spring con el PasswordEncoder (BCrypt).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRole())      // ej. ROLE_ADMIN
                .disabled(!user.isEnabled())
                .build();
    }
}
