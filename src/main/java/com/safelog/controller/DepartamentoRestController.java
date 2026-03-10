package com.safelog.controller;

import com.safelog.dto.DepartamentoOptionDTO;
import com.safelog.repository.DepartamentoRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departamentos")
public class DepartamentoRestController {

    private final DepartamentoRepository departamentoRepository;

    public DepartamentoRestController(DepartamentoRepository departamentoRepository) {
        this.departamentoRepository = departamentoRepository;
    }

    @GetMapping
    public List<DepartamentoOptionDTO> listar(@RequestParam(required = false) Long areaId) {
        if (areaId == null) {
            return departamentoRepository.findByAtivoTrueOrderByNomeAsc()
                    .stream()
                    .map(d -> new DepartamentoOptionDTO(d.getId(), d.getNome()))
                    .toList();
        }

        return departamentoRepository.findByAreaIdAndAtivoTrueOrderByNomeAsc(areaId)
                .stream()
                .map(d -> new DepartamentoOptionDTO(d.getId(), d.getNome()))
                .toList();
    }
}
