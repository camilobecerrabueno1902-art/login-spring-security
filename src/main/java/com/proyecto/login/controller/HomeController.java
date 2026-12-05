package com.proyecto.login.controller;

import com.proyecto.login.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UserService userService;

    public HomeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    /** Vista privada: requiere estar autenticado. */
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    /** Vista solo para ROLE_ADMIN (ver SecurityConfig). */
    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin-users";
    }

    @GetMapping("/acceso-denegado")
    public String accessDenied() {
        return "acceso-denegado";
    }
}
