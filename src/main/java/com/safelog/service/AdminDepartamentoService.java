package com.safelog.service;

import com.safelog.model.Area;
import com.safelog.model.Departamento;
import com.safelog.repository.AreaRepository;
import com.safelog.repository.DepartamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminDepartamentoService {

    private final DepartamentoRepository departamentoRepository;
    private final AreaRepository areaRepository;

    public AdminDepartamentoService(DepartamentoRepository departamentoRepository,
                                    AreaRepository areaRepository) {
        this.departamentoRepository = departamentoRepository;
        this.areaRepository = areaRepository;
    }

    public List<Departamento> listarTodos() {
        return departamentoRepository.findAll();
    }

    public Departamento buscarPorId(Long id) {
        return departamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Departamento não encontrado."));
    }

    public List<Area> listarAreasAtivas() {
        return areaRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @Transactional
    public Departamento criar(String nome, Long areaId, boolean ativo) {
        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome do departamento é obrigatório.");
        }

        if (areaId == null) {
            throw new IllegalArgumentException("Selecione a área.");
        }

        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new IllegalArgumentException("Área não encontrada."));

        Departamento departamento = new Departamento();
        departamento.setNome(nome);
        departamento.setArea(area);
        departamento.setAtivo(ativo);

        return departamentoRepository.save(departamento);
    }

    @Transactional
    public Departamento atualizar(Long id, String nome, Long areaId, boolean ativo) {
        Departamento departamento = buscarPorId(id);

        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome do departamento é obrigatório.");
        }

        if (areaId == null) {
            throw new IllegalArgumentException("Selecione a área.");
        }

        Area area = areaRepository.findById(areaId)
                .orElseThrow(() -> new IllegalArgumentException("Área não encontrada."));

        departamento.setNome(nome);
        departamento.setArea(area);
        departamento.setAtivo(ativo);

        return departamentoRepository.save(departamento);
    }

    @Transactional
    public void desativar(Long id) {
        Departamento departamento = buscarPorId(id);
        departamento.setAtivo(false);
        departamentoRepository.save(departamento);
    }

    @Transactional
    public void reativar(Long id) {
        Departamento departamento = buscarPorId(id);
        departamento.setAtivo(true);
        departamentoRepository.save(departamento);
    }

    private String normalizarNome(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
