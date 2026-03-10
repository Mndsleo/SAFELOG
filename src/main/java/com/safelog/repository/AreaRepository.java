package com.safelog.repository;

import com.safelog.model.Area;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AreaRepository extends JpaRepository<Area, Long> {
    Optional<Area> findByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCase(String nome);
    List<Area> findAllByOrderByNomeAsc();
    List<Area> findByAtivoTrueOrderByNomeAsc();
}
