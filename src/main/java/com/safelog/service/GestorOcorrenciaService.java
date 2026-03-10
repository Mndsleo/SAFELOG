package com.safelog.service;

import com.safelog.model.Ocorrencia;
import com.safelog.model.StatusOcorrencia;
import com.safelog.repository.OcorrenciaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class GestorOcorrenciaService {

    private static final Logger log = LoggerFactory.getLogger(GestorOcorrenciaService.class);

    private final OcorrenciaRepository ocorrenciaRepository;

    public GestorOcorrenciaService(OcorrenciaRepository ocorrenciaRepository) {
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    public List<Ocorrencia> listarDoGestor(String username) {
        return ocorrenciaRepository.findByRevisorIgnoreCaseOrderByCriadoEmDesc(username);
    }

    public List<Ocorrencia> listarDoGestorPorStatus(String username, StatusOcorrencia status) {
        return ocorrenciaRepository.findByRevisorIgnoreCaseAndStatusOrderByCriadoEmDesc(username, status);
    }

    public Ocorrencia buscarPorId(Long id) {
        return ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ocorrência não encontrada."));
    }

    public List<Ocorrencia> gerarRelatorio(String username,
                                           String relatorio,
                                           String status,
                                           String tipoEvento,
                                           LocalDate dataInicio,
                                           LocalDate dataFim) {

        List<Ocorrencia> base = listarDoGestor(username);

        if (relatorio == null || relatorio.isBlank()) {
            return base;
        }

        return switch (relatorio) {
            case "STATUS" -> filtrarPorStatus(base, status);
            case "TIPO_EVENTO" -> filtrarPorTipo(base, tipoEvento);
            case "PERIODO" -> filtrarPorPeriodo(base, dataInicio, dataFim);
            default -> base;
        };
    }

    public long contarPorStatus(List<Ocorrencia> ocorrencias, StatusOcorrencia status) {
        return ocorrencias.stream()
                .filter(o -> o.getStatus() == status)
                .count();
    }

    public long contarPorTipo(List<Ocorrencia> ocorrencias, String tipoEvento) {
        return ocorrencias.stream()
                .filter(o -> o.getTipoEvento() != null && o.getTipoEvento().equalsIgnoreCase(tipoEvento))
                .count();
    }

    private List<Ocorrencia> filtrarPorStatus(List<Ocorrencia> ocorrencias, String status) {
        if (status == null || status.isBlank()) {
            return ocorrencias;
        }

        StatusOcorrencia statusEnum = StatusOcorrencia.valueOf(status);

        return ocorrencias.stream()
                .filter(o -> o.getStatus() == statusEnum)
                .toList();
    }

    private List<Ocorrencia> filtrarPorTipo(List<Ocorrencia> ocorrencias, String tipoEvento) {
        if (tipoEvento == null || tipoEvento.isBlank()) {
            return ocorrencias;
        }

        return ocorrencias.stream()
                .filter(o -> o.getTipoEvento() != null && o.getTipoEvento().equalsIgnoreCase(tipoEvento))
                .toList();
    }

    private List<Ocorrencia> filtrarPorPeriodo(List<Ocorrencia> ocorrencias, LocalDate dataInicio, LocalDate dataFim) {
        return ocorrencias.stream()
                .filter(o -> dataInicio == null || (o.getDataOcorrencia() != null && !o.getDataOcorrencia().isBefore(dataInicio)))
                .filter(o -> dataFim == null || (o.getDataOcorrencia() != null && !o.getDataOcorrencia().isAfter(dataFim)))
                .toList();
    }

    @Transactional
    public void atualizarAnalise(Long id, String username, StatusOcorrencia status, String decisaoGestor) {
        Ocorrencia ocorrencia = buscarPorId(id);

        if (ocorrencia.getRevisor() == null || !ocorrencia.getRevisor().equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Você não pode alterar esta ocorrência.");
        }

        StatusOcorrencia statusAnterior = ocorrencia.getStatus();

        ocorrencia.setStatus(status);
        ocorrencia.setDecisaoGestor(decisaoGestor);

        ocorrenciaRepository.save(ocorrencia);

        log.info("Gestor [{}] alterou status da ocorrência [{}] de [{}] para [{}]",
                username,
                ocorrencia.getProtocolo(),
                statusAnterior,
                status);
    }
}
