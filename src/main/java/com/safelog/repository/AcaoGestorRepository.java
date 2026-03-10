package com.safelog.repository;

import com.safelog.model.AcaoGestor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcaoGestorRepository extends JpaRepository<AcaoGestor, Long> {
    List<AcaoGestor> findByOcorrenciaIdOrderByCriadoEmDesc(Long ocorrenciaId);
}
