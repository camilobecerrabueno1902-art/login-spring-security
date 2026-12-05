package com.proyecto.login.controller;

import com.proyecto.login.dto.RegisterForm;
import com.proyecto.login.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** El POST a /login lo procesa Spring Security, no este controlador. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid RegisterForm registerForm, BindingResult result) {
        if (!result.hasFieldErrors("username") && userService.usernameExists(registerForm.getUsername())) {
            result.rejectValue("username", "duplicate", "Ese usuario ya existe");
        }
        if (!result.hasFieldErrors("email") && userService.emailExists(registerForm.getEmail())) {
            result.rejectValue("email", "duplicate", "Ese correo ya está registrado");
        }
        if (!result.hasFieldErrors("confirmPassword") && !result.hasFieldErrors("password")
                && !registerForm.getPassword().equals(registerForm.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            return "register";
        }
        userService.register(registerForm);
        return "redirect:/login?registered";
    }
}
