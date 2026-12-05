package com.proyecto.login.service;

import com.proyecto.login.dto.RegisterForm;
import com.proyecto.login.model.User;
import com.proyecto.login.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Registra un usuario nuevo con rol ROLE_USER y contraseña encriptada. */
    public User register(RegisterForm form) {
        User user = new User(
                form.getUsername().trim(),
                form.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(form.getPassword()),
                "ROLE_USER",
                true);
        return userRepository.save(user);
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username.trim());
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }
}
