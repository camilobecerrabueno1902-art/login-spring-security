package com.proyecto.login.config;

import com.proyecto.login.model.User;
import com.proyecto.login.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Crea usuarios de prueba la primera vez que se ejecuta el proyecto. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (!repo.existsByUsername("admin")) {
                repo.save(new User("admin", "admin@demo.com", encoder.encode("Admin123*"), "ROLE_ADMIN", true));
            }
            if (!repo.existsByUsername("usuario")) {
                repo.save(new User("usuario", "usuario@demo.com", encoder.encode("Usuario123*"), "ROLE_USER", true));
            }
        };
    }
}
