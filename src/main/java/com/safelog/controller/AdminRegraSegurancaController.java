package com.safelog.controller;

import com.safelog.model.RegraSeguranca;
import com.safelog.service.AdminRegraSegurancaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/regras-seguranca")
public class AdminRegraSegurancaController {

    private final AdminRegraSegurancaService adminRegraSegurancaService;

    public AdminRegraSegurancaController(AdminRegraSegurancaService adminRegraSegurancaService) {
        this.adminRegraSegurancaService = adminRegraSegurancaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("regras", adminRegraSegurancaService.listarTodas());
        return "admin/regras-seguranca";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("regra", new RegraSeguranca());
        model.addAttribute("modo", "novo");
        return "admin/regra-seguranca-form";
    }

    @PostMapping("/novo")
    public String salvarNovo(@RequestParam String nome,
                             @RequestParam(defaultValue = "false") boolean ativo,
                             Model model) {
        try {
            adminRegraSegurancaService.criar(nome, ativo);
            return "redirect:/admin/regras-seguranca";
        } catch (IllegalArgumentException ex) {
            RegraSeguranca regra = new RegraSeguranca();
            regra.setNome(nome);
            regra.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("regra", regra);
            model.addAttribute("modo", "novo");
            return "admin/regra-seguranca-form";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("regra", adminRegraSegurancaService.buscarPorId(id));
        model.addAttribute("modo", "editar");
        return "admin/regra-seguranca-form";
    }

    @PostMapping("/{id}/editar")
    public String salvarEdicao(@PathVariable Long id,
                               @RequestParam String nome,
                               @RequestParam(defaultValue = "false") boolean ativo,
                               Model model) {
        try {
            adminRegraSegurancaService.atualizar(id, nome, ativo);
            return "redirect:/admin/regras-seguranca";
        } catch (IllegalArgumentException ex) {
            RegraSeguranca regra = adminRegraSegurancaService.buscarPorId(id);
            regra.setNome(nome);
            regra.setAtivo(ativo);

            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("regra", regra);
            model.addAttribute("modo", "editar");
            return "admin/regra-seguranca-form";
        }
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable Long id) {
        adminRegraSegurancaService.desativar(id);
        return "redirect:/admin/regras-seguranca";
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable Long id) {
        adminRegraSegurancaService.reativar(id);
        return "redirect:/admin/regras-seguranca";
    }
}
