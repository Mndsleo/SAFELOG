package com.safelog.service;

import com.safelog.model.Area;
import com.safelog.repository.AreaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminAreaService {

    private final AreaRepository areaRepository;

    public AdminAreaService(AreaRepository areaRepository) {
        this.areaRepository = areaRepository;
    }

    public List<Area> listarTodas() {
        return areaRepository.findAllByOrderByNomeAsc();
    }

    public List<Area> listarAtivas() {
        return areaRepository.findByAtivoTrueOrderByNomeAsc();
    }

    public Area buscarPorId(Long id) {
        return areaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Área não encontrada."));
    }

    @Transactional
    public Area criar(String nome, boolean ativo) {
        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome da área é obrigatório.");
        }

        if (areaRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe uma área com esse nome.");
        }

        Area area = new Area();
        area.setNome(nome);
        area.setAtivo(ativo);

        return areaRepository.save(area);
    }

    @Transactional
    public Area atualizar(Long id, String nome, boolean ativo) {
        Area area = buscarPorId(id);
        nome = normalizarNome(nome);

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome da área é obrigatório.");
        }

        if (!area.getNome().equalsIgnoreCase(nome) && areaRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe uma área com esse nome.");
        }

        area.setNome(nome);
        area.setAtivo(ativo);

        return areaRepository.save(area);
    }

    @Transactional
    public void desativar(Long id) {
        Area area = buscarPorId(id);
        area.setAtivo(false);
        areaRepository.save(area);
    }

    @Transactional
    public void reativar(Long id) {
        Area area = buscarPorId(id);
        area.setAtivo(true);
        areaRepository.save(area);
    }

    private String normalizarNome(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
