package com.safelog.service;

import com.safelog.dto.OcorrenciaWizardDTO;
import com.safelog.model.Ocorrencia;
import com.safelog.model.Usuario;
import com.safelog.repository.OcorrenciaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class OcorrenciaService {

    private static final Logger log = LoggerFactory.getLogger(OcorrenciaService.class);

    private final OcorrenciaRepository ocorrenciaRepository;

    public OcorrenciaService(OcorrenciaRepository ocorrenciaRepository) {
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    @Transactional
    public Ocorrencia criarOcorrencia(OcorrenciaWizardDTO dto, Usuario usuarioLogadoOrNull) {

        if (dto.getTipoEvento() == null || dto.getTipoEvento().isBlank()) {
            throw new IllegalArgumentException("Tipo de evento não informado.");
        }

        Ocorrencia o = new Ocorrencia();

        o.setUsuario(usuarioLogadoOrNull);

        o.setTipoEvento(dto.getTipoEvento());
        o.setModoReporte(dto.getModoReporte());
        o.setAnonimo(dto.isAnonimo());

        if (dto.isAnonimo()) {
            o.setNome(null);
            o.setMatricula(null);
            o.setEmail(null);
        } else {
            o.setNome(dto.getNome());
            o.setMatricula(dto.getMatricula());
            o.setEmail(dto.getEmail());
        }

        o.setArea(dto.getArea());
        o.setSubarea(dto.getSubarea());
        o.setImpactos(dto.getImpactos());
        o.setPossuiDanoPatrimonial(dto.isPossuiDanoPatrimonial());

        o.setTitulo(dto.getTitulo());
        o.setDescricao(dto.getDescricao());
        o.setDataOcorrencia(dto.getDataOcorrencia());
        o.setHoraOcorrencia(dto.getHoraOcorrencia());
        o.setDataReporte(dto.getDataReporte());
        o.setHoraReporte(dto.getHoraReporte());

        o.setRegrasSeguranca(dto.getRegrasSeguranca());

        o.setTiposDano(dto.getTiposDano());
        o.setDanoOutroDescricao(dto.getDanoOutroDescricao());

        o.setReportadoPor(dto.getReportadoPor());
        o.setDepartamento(dto.getDepartamentoLocal());
        o.setRevisor(dto.getRevisor());
        o.setTestemunha(dto.getTestemunha());

        if (usuarioLogadoOrNull != null && usuarioLogadoOrNull.getGestorVinculado() != null) {
            o.setGestorResponsavel(usuarioLogadoOrNull.getGestorVinculado());
            o.setRevisor(usuarioLogadoOrNull.getGestorVinculado().getUsername());
        }

        o.setAnexos(dto.getAnexos());
        o.setProtocolo(gerarProtocoloSemId());

        Ocorrencia salva = ocorrenciaRepository.save(o);

        log.info("Ocorrência criada: protocolo=[{}], autorInterno=[{}], modo=[{}], anonimo=[{}], tipo=[{}]",
                salva.getProtocolo(),
                usuarioLogadoOrNull != null ? usuarioLogadoOrNull.getUsername() : "sem-usuario",
                salva.getModoReporte(),
                salva.isAnonimo(),
                salva.getTipoEvento());

        return salva;
    }

    private String gerarProtocoloSemId() {
        int year = LocalDate.now().getYear();
        String rand = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "SST-" + year + "-" + rand;
    }

    @SuppressWarnings("unused")
    private String gerarProtocoloComId(Long id) {
        int year = LocalDate.now().getYear();
        return "SST-" + year + "-" + String.format("%05d", id);
    }
}
