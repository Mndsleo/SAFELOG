package com.safelog.service;

import com.safelog.model.RegraSeguranca;
import com.safelog.repository.RegraSegurancaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminRegraSegurancaService {

    private final RegraSegurancaRepository regraSegurancaRepository;

    public AdminRegraSegurancaService(RegraSegurancaRepository regraSegurancaRepository) {
        this.regraSegurancaRepository = regraSegurancaRepository;
    }

    public List<RegraSeguranca> listarTodas() {
        return regraSegurancaRepository.findAll();
    }

    public List<RegraSeguranca> listarAtivas() {
        return regraSegurancaRepository.findByAtivoTrueOrderByNomeAsc();
    }

    public RegraSeguranca buscarPorId(Long id) {
        return regraSegurancaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Regra de segurança não encontrada."));
    }

    @Transactional
    public RegraSeguranca criar(String nome, boolean ativo) {
        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome da regra é obrigatório.");
        }

        if (regraSegurancaRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe uma regra de segurança com esse nome.");
        }

        RegraSeguranca regra = new RegraSeguranca();
        regra.setNome(nome);
        regra.setAtivo(ativo);

        return regraSegurancaRepository.save(regra);
    }

    @Transactional
    public RegraSeguranca atualizar(Long id, String nome, boolean ativo) {
        RegraSeguranca regra = buscarPorId(id);
        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome da regra é obrigatório.");
        }

        if (!regra.getNome().equalsIgnoreCase(nome) && regraSegurancaRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe uma regra de segurança com esse nome.");
        }

        regra.setNome(nome);
        regra.setAtivo(ativo);

        return regraSegurancaRepository.save(regra);
    }

    @Transactional
    public void desativar(Long id) {
        RegraSeguranca regra = buscarPorId(id);
        regra.setAtivo(false);
        regraSegurancaRepository.save(regra);
    }

    @Transactional
    public void reativar(Long id) {
        RegraSeguranca regra = buscarPorId(id);
        regra.setAtivo(true);
        regraSegurancaRepository.save(regra);
    }

    private String normalizarNome(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
