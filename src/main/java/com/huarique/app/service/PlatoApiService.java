package com.huarique.app.service;

import com.huarique.app.entity.Categoria;
import com.huarique.app.entity.Plato;
import com.huarique.app.repository.CategoriaRepository;
import com.huarique.app.repository.PlatoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PlatoApiService {

    private final PlatoRepository platoRepository;
    private final CategoriaRepository categoriaRepository;

    public PlatoApiService(PlatoRepository platoRepository, CategoriaRepository categoriaRepository) {
        this.platoRepository = platoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Plato> listar() {
        return platoRepository.findAll();
    }

    public Optional<Plato> buscarPorId(Long id) {
        return platoRepository.findById(id);
    }

    public List<Plato> buscarPorNombre(String texto) {
        return platoRepository.findByNombreContainingIgnoreCase(texto);
    }

    public List<Plato> listarPorCategoria(Long categoriaId) {
        return platoRepository.findByCategoriaId(categoriaId);
    }

    public Plato guardar(Plato plato) {
        plato.setId(null);
        plato.setCategoria(resolverCategoria(plato.getCategoria()));
        completarCamposOpcionales(plato);
        return platoRepository.save(plato);
    }

    public Categoria validarCategoriaCarta(Categoria seleccion) {
        Categoria categoria = resolverCategoria(seleccion);
        if ("Parrillas".equals(categoria.getNombre())) {
            throw new IllegalArgumentException("Para la promoción selecciona Jueves de Parrillas");
        }
        return categoria;
    }

    @org.springframework.transaction.annotation.Transactional
    public Optional<Plato> actualizarDesdePanel(Long id, Plato datos, boolean desdeCarta) {
        return platoRepository.buscarParaEditar(id).map(p -> {
            p.setNombre(datos.getNombre());
            p.setPrecio(datos.getPrecio());
            if (desdeCarta) {
                p.setCategoria(validarCategoriaCarta(datos.getCategoria()));
                p.setDescripcionCarta(datos.getDescripcionCarta());
                p.setPrecioPersonal(datos.getPrecioPersonal());
                p.setPrecioMediana(datos.getPrecioMediana());
                p.setPrecioGrande(datos.getPrecioGrande());
            } else {
                p.setEspecial(datos.isEspecial());
                p.setDescripcion(datos.getDescripcion());
                p.setImagenUrl(datos.getImagenUrl());
                p.setEtiqueta(datos.getEtiqueta());
                p.setColorEtiqueta(datos.getColorEtiqueta());
                completarCamposOpcionales(p);
            }
            return p;
        });
    }

    public Optional<Plato> actualizarCompleto(Long id, Plato datos) {
        return platoRepository.findById(id).map(p -> {
            p.setEspecial(datos.isEspecial());
            p.setPrecioPersonal(datos.getPrecioPersonal());
            p.setPrecioMediana(datos.getPrecioMediana());
            p.setPrecioGrande(datos.getPrecioGrande());
            p.setNombre(datos.getNombre());
            p.setDescripcion(datos.getDescripcion());
            p.setPrecio(datos.getPrecio());
            p.setImagenUrl(datos.getImagenUrl());
            p.setEtiqueta(datos.getEtiqueta());
            p.setColorEtiqueta(datos.getColorEtiqueta());
            p.setCategoria(resolverCategoria(datos.getCategoria()));
            completarCamposOpcionales(p);
            return platoRepository.save(p);
        });
    }

    public Optional<Plato> actualizarParcial(Long id, Double precio, String etiqueta) {
        return platoRepository.findById(id).map(p -> {
            if (precio != null) {
                p.setPrecio(precio);
            }
            if (etiqueta != null && !etiqueta.trim().isEmpty()) {
                p.setEtiqueta(etiqueta);
            }
            return platoRepository.save(p);
        });
    }

    public boolean eliminar(Long id) {
        if (!platoRepository.existsById(id)) {
            return false;
        }
        platoRepository.deleteById(id);
        return true;
    }

    private Categoria resolverCategoria(Categoria categoria) {
        if (categoria == null || categoria.getId() == null) {
            throw new IllegalArgumentException("Debe indicar una categoría");
        }
        return categoriaRepository.findById(categoria.getId())
                .orElseThrow(() -> new IllegalArgumentException("La categoría con id " + categoria.getId() + " no existe"));
    }

    private void completarCamposOpcionales(Plato plato) {
        if (plato.getImagenUrl() == null) plato.setImagenUrl("");
        if (plato.getEtiqueta() == null) plato.setEtiqueta("");
        if (plato.getDescripcion() == null) plato.setDescripcion("");
        if (plato.getColorEtiqueta() == null || plato.getColorEtiqueta().trim().isEmpty()) {
            plato.setColorEtiqueta("bg-primary");
        }
    }
}
