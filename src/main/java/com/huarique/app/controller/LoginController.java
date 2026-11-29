package com.huarique.app.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// POST /login y POST /logout los procesa Spring Security (ver SecurityConfig)
@Controller
public class LoginController {

    // El formulario de acceso es el modal de index.html; esta ruta solo lo abre
    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null) {
            return "redirect:/";
        }
        return "redirect:/?login";
    }

    @GetMapping("/login-invitado")
    public String loginInvitado() {
        return "redirect:/";
    }
}
