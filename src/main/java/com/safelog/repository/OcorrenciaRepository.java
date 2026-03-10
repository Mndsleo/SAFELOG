package com.safelog.repository;

import com.safelog.model.Ocorrencia;
import com.safelog.model.StatusOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {
    Optional<Ocorrencia> findByProtocolo(String protocolo);

    List<Ocorrencia> findByRevisorIgnoreCaseOrderByCriadoEmDesc(String revisor);

    List<Ocorrencia> findByRevisorIgnoreCaseAndStatusOrderByCriadoEmDesc(String revisor, StatusOcorrencia status);
}