package com.safelog.controller;

import com.safelog.model.Departamento;
import com.safelog.service.AdminDepartamentoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/departamentos")
public class AdminDepartamentoController {

    private final AdminDepartamentoService adminDepartamentoService;

    public AdminDepartamentoController(AdminDepartamentoService adminDepartamentoService) {
        this.adminDepartamentoService = adminDepartamentoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("departamentos", adminDepartamentoService.listarTodos());
        return "admin/departamentos";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("departamento", new Departamento());
        model.addAttribute("areas", adminDepartamentoService.listarAreasAtivas());
        model.addAttribute("modo", "novo");
        return "admin/departamento-form";
    }

    @PostMapping("/novo")
    public String salvarNovo(@RequestParam String nome,
                             @RequestParam Long areaId,
                             @RequestParam(defaultValue = "false") boolean ativo,
                             Model model) {
        try {
            adminDepartamentoService.criar(nome, areaId, ativo);
            return "redirect:/admin/departamentos";
        } catch (IllegalArgumentException ex) {
            Departamento departamento = new Departamento();
            departamento.setNome(nome);
            departamento.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("departamento", departamento);
            model.addAttribute("areas", adminDepartamentoService.listarAreasAtivas());
            model.addAttribute("areaSelecionadaId", areaId);
            model.addAttribute("modo", "novo");
            return "admin/departamento-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Departamento departamento = adminDepartamentoService.buscarPorId(id);

        model.addAttribute("departamento", departamento);
        model.addAttribute("areas", adminDepartamentoService.listarAreasAtivas());
        model.addAttribute("areaSelecionadaId", departamento.getArea() != null ? departamento.getArea().getId() : null);
        model.addAttribute("modo", "editar");
        return "admin/departamento-form";
    }

    @PostMapping("/{id}/editar")
    public String salvarEdicao(@PathVariable Long id,
                               @RequestParam String nome,
                               @RequestParam Long areaId,
                               @RequestParam(defaultValue = "false") boolean ativo,
                               Model model) {
        try {
            adminDepartamentoService.atualizar(id, nome, areaId, ativo);
            return "redirect:/admin/departamentos";
        } catch (IllegalArgumentException ex) {
            Departamento departamento = adminDepartamentoService.buscarPorId(id);
            departamento.setNome(nome);
            departamento.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("departamento", departamento);
            model.addAttribute("areas", adminDepartamentoService.listarAreasAtivas());
            model.addAttribute("areaSelecionadaId", areaId);
            model.addAttribute("modo", "editar");
            return "admin/departamento-form";
        }
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable Long id) {
        adminDepartamentoService.desativar(id);
        return "redirect:/admin/departamentos";
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable Long id) {
        adminDepartamentoService.reativar(id);
        return "redirect:/admin/departamentos";
    }
}
