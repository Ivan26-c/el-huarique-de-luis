package com.huarique.app.controller;

import com.huarique.app.model.Reserva;
import com.huarique.app.service.PlatoService;
import com.huarique.app.service.ReservaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PlatoService platoService;
    private final ReservaService reservaService;

    public HomeController(PlatoService platoService, ReservaService reservaService) {
        this.platoService = platoService;
        this.reservaService = reservaService;
    }

    @GetMapping("/")
    public String index(Model model, Authentication authentication) {
        boolean esAdmin = tieneRol(authentication, "ROLE_ADMIN");
        // El administrador también ve el panel del personal
        boolean esTrabajador = esAdmin || tieneRol(authentication, "ROLE_TRABAJADOR");

        model.addAttribute("platos", platoService.listarDestacados());
        model.addAttribute("reserva", new Reserva());
        model.addAttribute("esTrabajador", esTrabajador);
        model.addAttribute("esAdmin", esAdmin);

        if (esTrabajador) {
            model.addAttribute("reservas", reservaService.listarTodas());
            model.addAttribute("clientesFrecuentes", reservaService.clientesFrecuentes());
        }

        return "index";
    }

    // Un visitante no tiene Authentication (llega null)
    private boolean tieneRol(Authentication authentication, String rol) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(permiso -> rol.equals(permiso.getAuthority()));
    }
}
