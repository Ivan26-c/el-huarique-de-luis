package com.huarique.app.controller;

import com.huarique.app.entity.Plato;
import com.huarique.app.entity.Categoria;
import com.huarique.app.dto.PlatoPatchDTO;
import com.huarique.app.service.CategoriaApiService;
import com.huarique.app.validator.PlatoValidator;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.server.ResponseStatusException;
import com.huarique.app.service.PlatoApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private PlatoApiService platoService;

    @Autowired
    private CategoriaApiService categorias;
    @Autowired
    private PlatoValidator validator;

    @InitBinder("plato")
    void configurar(WebDataBinder binder) {
        binder.setAllowedFields("nombre", "descripcion", "precio", "categoria.id", "imagenUrl", "etiqueta", "colorEtiqueta");
        binder.addValidators(validator);
    }

    @ModelAttribute("categorias")
    List<Categoria> categorias() {
        return categorias.listar();
    }

    @GetMapping("/nuevo")
    public String formNuevo(Model model) {
        model.addAttribute("plato", new Plato());
        return "producto-nuevo";
    }

    @PostMapping("/nuevo")
    public String guardarNuevo(@Valid @ModelAttribute("plato") Plato plato, BindingResult errores) {
        if (errores.hasErrors()) return "producto-nuevo";
        try {
            platoService.guardar(plato);
        } catch (IllegalArgumentException ex) {
            errores.reject("categoria", ex.getMessage());
            return "producto-nuevo";
        }
        return "redirect:/#panel-trabajador";
    }

    @GetMapping({"/editar/{id}", "/editar-precio/{id}"})
    public String formEditar(@PathVariable Long id, Model model) {
        model.addAttribute("plato", platoService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "producto-editar";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("plato") Plato plato, BindingResult errores) {
        plato.setId(id);
        if (errores.hasErrors()) return "producto-editar";
        try {
            platoService.actualizarCompleto(id, plato)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        } catch (IllegalArgumentException ex) {
            errores.reject("categoria", ex.getMessage());
            return "producto-editar";
        }
        return "redirect:/#panel-trabajador";
    }

    @PostMapping("/actualizar-precio/{id}")
    public String actualizarPrecio(@PathVariable Long id, @Valid @ModelAttribute PlatoPatchDTO cambio) {
        platoService.actualizarParcial(id, cambio.getPrecio(), cambio.getEtiqueta())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return "redirect:/#panel-trabajador";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        if (!platoService.eliminar(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return "redirect:/#panel-trabajador";
    }
}
