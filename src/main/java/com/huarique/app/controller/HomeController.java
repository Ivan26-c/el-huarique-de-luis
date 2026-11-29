package com.huarique.app.controller;

import com.huarique.app.entity.Reserva;
import com.huarique.app.entity.Plato;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestParam;
import com.huarique.app.service.CategoriaApiService;
import java.util.TreeMap;
import java.util.stream.Collectors;
import com.huarique.app.service.SedeApiService;
import com.huarique.app.service.PlatoApiService;
import com.huarique.app.service.ReservaApiService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PlatoApiService platoService;
    private final ReservaApiService reservaService;

    private final SedeApiService sedes;

    private final CategoriaApiService categorias;

    public HomeController(PlatoApiService platoService, ReservaApiService reservaService, SedeApiService sedes, CategoriaApiService categorias) {
        this.categorias = categorias;
        this.sedes = sedes;
        this.platoService = platoService;
        this.reservaService = reservaService;
    }

    @GetMapping("/")
    public String index(Model model, Authentication authentication, @RequestParam(required = false) Long categoriaId) {
        boolean esAdmin = tieneRol(authentication, "ROLE_ADMIN");
        boolean esTrabajador = esAdmin || tieneRol(authentication, "ROLE_TRABAJADOR");

        model.addAttribute("sedes", sedes.listar());
        List<Plato> catalogo = platoService.listar();
        Map<String, List<Plato>> carta = catalogo.stream().filter(p -> !"Parrillas".equals(p.getCategoria().getNombre())).collect(
                Collectors.groupingBy(p -> p.getCategoria().getNombre(), TreeMap::new, Collectors.toList()));
        model.addAttribute("carta", carta);
        model.addAttribute("platos", catalogo.stream().filter(Plato::isEspecial).toList());
        model.addAttribute("reserva", new Reserva());
        model.addAttribute("esTrabajador", esTrabajador);
        model.addAttribute("esAdmin", esAdmin);

        var fijas = List.of("Entradas", "Ceviches", "Chicharrones", "Dúos y Tríos", "Combos", "Jueves de Parrillas", "Bebidas");
        model.addAttribute("otrasCategorias", carta.keySet().stream().filter(c -> !fijas.contains(c)).toList());
        var jueves = carta.getOrDefault("Jueves de Parrillas", List.of()).stream().map(Plato::getPrecio).distinct().toList();
        model.addAttribute("precioJueves", jueves.size() == 1 ? jueves.getFirst() : null);
        if (esAdmin) {
            var opciones = categorias.listar().stream().filter(c -> !"Parrillas".equals(c.getNombre())).toList();
            model.addAttribute("categoriasPanel", opciones);
            var activa = opciones.stream().filter(c -> c.getId().equals(categoriaId)).findFirst().orElse(
                    opciones.isEmpty() ? null : opciones.getFirst());
            model.addAttribute("categoriaActiva", activa == null ? null : activa.getId());
        }
        if (esTrabajador) {
            model.addAttribute("reservas", reservaService.listar());
            model.addAttribute("clientesFrecuentes", reservaService.clientesFrecuentes());
        }

        return "index";
    }

    private boolean tieneRol(Authentication authentication, String rol) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(permiso -> rol.equals(permiso.getAuthority()));
    }
}
