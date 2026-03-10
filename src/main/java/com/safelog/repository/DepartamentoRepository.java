package com.safelog.repository;

import com.safelog.model.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {

    List<Departamento> findByAreaIdAndAtivoTrueOrderByNomeAsc(Long areaId);

    List<Departamento> findByAtivoTrueOrderByNomeAsc();
}