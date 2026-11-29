package com.huarique.app.repository;

import com.huarique.app.entity.Plato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlatoRepository extends JpaRepository<Plato, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Plato p where p.id = :id")
    java.util.Optional<Plato> buscarParaEditar(Long id);

    boolean existsByCategoriaId(Long categoriaId);
    List<Plato> findByCategoriaId(Long categoriaId);
    List<Plato> findByNombreContainingIgnoreCase(String texto);
}
