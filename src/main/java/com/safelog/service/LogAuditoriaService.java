package com.safelog.service;

import com.safelog.model.LogAuditoria;
import com.safelog.model.Usuario;
import com.safelog.repository.LogAuditoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogAuditoriaService {

    private final LogAuditoriaRepository logAuditoriaRepository;

    public LogAuditoriaService(LogAuditoriaRepository logAuditoriaRepository) {
        this.logAuditoriaRepository = logAuditoriaRepository;
    }

    @Transactional
    public void registrar(String tipoAcao,
                          String entidade,
                          Long entidadeId,
                          Usuario usuario,
                          String descricao) {

        LogAuditoria log = new LogAuditoria();
        log.setTipoAcao(tipoAcao);
        log.setEntidade(entidade);
        log.setEntidadeId(entidadeId);
        log.setDescricao(descricao);

        if (usuario != null) {
            log.setUsuarioUsername(usuario.getUsername());
            log.setUsuarioRole(usuario.getRole());
        } else {
            log.setUsuarioUsername("sistema");
            log.setUsuarioRole("SISTEMA");
        }

        logAuditoriaRepository.save(log);
    }

    @Transactional
    public void registrar(String tipoAcao,
                          String entidade,
                          Long entidadeId,
                          String usuarioUsername,
                          String usuarioRole,
                          String descricao) {

        LogAuditoria log = new LogAuditoria();
        log.setTipoAcao(tipoAcao);
        log.setEntidade(entidade);
        log.setEntidadeId(entidadeId);
        log.setDescricao(descricao);
        log.setUsuarioUsername(usuarioUsername != null ? usuarioUsername : "sistema");
        log.setUsuarioRole(usuarioRole != null ? usuarioRole : "SISTEMA");

        logAuditoriaRepository.save(log);
    }
}
