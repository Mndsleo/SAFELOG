package com.safelog.repository;

import com.safelog.model.RegraSeguranca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegraSegurancaRepository extends JpaRepository<RegraSeguranca, Long> {
    Optional<RegraSeguranca> findByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCase(String nome);
    List<RegraSeguranca> findByAtivoTrueOrderByNomeAsc();
}
