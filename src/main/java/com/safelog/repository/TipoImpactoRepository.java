package com.safelog.repository;

import com.safelog.model.TipoImpacto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoImpactoRepository extends JpaRepository<TipoImpacto, Long> {
    List<TipoImpacto> findByAtivoTrueOrderByNomeAsc();
    boolean existsByNomeIgnoreCase(String nome);
}
