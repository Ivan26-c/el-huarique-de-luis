package com.huarique.app.controller;

import com.huarique.app.entity.Reserva;
import com.huarique.app.service.ReservaApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import com.huarique.app.validator.ReservaValidator;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReservaController {

    @Autowired
    private ReservaApiService reservaService;

    @Autowired
    private ReservaValidator validator;

    @InitBinder("reserva")
    void configurar(WebDataBinder binder) {
        binder.setAllowedFields("nombre", "telefono", "sede.id", "fecha", "hora", "personas");
        binder.addValidators(validator);
    }

    @PostMapping("/reservas/registrar")
    public String registrarReserva(@Valid @ModelAttribute("reserva") Reserva reserva, BindingResult errores, RedirectAttributes redirectAttributes) {
        if (errores.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorReserva", errores.getAllErrors().getFirst().getDefaultMessage());
        } else {
            try {
                redirectAttributes.addFlashAttribute("reservaExitosa", reservaService.guardar(reserva));
            } catch (IllegalArgumentException ex) {
                redirectAttributes.addFlashAttribute("errorReserva", ex.getMessage());
            }
        }
        return "redirect:/#reservas";
    }

    @PostMapping("/reservas/estado/{id}/{nuevoEstado}")
    @ResponseBody
    public ResponseEntity<String> cambiarEstado(@PathVariable Long id, @PathVariable String nuevoEstado) {
        try {
            if (!reservaService.cambiarEstado(id, nuevoEstado)) return ResponseEntity.notFound().build();
            return ResponseEntity.ok(nuevoEstado);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/reservas/eliminar/{id}")
    public String eliminarReserva(@PathVariable Long id) {
        if (!reservaService.eliminar(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return "redirect:/#panel-trabajador";
    }
}

