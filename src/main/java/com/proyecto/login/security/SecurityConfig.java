package com.proyecto.login.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** BCrypt: hash con "salt" aleatorio; no se puede revertir a texto plano. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas
                .requestMatchers("/", "/login", "/register", "/acceso-denegado",
                                 "/css/**", "/js/**", "/images/**").permitAll()
                // Solo administradores
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Todo lo demás requiere estar autenticado
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")                    // nuestra página Thymeleaf
                .defaultSuccessUrl("/dashboard", true)  // a dónde ir al autenticarse
                .failureUrl("/login?error")             // credenciales inválidas
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")                   // POST /logout (con CSRF)
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado")   // autenticado pero sin rol
            );
        // CSRF queda habilitado por defecto; Thymeleaf agrega el token en th:action.
        return http.build();
    }
}
