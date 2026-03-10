package com.safelog.service;

import com.safelog.model.TipoImpacto;
import com.safelog.repository.TipoImpactoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminTipoImpactoService {

    private final TipoImpactoRepository tipoImpactoRepository;

    public AdminTipoImpactoService(TipoImpactoRepository tipoImpactoRepository) {
        this.tipoImpactoRepository = tipoImpactoRepository;
    }

    public List<TipoImpacto> listarTodos() {
        return tipoImpactoRepository.findAll();
    }

    public TipoImpacto buscarPorId(Long id) {
        return tipoImpactoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de impacto não encontrado."));
    }

    @Transactional
    public TipoImpacto criar(String nome, boolean ativo) {
        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome do tipo de impacto é obrigatório.");
        }

        if (tipoImpactoRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe um tipo de impacto com esse nome.");
        }

        TipoImpacto tipo = new TipoImpacto();
        tipo.setNome(nome);
        tipo.setAtivo(ativo);

        return tipoImpactoRepository.save(tipo);
    }

    @Transactional
    public TipoImpacto atualizar(Long id, String nome, boolean ativo) {
        TipoImpacto tipo = buscarPorId(id);
        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome do tipo de impacto é obrigatório.");
        }

        if (!tipo.getNome().equalsIgnoreCase(nome) && tipoImpactoRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe um tipo de impacto com esse nome.");
        }

        tipo.setNome(nome);
        tipo.setAtivo(ativo);

        return tipoImpactoRepository.save(tipo);
    }

    @Transactional
    public void desativar(Long id) {
        TipoImpacto tipo = buscarPorId(id);
        tipo.setAtivo(false);
        tipoImpactoRepository.save(tipo);
    }

    @Transactional
    public void reativar(Long id) {
        TipoImpacto tipo = buscarPorId(id);
        tipo.setAtivo(true);
        tipoImpactoRepository.save(tipo);
    }

    private String normalizarNome(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
